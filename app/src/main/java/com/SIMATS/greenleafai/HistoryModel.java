package com.SIMATS.greenleafai;

public class HistoryModel {
    private String id;
    private String diagnosisName;
    private String date;
    private String status;
    private String imageUrl;
    private float confidence;
    private java.util.List<Treatment> treatments;

    public HistoryModel(String id, String diagnosisName, String date, String status, String imageUrl, float confidence, java.util.List<Treatment> treatments) {
        this.id = id;
        this.diagnosisName = diagnosisName;
        this.date = date;
        this.status = status;
        this.imageUrl = imageUrl;
        this.confidence = confidence;
        this.treatments = (treatments != null) ? treatments : new java.util.ArrayList<>();
    }

    public String getId() {
        return id;
    }

    public String getDiagnosisName() {
        return diagnosisName;
    }

    public String getDate() {
        return date;
    }

    public String getStatus() {
        return status;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public float getConfidence() {
        return confidence;
    }

    public java.util.List<com.SIMATS.greenleafai.Treatment> getTreatments() {
        return treatments;
    }
}
