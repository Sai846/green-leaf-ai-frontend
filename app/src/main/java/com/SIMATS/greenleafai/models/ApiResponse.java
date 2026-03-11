package com.SIMATS.greenleafai.models;

import java.util.List;

public class ApiResponse<T> {
    private String status;
    private String message;
    private T data;

    // For lists (like history or plants)
    private List<T> dataList;

    public String getStatus() {
        return status;
    }

    public String getMessage() {
        return message;
    }

    // Sometimes 'data' is a single object, sometimes it's an array.
    // We'll use specific response classes if GSON struggles with generics,
    // but this is a good base.
    public T getData() {
        return data;
    }

    public List<T> getDataList() {
        return dataList;
    }
}
