
package model;

import java.time.LocalDate;

public class Crop {
    private int cropId;
    private int farmId;
    private String cropName;
    private double fieldArea;
    private LocalDate sowingDate;
    private LocalDate harvestDate;

    public Crop(int cropId, int farmId, String cropName,
                double fieldArea, LocalDate sowingDate,
                LocalDate harvestDate) {
        this.cropId = cropId;
        this.farmId = farmId;
        this.cropName = cropName;
        this.fieldArea = fieldArea;
        this.sowingDate = sowingDate;
        this.harvestDate = harvestDate;
    }

    public int getCropId() {
        return cropId;
    }

    public int getFarmId() {
        return farmId;
    }

    public String getCropName() {
        return cropName;
    }

    public double getFieldArea() {
        return fieldArea;
    }

    public LocalDate getSowingDate() {
        return sowingDate;
    }

    public LocalDate getHarvestDate() {
        return harvestDate;
    }
}

