
package model;

public class Worker {
    private int workerId;
    private String workerName;
    private String phone;

    public Worker(int workerId, String workerName, String phone) {
        this.workerId = workerId;
        this.workerName = workerName;
        this.phone = phone;
    }

    public int getWorkerId() {
        return workerId;
    }

    public String getWorkerName() {
        return workerName;
    }

    public String getPhone() {
        return phone;
    }
}

