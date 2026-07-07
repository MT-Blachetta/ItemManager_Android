package com.itemregister.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ItemDto {
    private Long id;
    private String name;
    private String description;
    private List<String> tags;
    private String imageData;
    private String imageMimeType;
    private Long categoryId;
    private String categoryName;
    private String categoryPath;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
