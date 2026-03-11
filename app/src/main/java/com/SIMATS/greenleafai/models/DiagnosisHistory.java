package com.SIMATS.greenleafai.models;

public class DiagnosisHistory {
    private int id;
    private Integer user_id;
    private String disease_name;
    private float confidence;
    private String image_path;
    private String created_at;
    private java.util.List<com.SIMATS.greenleafai.Treatment> treatments;

    // Getters
    public int getId() {
        return id;
    }

    public Integer getUserId() {
        return user_id;
    }

    public String getDiseaseName() {
        return disease_name;
    }

    public float getConfidence() {
        return confidence;
    }

    public String getImagePath() {
        return image_path;
    }

    public String getCreatedAt() {
        return created_at;
    }

    public java.util.List<com.SIMATS.greenleafai.Treatment> getTreatments() {
        return treatments;
    }

    // Setters
    public void setId(int id) {
        this.id = id;
    }

    public void setUserId(Integer user_id) {
        this.user_id = user_id;
    }

    public void setDiseaseName(String disease_name) {
        this.disease_name = disease_name;
    }

    public void setConfidence(float confidence) {
        this.confidence = confidence;
    }

    public void setImagePath(String image_path) {
        this.image_path = image_path;
    }

    public void setCreatedAt(String created_at) {
        this.created_at = created_at;
    }

    public void setTreatments(java.util.List<com.SIMATS.greenleafai.Treatment> treatments) {
        this.treatments = treatments;
    }
}
