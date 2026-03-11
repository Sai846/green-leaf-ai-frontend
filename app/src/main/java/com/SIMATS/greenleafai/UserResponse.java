package com.SIMATS.greenleafai;

import com.SIMATS.greenleafai.models.User;

public class UserResponse {
    private String status;
    private String message;
    private User data;

    public String getStatus() {
        return status;
    }

    public String getMessage() {
        return message;
    }

    public User getData() {
        return data;
    }
}
