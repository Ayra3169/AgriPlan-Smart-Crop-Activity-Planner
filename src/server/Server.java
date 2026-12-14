
package server;

import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpExchange;

import service.FarmService;
import service.ActivityService;
import service.ReportService;

import model.Farm;
import model.Crop;
import model.Activity;

import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;

import java.time.LocalDate;
import java.time.DateTimeException;

import java.io.File;
import java.io.FileInputStream;
import java.io.OutputStream;
import java.io.IOException;

import java.util.HashMap;
import java.util.Map;
import java.util.ArrayList;

public class Server {

    private FarmService farmService = new FarmService();
    private ActivityService activityService = new ActivityService();
    private ReportService reportService = new ReportService();

    public void start() throws IOException {

        HttpServer server = HttpServer.create(
                new InetSocketAddress(8080), 0);

        server.createContext("/", this::handleRequest);

        server.start();

        System.out.println("Website started!");
        System.out.println("Open http://localhost:8080");
    }

    // MAIN REQUEST HANDLER

    private void handleRequest(HttpExchange exchange)
            throws IOException {

        String path = exchange.getRequestURI().getPath();

        if (path.equals("/api/farms")) {
            handleFarmRequest(exchange);
            return;
        }

        if (path.equals("/api/crops")) {
            handleCropRequest(exchange);
            return;
        }

        if (path.equals("/api/activities")) {
            handleActivityRequest(exchange);
            return;
        }

        if (path.equals("/api/activities/complete")) {
            handleCompleteActivity(exchange);
            return;
        }

        if (path.equals("/api/reports")) {
            handleReportRequest(exchange);
            return;
        }

        if (!exchange.getRequestMethod().equals("GET")) {
            sendResponse(exchange, 405, "Method not allowed.");
            return;
        }

        if (path.equals("/")) {
            path = "/index.html";
        }

        File webFolder = new File("web").getCanonicalFile();

        File file = new File(
                webFolder, path.substring(1)).getCanonicalFile();

        if (!file.toPath().startsWith(webFolder.toPath())
                || !file.exists() || file.isDirectory()) {

            sendResponse(exchange, 404, "404 - Page Not Found");
            return;
        }

        String type = "text/plain";

        if (path.endsWith(".html")) {
            type = "text/html";
        } else if (path.endsWith(".css")) {
            type = "text/css";
        } else if (path.endsWith(".js")) {
            type = "application/javascript";
        } else if (path.endsWith(".png")) {
            type = "image/png";
        } else if (path.endsWith(".jpg")
                || path.endsWith(".jpeg")) {
            type = "image/jpeg";
        }

        exchange.getResponseHeaders().set(
                "Content-Type", type + "; charset=UTF-8");

        exchange.sendResponseHeaders(200, file.length());

        try (FileInputStream input = new FileInputStream(file);
             OutputStream output = exchange.getResponseBody()) {

            byte[] buffer = new byte[4096];
            int bytes;

            while ((bytes = input.read(buffer)) != -1) {
                output.write(buffer, 0, bytes);
            }
        }
    }

    // FARM MANAGEMENT

    private void handleFarmRequest(HttpExchange exchange)
            throws IOException {

        if (exchange.getRequestMethod().equals("GET")) {

            StringBuilder result = new StringBuilder("[");
            ArrayList<Farm> farms = farmService.getFarms();

            for (int i = 0; i < farms.size(); i++) {

                Farm f = farms.get(i);

                if (i > 0) {
                    result.append(",");
                }

                result.append("{")
                        .append("\"farmId\":").append(f.getFarmId()).append(",")
                        .append("\"farmName\":\"")
                        .append(escapeJson(f.getFarmName())).append("\",")
                        .append("\"area\":").append(f.getArea())
                        .append("}");
            }

            result.append("]");

            sendJson(exchange, 200, result.toString());
            return;
        }

        if (!exchange.getRequestMethod().equals("POST")) {
            sendResponse(exchange, 405, "Method not allowed.");
            return;
        }

        try {
            Map<String, String> values = readFormData(exchange);

            int farmId = Integer.parseInt(values.get("farmId"));
            String farmName = values.get("farmName");
            double area = Double.parseDouble(values.get("farmArea"));

            if (farmName == null || farmName.trim().isEmpty()
                    || area <= 0) {

                sendResponse(exchange, 400,
                        "Please enter valid farm details.");
                return;
            }

            Farm farm = new Farm(farmId, farmName.trim(), area);

            farmService.addFarm(farm);

            sendResponse(exchange, 200,
                    "Farm added and saved successfully!");

        } catch (NumberFormatException e) {
            sendResponse(exchange, 400,
                    "Please enter a valid farm ID and area.");

        } catch (IllegalArgumentException e) {
            sendResponse(exchange, 400, e.getMessage());

        } catch (Exception e) {
            sendResponse(exchange, 500,
                    "Unable to save farm: " + e.getMessage());
        }
    }

    // CROP MANAGEMENT

    private void handleCropRequest(HttpExchange exchange)
            throws IOException {

        if (exchange.getRequestMethod().equals("GET")) {

            StringBuilder result = new StringBuilder("[");
            ArrayList<Crop> crops = farmService.getCrops();

            for (int i = 0; i < crops.size(); i++) {

                Crop c = crops.get(i);

                if (i > 0) {
                    result.append(",");
                }

                result.append("{")
                        .append("\"cropId\":").append(c.getCropId()).append(",")
                        .append("\"farmId\":").append(c.getFarmId()).append(",")
                        .append("\"cropName\":\"")
                        .append(escapeJson(c.getCropName())).append("\",")
                        .append("\"fieldArea\":").append(c.getFieldArea()).append(",")
                        .append("\"sowingDate\":\"")
                        .append(c.getSowingDate()).append("\",")
                        .append("\"harvestDate\":\"")
                        .append(c.getHarvestDate()).append("\"")
                        .append("}");
            }

            result.append("]");

            sendJson(exchange, 200, result.toString());
            return;
        }

        if (!exchange.getRequestMethod().equals("POST")) {
            sendResponse(exchange, 405, "Method not allowed.");
            return;
        }

        try {
            Map<String, String> values = readFormData(exchange);

            int cropId = Integer.parseInt(values.get("cropId"));
            int farmId = Integer.parseInt(values.get("cropFarmId"));

            String cropName = values.get("cropName");

            double fieldArea = Double.parseDouble(
                    values.get("fieldArea"));

            LocalDate sowingDate = LocalDate.parse(
                    values.get("sowingDate"));

            LocalDate harvestDate = LocalDate.parse(
                    values.get("harvestDate"));

            if (cropName == null || cropName.trim().isEmpty()
                    || fieldArea <= 0) {

                sendResponse(exchange, 400,
                        "Please enter valid crop details.");
                return;
            }

            if (!harvestDate.isAfter(sowingDate)) {
                sendResponse(exchange, 400,
                        "Harvest date must be after sowing date.");
                return;
            }

            Crop crop = new Crop(
                    cropId,
                    farmId,
                    cropName.trim(),
                    fieldArea,
                    sowingDate,
                    harvestDate
            );

            farmService.addCrop(crop);

            sendResponse(exchange, 200,
                    "Crop registered and saved successfully!");

        } catch (NumberFormatException e) {
            sendResponse(exchange, 400,
                    "Please enter valid crop ID, Farm ID and area.");

        } catch (DateTimeException e) {
            sendResponse(exchange, 400,
                    "Please enter valid sowing and harvest dates.");

        } catch (IllegalArgumentException e) {
            sendResponse(exchange, 400, e.getMessage());

        } catch (Exception e) {
            sendResponse(exchange, 500,
                    "Unable to save crop: " + e.getMessage());
        }
    }

    // ACTIVITY MANAGEMENT

    private void handleActivityRequest(HttpExchange exchange)
            throws IOException {

        if (exchange.getRequestMethod().equals("GET")) {

            StringBuilder result = new StringBuilder("[");
            ArrayList<Activity> activities =
                    activityService.getActivities();

            for (int i = 0; i < activities.size(); i++) {

                Activity a = activities.get(i);

                if (i > 0) {
                    result.append(",");
                }

                result.append("{")
                        .append("\"activityId\":").append(a.getActivityId()).append(",")
                        .append("\"cropId\":").append(a.getCropId()).append(",")
                        .append("\"activityName\":\"")
                        .append(escapeJson(a.getActivityName())).append("\",")
                        .append("\"dueDate\":\"").append(a.getDueDate()).append("\",")
                        .append("\"workerName\":\"")
                        .append(escapeJson(a.getWorkerName())).append("\",")
                        .append("\"cost\":").append(a.getCost()).append(",")
                        .append("\"status\":\"").append(a.getStatus()).append("\",")
                        .append("\"overdue\":").append(a.isOverdue())
                        .append("}");
            }

            result.append("]");

            sendJson(exchange, 200, result.toString());
            return;
        }

        if (!exchange.getRequestMethod().equals("POST")) {
            sendResponse(exchange, 405, "Method not allowed.");
            return;
        }

        try {
            Map<String, String> values = readFormData(exchange);

            int activityId = Integer.parseInt(
                    values.get("activityId"));

            int cropId = Integer.parseInt(
                    values.get("activityCropId"));

            String activityName = values.get("activityName");
            String workerName = values.get("workerName");

            LocalDate dueDate = LocalDate.parse(
                    values.get("dueDate"));

            double cost = Double.parseDouble(
                    values.get("activityCost"));

            boolean cropExists = false;

            for (Crop c : farmService.getCrops()) {
                if (c.getCropId() == cropId) {
                    cropExists = true;
                    break;
                }
            }

            if (!cropExists) {
                sendResponse(exchange, 400,
                        "Crop ID does not exist. Register the crop first.");
                return;
            }

            if (activityName == null || activityName.trim().isEmpty()
                    || workerName == null || workerName.trim().isEmpty()
                    || cost < 0) {

                sendResponse(exchange, 400,
                        "Please enter valid activity details.");
                return;
            }

            Activity activity = new Activity(
                    activityId,
                    cropId,
                    activityName.trim(),
                    dueDate,
                    workerName.trim(),
                    cost
            );

            activityService.addActivity(activity);

            sendResponse(exchange, 200,
                    "Activity added and saved successfully!");

        } catch (NumberFormatException e) {
            sendResponse(exchange, 400,
                    "Please enter valid activity ID, Crop ID and cost.");

        } catch (DateTimeException e) {
            sendResponse(exchange, 400,
                    "Please enter a valid due date.");

        } catch (IllegalArgumentException e) {
            sendResponse(exchange, 400, e.getMessage());

        } catch (Exception e) {
            sendResponse(exchange, 500,
                    "Unable to save activity: " + e.getMessage());
        }
    }

    // COMPLETE ACTIVITY

    private void handleCompleteActivity(HttpExchange exchange)
            throws IOException {

        if (!exchange.getRequestMethod().equals("POST")) {
            sendResponse(exchange, 405, "Method not allowed.");
            return;
        }

        try {
            Map<String, String> values = readFormData(exchange);

            int activityId = Integer.parseInt(
                    values.get("activityId"));

            boolean completed =
                    activityService.completeActivity(activityId);

            if (completed) {
                sendResponse(exchange, 200,
                        "Activity marked as completed!");
            } else {
                sendResponse(exchange, 404,
                        "Activity ID not found.");
            }

        } catch (NumberFormatException e) {
            sendResponse(exchange, 400,
                    "Please enter a valid activity ID.");

        } catch (Exception e) {
            sendResponse(exchange, 500,
                    "Unable to complete activity: " + e.getMessage());
        }
    }

    // REPORT MANAGEMENT

    private void handleReportRequest(HttpExchange exchange)
            throws IOException {

        if (!exchange.getRequestMethod().equals("GET")) {
            sendResponse(exchange, 405, "Method not allowed.");
            return;
        }

        ArrayList<Activity> activities =
                activityService.getActivities();

        ArrayList<Crop> crops = farmService.getCrops();

        StringBuilder result = new StringBuilder();

        result.append("{");

        // TOTAL FARMING COST

        result.append("\"totalCost\":")
                .append(reportService.calculateTotalCost(activities))
                .append(",");

        // COMPLETED ACTIVITIES

        result.append("\"completedCount\":")
                .append(reportService.countCompleted(activities))
                .append(",");

        // UPCOMING ACTIVITIES

        result.append("\"upcomingActivities\":");

        appendActivitiesJson(
                result,
                reportService.getUpcomingActivities(activities)
        );

        result.append(",");

        // OVERDUE ACTIVITIES

        result.append("\"overdueActivities\":");

        appendActivitiesJson(
                result,
                reportService.getOverdueActivities(activities)
        );

        result.append(",");

        // CROP-WISE REPORT

        result.append("\"cropReports\":[");

        for (int i = 0; i < crops.size(); i++) {

            Crop crop = crops.get(i);

            if (i > 0) {
                result.append(",");
            }

            int totalActivities = 0;
            int completedActivities = 0;

            for (Activity a : activities) {

                if (a.getCropId() == crop.getCropId()) {

                    totalActivities++;

                    if (a.getStatus().equals("Completed")) {
                        completedActivities++;
                    }
                }
            }

            result.append("{")
                    .append("\"cropId\":")
                    .append(crop.getCropId()).append(",")

                    .append("\"cropName\":\"")
                    .append(escapeJson(crop.getCropName())).append("\",")

                    .append("\"fieldArea\":")
                    .append(crop.getFieldArea()).append(",")

                    .append("\"progress\":")
                    .append(reportService.calculateCropProgress(
                            crop.getCropId(), activities)).append(",")

                    .append("\"totalActivities\":")
                    .append(totalActivities).append(",")

                    .append("\"completedActivities\":")
                    .append(completedActivities).append(",")

                    .append("\"totalCost\":")
                    .append(reportService.calculateCropCost(
                            crop.getCropId(), activities))

                    .append("}");
        }

        result.append("],");

        // FIELD-WISE FARMING COST REPORT

        result.append("\"fieldCostReports\":[");

        for (int i = 0; i < crops.size(); i++) {

            Crop crop = crops.get(i);

            if (i > 0) {
                result.append(",");
            }

            result.append("{")
                    .append("\"farmId\":")
                    .append(crop.getFarmId()).append(",")

                    .append("\"cropId\":")
                    .append(crop.getCropId()).append(",")

                    .append("\"cropName\":\"")
                    .append(escapeJson(crop.getCropName())).append("\",")

                    .append("\"fieldArea\":")
                    .append(crop.getFieldArea()).append(",")

                    .append("\"totalCost\":")
                    .append(reportService.calculateCropCost(
                            crop.getCropId(), activities))

                    .append("}");
        }

        result.append("]}");

        sendJson(exchange, 200, result.toString());
    }

    // CONVERT ACTIVITIES INTO JSON

    private void appendActivitiesJson(
            StringBuilder result,
            ArrayList<Activity> activities) {

        result.append("[");

        for (int i = 0; i < activities.size(); i++) {

            Activity a = activities.get(i);

            if (i > 0) {
                result.append(",");
            }

            result.append("{")
                    .append("\"activityId\":")
                    .append(a.getActivityId()).append(",")

                    .append("\"cropId\":")
                    .append(a.getCropId()).append(",")

                    .append("\"activityName\":\"")
                    .append(escapeJson(a.getActivityName())).append("\",")

                    .append("\"dueDate\":\"")
                    .append(a.getDueDate()).append("\",")

                    .append("\"workerName\":\"")
                    .append(escapeJson(a.getWorkerName())).append("\",")

                    .append("\"cost\":")
                    .append(a.getCost()).append(",")

                    .append("\"status\":\"")
                    .append(a.getStatus()).append("\"")

                    .append("}");
        }

        result.append("]");
    }

    // COMMON METHODS

    private Map<String, String> readFormData(HttpExchange exchange)
            throws IOException {

        String body = new String(
                exchange.getRequestBody().readAllBytes(),
                StandardCharsets.UTF_8);

        Map<String, String> values = new HashMap<>();

        String[] pairs = body.split("&");

        for (String pair : pairs) {

            String[] parts = pair.split("=", 2);

            if (parts.length == 2) {

                String key = URLDecoder.decode(
                        parts[0], StandardCharsets.UTF_8);

                String value = URLDecoder.decode(
                        parts[1], StandardCharsets.UTF_8);

                values.put(key, value);
            }
        }

        return values;
    }

    private String escapeJson(String value) {

        return value.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r");
    }

    private void sendJson(HttpExchange exchange,
                          int status, String message)
            throws IOException {

        byte[] data = message.getBytes(StandardCharsets.UTF_8);

        exchange.getResponseHeaders().set(
                "Content-Type", "application/json; charset=UTF-8");

        exchange.sendResponseHeaders(status, data.length);

        try (OutputStream output = exchange.getResponseBody()) {
            output.write(data);
        }
    }

    private void sendResponse(HttpExchange exchange,
                              int status, String message)
            throws IOException {

        byte[] data = message.getBytes(StandardCharsets.UTF_8);

        exchange.getResponseHeaders().set(
                "Content-Type", "text/plain; charset=UTF-8");

        exchange.sendResponseHeaders(status, data.length);

        try (OutputStream output = exchange.getResponseBody()) {
            output.write(data);
        }
    }
}
