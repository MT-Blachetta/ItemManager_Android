package com.itemregister.app.model;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class ItemModel {
    @SerializedName("id") public Long id;
    @SerializedName("name") public String name;
    @SerializedName("description") public String description;
    @SerializedName("tags") public List<String> tags;
    @SerializedName("imageData") public String imageData;
    @SerializedName("imageMimeType") public String imageMimeType;
    @SerializedName("categoryId") public Long categoryId;
    @SerializedName("categoryName") public String categoryName;
    @SerializedName("categoryPath") public String categoryPath;
    @SerializedName("createdAt") public String createdAt;
    @SerializedName("updatedAt") public String updatedAt;
}
