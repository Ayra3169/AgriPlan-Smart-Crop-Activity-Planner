
package storage;

import model.Farm;
import model.Crop;
import model.Activity;

import java.io.File;
import java.io.FileWriter;
import java.io.FileReader;
import java.io.BufferedReader;
import java.io.IOException;

import java.time.LocalDate;
import java.util.ArrayList;

public class FileManager {

    // SAVE FARMS
    public void saveFarms(ArrayList<Farm> farms)
            throws IOException {

        File folder = new File("data");
        folder.mkdirs();

        try (FileWriter writer =
                     new FileWriter("data/farms.csv")) {

            writer.write("farmId|farmName|area\n");

            for (Farm f : farms) {
                writer.write(f.getFarmId() + "|" +
                        f.getFarmName() + "|" +
                        f.getArea() + "\n");
            }
        }
    }

    // LOAD FARMS
    public ArrayList<Farm> loadFarms()
            throws IOException {

        ArrayList<Farm> farms = new ArrayList<>();

        File file = new File("data/farms.csv");

        if (!file.exists()) {
            return farms;
        }

        try (BufferedReader reader =
                     new BufferedReader(new FileReader(file))) {

            String line;
            reader.readLine();

            while ((line = reader.readLine()) != null) {

                String[] data = line.split("\\|", -1);

                if (data.length == 3) {

                    Farm farm = new Farm(
                            Integer.parseInt(data[0]),
                            data[1],
                            Double.parseDouble(data[2])
                    );

                    farms.add(farm);
                }
            }
        }

        return farms;
    }

    // SAVE CROPS
    public void saveCrops(ArrayList<Crop> crops)
            throws IOException {

        File folder = new File("data");
        folder.mkdirs();

        try (FileWriter writer =
                     new FileWriter("data/crops.csv")) {

            writer.write("cropId|farmId|cropName|fieldArea|sowingDate|harvestDate\n");

            for (Crop c : crops) {
                writer.write(c.getCropId() + "|" +
                        c.getFarmId() + "|" +
                        c.getCropName() + "|" +
                        c.getFieldArea() + "|" +
                        c.getSowingDate() + "|" +
                        c.getHarvestDate() + "\n");
            }
        }
    }

    // LOAD CROPS
    public ArrayList<Crop> loadCrops()
            throws IOException {

        ArrayList<Crop> crops = new ArrayList<>();

        File file = new File("data/crops.csv");

        if (!file.exists()) {
            return crops;
        }

        try (BufferedReader reader =
                     new BufferedReader(new FileReader(file))) {

            String line;
            reader.readLine();

            while ((line = reader.readLine()) != null) {

                String[] data = line.split("\\|", -1);

                if (data.length == 6) {

                    Crop crop = new Crop(
                            Integer.parseInt(data[0]),
                            Integer.parseInt(data[1]),
                            data[2],
                            Double.parseDouble(data[3]),
                            LocalDate.parse(data[4]),
                            LocalDate.parse(data[5])
                    );

                    crops.add(crop);
                }
            }
        }

        return crops;
    }

    // SAVE ACTIVITIES
    public void saveActivities(ArrayList<Activity> activities)
            throws IOException {

        File folder = new File("data");
        folder.mkdirs();

        try (FileWriter writer =
                     new FileWriter("data/activities.csv")) {

            writer.write("activityId|cropId|activityName|dueDate|workerName|cost|status\n");

            for (Activity a : activities) {
                writer.write(a.getActivityId() + "|" +
                        a.getCropId() + "|" +
                        a.getActivityName() + "|" +
                        a.getDueDate() + "|" +
                        a.getWorkerName() + "|" +
                        a.getCost() + "|" +
                        a.getStatus() + "\n");
            }
        }
    }

    // LOAD ACTIVITIES
    public ArrayList<Activity> loadActivities()
            throws IOException {

        ArrayList<Activity> activities = new ArrayList<>();

        File file = new File("data/activities.csv");

        if (!file.exists()) {
            return activities;
        }

        try (BufferedReader reader =
                     new BufferedReader(new FileReader(file))) {

            String line;
            reader.readLine();

            while ((line = reader.readLine()) != null) {

                String[] data = line.split("\\|", -1);

                if (data.length == 7) {

                    Activity activity = new Activity(
                            Integer.parseInt(data[0]),
                            Integer.parseInt(data[1]),
                            data[2],
                            LocalDate.parse(data[3]),
                            data[4],
                            Double.parseDouble(data[5])
                    );

                    if (data[6].equals("Completed")) {
                        activity.completeActivity();
                    }

                    activities.add(activity);
                }
            }
        }

        return activities;
    }
}
