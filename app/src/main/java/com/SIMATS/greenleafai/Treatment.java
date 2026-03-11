package com.SIMATS.greenleafai;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;

public class Treatment implements Serializable {
    @SerializedName("title")
    private String title;

    @SerializedName("description")
    private String description;

    @SerializedName("icon_type")
    private String iconType;

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getIconType() {
        return iconType;
    }
}
