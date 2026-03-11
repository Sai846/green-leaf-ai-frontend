package com.SIMATS.greenleafai;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class DiagnosisResponse {
    @SerializedName("status")
    private String status;

    @SerializedName("message")
    private String message;

    @SerializedName("data")
    private DiagnosisData data;

    @SerializedName("history_id")
    private int historyId;

    public String getStatus() {
        return status;
    }

    public String getMessage() {
        return message;
    }

    public DiagnosisData getData() {
        return data;
    }

    public int getHistoryId() {
        return historyId;
    }

    public static class DiagnosisData {
        @SerializedName("disease_name")
        private String diseaseName;

        @SerializedName("confidence")
        private float confidence;

        @SerializedName("is_healthy")
        private boolean isHealthy;

        @SerializedName("treatments")
        private List<Treatment> treatments;

        public String getDiseaseName() {
            return diseaseName;
        }

        public float getConfidence() {
            return confidence;
        }

        public boolean isHealthy() {
            return isHealthy;
        }

        public List<Treatment> getTreatments() {
            return treatments;
        }
    }
}
