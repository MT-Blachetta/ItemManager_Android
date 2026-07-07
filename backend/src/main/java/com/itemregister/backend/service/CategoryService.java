package com.itemregister.backend.service;

import com.itemregister.backend.dto.CategoryDto;
import com.itemregister.backend.dto.CategoryRequest;
import com.itemregister.backend.entity.Category;
import com.itemregister.backend.repository.CategoryRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;

    @PostConstruct
    @Transactional
    public void initRootCategory() {
        if (categoryRepository.findByRootTrue().isEmpty()) {
            Category root = new Category("None", "Default root category", true);
            categoryRepository.save(root);
        }
    }

    public Category getRootCategory() {
        return categoryRepository.findByRootTrue()
                .orElseThrow(() -> new RuntimeException("Root category not found"));
    }

    public List<CategoryDto> getAllCategories() {
        return categoryRepository.findAll().stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public CategoryDto getCategoryById(Long id) {
        Category cat = categoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Category not found: " + id));
        return toDto(cat);
    }

    public CategoryDto getCategoryTree() {
        Category root = getRootCategory();
        return toDtoWithChildren(root);
    }

    @Transactional
    public CategoryDto createCategory(CategoryRequest request) {
        if (categoryRepository.findByName(request.getName()).isPresent()) {
            throw new IllegalArgumentException("A category with that name already exists");
        }
        Category category = new Category();
        category.setName(request.getName());
        category.setDescription(request.getDescription());
        category.setImageData(request.getImageData());
        category.setImageMimeType(request.getImageMimeType());
        category.setIconData(request.getIconData());
        category.setIconMimeType(request.getIconMimeType());
        category.setRoot(false);

        Long parentId = request.getParentId();
        if (parentId != null) {
            Category parent = categoryRepository.findById(parentId)
                    .orElseThrow(() -> new RuntimeException("Parent category not found: " + parentId));
            category.setParent(parent);
        } else {
            category.setParent(getRootCategory());
        }

        return toDto(categoryRepository.save(category));
    }

    @Transactional
    public CategoryDto updateCategory(Long id, CategoryRequest request) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Category not found: " + id));

        if (category.isRoot()) {
            throw new IllegalArgumentException("The root category cannot be edited");
        }

        categoryRepository.findByName(request.getName()).ifPresent(existing -> {
            if (!existing.getId().equals(id)) {
                throw new IllegalArgumentException("A category with that name already exists");
            }
        });

        category.setName(request.getName());
        category.setDescription(request.getDescription());
        category.setImageData(request.getImageData());
        category.setImageMimeType(request.getImageMimeType());
        category.setIconData(request.getIconData());
        category.setIconMimeType(request.getIconMimeType());

        if (request.getParentId() != null) {
            if (request.getParentId().equals(id)) {
                throw new IllegalArgumentException("A category cannot be its own parent");
            }
            Category parent = categoryRepository.findById(request.getParentId())
                    .orElseThrow(() -> new RuntimeException("Parent category not found"));
            category.setParent(parent);
        } else {
            category.setParent(getRootCategory());
        }

        return toDto(categoryRepository.save(category));
    }

    @Transactional
    public void deleteCategory(Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Category not found: " + id));

        if (category.isRoot()) {
            throw new IllegalArgumentException("The root category cannot be deleted");
        }

        Category root = getRootCategory();
        reassignChildrenToRoot(category, root);

        category.getItems().forEach(item -> item.setCategory(root));
        categoryRepository.delete(category);
    }

    private void reassignChildrenToRoot(Category category, Category root) {
        category.getChildren().forEach(child -> {
            child.setParent(root);
            categoryRepository.save(child);
        });
    }

    private String buildCategoryPath(Category category) {
        List<String> parts = new ArrayList<>();
        Category current = category;
        while (current != null) {
            parts.add(0, current.getName());
            current = current.getParent();
        }
        return String.join(" > ", parts);
    }

    public CategoryDto toDto(Category category) {
        CategoryDto dto = new CategoryDto();
        dto.setId(category.getId());
        dto.setName(category.getName());
        dto.setDescription(category.getDescription());
        dto.setImageData(category.getImageData());
        dto.setImageMimeType(category.getImageMimeType());
        dto.setIconData(category.getIconData());
        dto.setIconMimeType(category.getIconMimeType());
        dto.setRoot(category.isRoot());
        dto.setItemCount(category.getItems().size());
        if (category.getParent() != null) {
            dto.setParentId(category.getParent().getId());
            dto.setParentName(category.getParent().getName());
        }
        return dto;
    }

    private CategoryDto toDtoWithChildren(Category category) {
        CategoryDto dto = toDto(category);
        List<CategoryDto> children = category.getChildren().stream()
                .map(this::toDtoWithChildren)
                .collect(Collectors.toList());
        dto.setChildren(children);
        return dto;
    }
}
