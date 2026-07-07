package com.itemregister.backend.service;

import com.itemregister.backend.dto.ItemDto;
import com.itemregister.backend.dto.ItemRequest;
import com.itemregister.backend.entity.Category;
import com.itemregister.backend.entity.Item;
import com.itemregister.backend.repository.CategoryRepository;
import com.itemregister.backend.repository.ItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ItemService {

    private final ItemRepository itemRepository;
    private final CategoryRepository categoryRepository;
    private final CategoryService categoryService;

    public List<ItemDto> getAllItems() {
        return itemRepository.findAll().stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public List<ItemDto> getFilteredItems(String name, Long categoryId, String tag) {
        return itemRepository.findByFilters(name, categoryId, tag).stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public ItemDto getItemById(Long id) {
        Item item = itemRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Item not found: " + id));
        return toDto(item);
    }

    public List<String> getAllTags() {
        return itemRepository.findAllDistinctTags();
    }

    @Transactional
    public ItemDto createItem(ItemRequest request) {
        Item item = new Item();
        applyRequest(item, request);
        return toDto(itemRepository.save(item));
    }

    @Transactional
    public ItemDto updateItem(Long id, ItemRequest request) {
        Item item = itemRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Item not found: " + id));
        applyRequest(item, request);
        return toDto(itemRepository.save(item));
    }

    @Transactional
    public void deleteItem(Long id) {
        if (!itemRepository.existsById(id)) {
            throw new RuntimeException("Item not found: " + id);
        }
        itemRepository.deleteById(id);
    }

    private void applyRequest(Item item, ItemRequest request) {
        item.setName(request.getName());
        item.setDescription(request.getDescription());
        item.setImageData(request.getImageData());
        item.setImageMimeType(request.getImageMimeType());

        List<String> tags = request.getTags();
        item.setTags(tags != null ? tags : new ArrayList<>());

        if (request.getCategoryId() != null) {
            Category category = categoryRepository.findById(request.getCategoryId())
                    .orElseThrow(() -> new RuntimeException("Category not found: " + request.getCategoryId()));
            item.setCategory(category);
        } else {
            item.setCategory(categoryService.getRootCategory());
        }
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

    public ItemDto toDto(Item item) {
        ItemDto dto = new ItemDto();
        dto.setId(item.getId());
        dto.setName(item.getName());
        dto.setDescription(item.getDescription());
        dto.setTags(item.getTags());
        dto.setImageData(item.getImageData());
        dto.setImageMimeType(item.getImageMimeType());
        dto.setCreatedAt(item.getCreatedAt());
        dto.setUpdatedAt(item.getUpdatedAt());

        if (item.getCategory() != null) {
            dto.setCategoryId(item.getCategory().getId());
            dto.setCategoryName(item.getCategory().getName());
            dto.setCategoryPath(buildCategoryPath(item.getCategory()));
        }
        return dto;
    }
}
