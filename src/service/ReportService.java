
package service;

import model.Activity;
import java.util.ArrayList;
import java.util.stream.Collectors;

public class ReportService {

    // CALCULATE TOTAL FARMING COST
    public double calculateTotalCost(ArrayList<Activity> activities) {
        double total = 0;

        for (Activity a : activities) {
            total += a.getCost();
        }

        return total;
    }

    // COUNT COMPLETED ACTIVITIES USING STREAM API
    public int countCompleted(ArrayList<Activity> activities) {

        return (int) activities.stream()
                .filter(a -> a.getStatus().equals("Completed"))
                .count();
    }

    // GET UPCOMING ACTIVITIES USING STREAM API
    public ArrayList<Activity> getUpcomingActivities(
            ArrayList<Activity> activities) {

        return activities.stream()
                .filter(a -> a.getStatus().equals("Pending")
                        && !a.isOverdue())
                .collect(Collectors.toCollection(ArrayList::new));
    }

    // GET OVERDUE ACTIVITIES USING STREAM API
    public ArrayList<Activity> getOverdueActivities(
            ArrayList<Activity> activities) {

        return activities.stream()
                .filter(a -> a.isOverdue())
                .collect(Collectors.toCollection(ArrayList::new));
    }

    // CALCULATE CROP-WISE PROGRESS
    public double calculateCropProgress(
            int cropId, ArrayList<Activity> activities) {

        int total = 0;
        int completed = 0;

        for (Activity a : activities) {
            if (a.getCropId() == cropId) {
                total++;

                if (a.getStatus().equals("Completed")) {
                    completed++;
                }
            }
        }

        if (total == 0) {
            return 0;
        }

        return (completed * 100.0) / total;
    }

    // CALCULATE CROP-WISE FARMING COST
    public double calculateCropCost(
            int cropId, ArrayList<Activity> activities) {

        double total = 0;

        for (Activity a : activities) {
            if (a.getCropId() == cropId) {
                total += a.getCost();
            }
        }

        return total;
    }

    // CALCULATE FIELD-WISE FARMING COST
    public double calculateFieldCost(
            int cropId, ArrayList<Activity> activities) {

        double total = 0;

        for (Activity a : activities) {
            if (a.getCropId() == cropId) {
                total += a.getCost();
            }
        }

        return total;
    }
}
