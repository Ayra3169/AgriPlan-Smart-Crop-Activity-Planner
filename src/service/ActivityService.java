
package service;

import model.Activity;
import storage.FileManager;

import java.util.ArrayList;
import java.io.IOException;
import java.util.Comparator;

public class ActivityService {

    private ArrayList<Activity> activities = new ArrayList<>();

    private FileManager fileManager = new FileManager();

    // LOAD ACTIVITIES WHEN SERVICE STARTS
    public ActivityService() {

        try {
            activities = fileManager.loadActivities();

            System.out.println(
                    "Activity records loaded: " + activities.size());

        } catch (IOException e) {
            System.out.println("Error loading activity records.");
        }
    }

    // ADD ACTIVITY
    public void addActivity(Activity activity) throws IOException {

        for (Activity a : activities) {

            if (a.getActivityId() == activity.getActivityId()) {
                throw new IllegalArgumentException(
                        "Activity ID already exists.");
            }
        }

        activities.add(activity);

        try {
            fileManager.saveActivities(activities);
        } catch (IOException e) {
            activities.remove(activity);
            throw e;
        }
    }

    // COMPLETE ACTIVITY
    public boolean completeActivity(int id) throws IOException {

        for (Activity a : activities) {

            if (a.getActivityId() == id) {

                a.completeActivity();

                fileManager.saveActivities(activities);

                return true;
            }
        }

        return false;
    }

    // GET ALL ACTIVITIES
    public ArrayList<Activity> getActivities() {
        return activities;
    }

    // GET OVERDUE ACTIVITIES
    public ArrayList<Activity> getOverdueActivities() {

        ArrayList<Activity> overdue = new ArrayList<>();

        for (Activity a : activities) {

            if (a.isOverdue()) {
                overdue.add(a);
            }
        }

        // SORT ACTIVITIES BY DUE DATE USING COMPARATOR
        overdue.sort(
                Comparator.comparing(Activity::getDueDate));

        return overdue;
    }
}
