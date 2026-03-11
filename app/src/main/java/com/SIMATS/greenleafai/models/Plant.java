package com.SIMATS.greenleafai.models;

public class Plant {
    private int id;
    private int user_id;
    private String name;
    private String species;
    private String location;
    private Integer water_frequency_days;
    private String last_watered_date;
    private String image_path;
    private String created_at;

    // Getters
    public int getId() {
        return id;
    }

    public int getUserId() {
        return user_id;
    }

    public String getName() {
        return name;
    }

    public String getSpecies() {
        return species;
    }

    public String getLocation() {
        return location;
    }

    public Integer getWaterFrequencyDays() {
        return water_frequency_days;
    }

    public String getLastWateredDate() {
        return last_watered_date;
    }

    public String getImagePath() {
        return image_path;
    }

    public String getCreatedAt() {
        return created_at;
    }

    // Setters
    public void setId(int id) {
        this.id = id;
    }

    public void setUserId(int user_id) {
        this.user_id = user_id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setSpecies(String species) {
        this.species = species;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public void setWaterFrequencyDays(Integer water_frequency_days) {
        this.water_frequency_days = water_frequency_days;
    }

    public void setLastWateredDate(String last_watered_date) {
        this.last_watered_date = last_watered_date;
    }

    public void setImagePath(String image_path) {
        this.image_path = image_path;
    }

    public void setCreatedAt(String created_at) {
        this.created_at = created_at;
    }
}
