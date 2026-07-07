package com.itemregister.app.model;

import com.google.gson.annotations.SerializedName;

public class CategoryRequest {
    @SerializedName("name") public String name;
    @SerializedName("description") public String description;
    @SerializedName("imageData") public String imageData;
    @SerializedName("imageMimeType") public String imageMimeType;
    @SerializedName("iconData") public String iconData;
    @SerializedName("iconMimeType") public String iconMimeType;
    @SerializedName("parentId") public Long parentId;
}
