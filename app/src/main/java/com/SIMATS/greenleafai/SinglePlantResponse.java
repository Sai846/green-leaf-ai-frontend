package com.SIMATS.greenleafai;

import com.SIMATS.greenleafai.models.Plant;

public class SinglePlantResponse {
    private String status;
    private String message;
    private Plant plant;

    public String getStatus() {
        return status;
    }

    public String getMessage() {
        return message;
    }

    public Plant getPlant() {
        return plant;
    }
}
