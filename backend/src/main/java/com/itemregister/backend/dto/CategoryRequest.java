package com.itemregister.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CategoryRequest {

    @NotBlank(message = "Name is required")
    @Size(max = 100, message = "Name must be at most 100 characters")
    private String name;

    private String description;
    private String imageData;
    private String imageMimeType;
    private String iconData;
    private String iconMimeType;
    private Long parentId;
}
