
package model;

import java.time.LocalDate;

public class Activity {
    private int activityId;
    private int cropId;
    private String activityName;
    private LocalDate dueDate;
    private String workerName;
    private double cost;
    private String status;

    public Activity(int activityId, int cropId, String activityName,
                    LocalDate dueDate, String workerName, double cost) {
        this.activityId = activityId;
        this.cropId = cropId;
        this.activityName = activityName;
        this.dueDate = dueDate;
        this.workerName = workerName;
        this.cost = cost;
        this.status = "Pending";
    }

    public int getActivityId() {
        return activityId;
    }

    public int getCropId() {
        return cropId;
    }

    public String getActivityName() {
        return activityName;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public String getWorkerName() {
        return workerName;
    }

    public double getCost() {
        return cost;
    }

    public String getStatus() {
        return status;
    }

    public void completeActivity() {
        status = "Completed";
    }

    public boolean isOverdue() {
        return status.equals("Pending")
                && dueDate.isBefore(LocalDate.now());
    }
}

