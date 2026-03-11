package com.SIMATS.greenleafai.models;

public class User {
    private int id;
    private String username;
    private String email;
    private String password; // Used for sending during register/login
    private String phone_number;
    private String location;
    private String profile_image_path;
    private String created_at;
    private int plants_count;
    private int scans_count;

    // Getters
    public int getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getEmail() {
        return email;
    }

    public String getPassword() {
        return password;
    }

    public String getCreatedAt() {
        return created_at;
    }

    public String getPhoneNumber() {
        return phone_number;
    }

    public String getLocation() {
        return location;
    }

    public String getProfileImagePath() {
        return profile_image_path;
    }

    // Setters
    public void setId(int id) {
        this.id = id;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public void setCreatedAt(String created_at) {
        this.created_at = created_at;
    }

    public void setPhoneNumber(String phone_number) {
        this.phone_number = phone_number;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public void setProfileImagePath(String profile_image_path) {
        this.profile_image_path = profile_image_path;
    }

    public int getPlantsCount() {
        return plants_count;
    }

    public void setPlantsCount(int plants_count) {
        this.plants_count = plants_count;
    }

    public int getScansCount() {
        return scans_count;
    }

    public void setScansCount(int scans_count) {
        this.scans_count = scans_count;
    }
}
