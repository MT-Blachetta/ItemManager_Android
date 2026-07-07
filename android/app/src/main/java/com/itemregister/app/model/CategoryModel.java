package com.itemregister.app.model;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class CategoryModel {
    @SerializedName("id") public Long id;
    @SerializedName("name") public String name;
    @SerializedName("description") public String description;
    @SerializedName("imageData") public String imageData;
    @SerializedName("imageMimeType") public String imageMimeType;
    @SerializedName("iconData") public String iconData;
    @SerializedName("iconMimeType") public String iconMimeType;
    @SerializedName("root") public boolean root;
    @SerializedName("parentId") public Long parentId;
    @SerializedName("parentName") public String parentName;
    @SerializedName("children") public List<CategoryModel> children;
    @SerializedName("itemCount") public int itemCount;

    public String getDisplayName() {
        return name != null ? name : "None";
    }

    @Override
    public String toString() {
        return getDisplayName();
    }
}
