package com.itemregister.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CategoryDto {
    private Long id;
    private String name;
    private String description;
    private String imageData;
    private String imageMimeType;
    private String iconData;
    private String iconMimeType;
    private boolean root;
    private Long parentId;
    private String parentName;
    private List<CategoryDto> children;
    private int itemCount;
}
