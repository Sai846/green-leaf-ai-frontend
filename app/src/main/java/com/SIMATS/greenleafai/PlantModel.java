package com.SIMATS.greenleafai;

public class PlantModel {
    private String id;
    private String name;
    private String location;
    private String species;
    private String healthStatus;
    private String dateAdded;
    private String imageUrl; // Kept generic for URL or local Path

    public PlantModel(String id, String name, String location, String species, String healthStatus, String dateAdded,
            String imageUrl) {
        this.id = id;
        this.name = name;
        this.location = location;
        this.species = species;
        this.healthStatus = healthStatus;
        this.dateAdded = dateAdded;
        this.imageUrl = imageUrl;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getLocation() {
        return location;
    }

    public String getSpecies() {
        return species;
    }

    public String getHealthStatus() {
        return healthStatus;
    }

    public String getDateAdded() {
        return dateAdded;
    }

    public String getImageUrl() {
        return imageUrl;
    }
}
