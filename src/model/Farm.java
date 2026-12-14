
package model;

public class Farm {
    private int farmId;
    private String farmName;
    private double area;

    public Farm(int farmId, String farmName, double area) {
        this.farmId = farmId;
        this.farmName = farmName;
        this.area = area;
    }

    public int getFarmId() {
        return farmId;
    }

    public String getFarmName() {
        return farmName;
    }

    public double getArea() {
        return area;
    }
}
