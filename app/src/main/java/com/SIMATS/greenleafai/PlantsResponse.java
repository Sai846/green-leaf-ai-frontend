package com.SIMATS.greenleafai;

import com.SIMATS.greenleafai.models.Plant;
import java.util.List;

public class PlantsResponse {
    private String status;
    private String message;
    private List<Plant> data;

    public String getStatus() {
        return status;
    }

    public String getMessage() {
        return message;
    }

    public List<Plant> getData() {
        return data;
    }
}
