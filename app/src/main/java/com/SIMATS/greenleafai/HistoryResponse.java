package com.SIMATS.greenleafai;

import com.SIMATS.greenleafai.models.DiagnosisHistory;
import java.util.List;

public class HistoryResponse {
    private String status;
    private String message;
    private List<DiagnosisHistory> data;

    public String getStatus() {
        return status;
    }

    public String getMessage() {
        return message;
    }

    public List<DiagnosisHistory> getData() {
        return data;
    }
}
