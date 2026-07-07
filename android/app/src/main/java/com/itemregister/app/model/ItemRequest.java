package com.itemregister.app.model;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class ItemRequest {
    @SerializedName("name") public String name;
    @SerializedName("description") public String description;
    @SerializedName("tags") public List<String> tags;
    @SerializedName("imageData") public String imageData;
    @SerializedName("imageMimeType") public String imageMimeType;
    @SerializedName("categoryId") public Long categoryId;
}
