
package service;

import model.Farm;
import model.Crop;
import storage.FileManager;

import java.util.ArrayList;
import java.io.IOException;

public class FarmService {

    private ArrayList<Farm> farms = new ArrayList<>();
    private ArrayList<Crop> crops = new ArrayList<>();

    private FileManager fileManager = new FileManager();

    // LOAD SAVED RECORDS WHEN SERVICE STARTS
    public FarmService() {

        try {
            farms = fileManager.loadFarms();
            crops = fileManager.loadCrops();

            System.out.println("Farm records loaded: " + farms.size());
            System.out.println("Crop records loaded: " + crops.size());

        } catch (IOException e) {
            System.out.println("Error loading farm and crop records.");
        }
    }

    // ADD FARM
    public void addFarm(Farm farm) throws IOException {

        for (Farm f : farms) {
            if (f.getFarmId() == farm.getFarmId()) {
                throw new IllegalArgumentException(
                        "Farm ID already exists.");
            }
        }

        farms.add(farm);

        try {
            fileManager.saveFarms(farms);
        } catch (IOException e) {
            farms.remove(farm);
            throw e;
        }
    }

    // ADD CROP
    public void addCrop(Crop crop) throws IOException {

        boolean farmExists = false;

        for (Farm f : farms) {

            if (f.getFarmId() == crop.getFarmId()) {

                farmExists = true;

                if (crop.getFieldArea() > f.getArea()) {
                    throw new IllegalArgumentException(
                            "Crop area cannot exceed farm area.");
                }

                break;
            }
        }

        if (!farmExists) {
            throw new IllegalArgumentException(
                    "Farm ID does not exist. Register the farm first.");
        }

        for (Crop c : crops) {

            if (c.getCropId() == crop.getCropId()) {
                throw new IllegalArgumentException(
                        "Crop ID already exists.");
            }
        }

        crops.add(crop);

        try {
            fileManager.saveCrops(crops);
        } catch (IOException e) {
            crops.remove(crop);
            throw e;
        }
    }

    // GET FARMS
    public ArrayList<Farm> getFarms() {
        return farms;
    }

    // GET CROPS
    public ArrayList<Crop> getCrops() {
        return crops;
    }
}
