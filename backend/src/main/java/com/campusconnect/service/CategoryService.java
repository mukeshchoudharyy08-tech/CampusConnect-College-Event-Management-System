package com.campusconnect.service;

import com.campusconnect.dto.CategoryDto;
import com.campusconnect.entity.EventCategory;
import com.campusconnect.entity.User;
import com.campusconnect.exception.ApiException;
import com.campusconnect.repository.EventCategoryRepository;
import com.campusconnect.repository.EventRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CategoryService {

    private final EventCategoryRepository categoryRepository;
    private final EventRepository eventRepository;
    private final ActivityLogService activityLogService;

    public CategoryService(EventCategoryRepository categoryRepository,
                           EventRepository eventRepository,
                           ActivityLogService activityLogService) {
        this.categoryRepository = categoryRepository;
        this.eventRepository = eventRepository;
        this.activityLogService = activityLogService;
    }

    public List<CategoryDto.CategoryResponse> getAllCategories() {
        return categoryRepository.findAllByOrderByNameAsc().stream()
                .map(c -> CategoryDto.CategoryResponse.fromEntity(c, eventRepository.countByCategoryId(c.getId())))
                .toList();
    }

    @Transactional
    public CategoryDto.CategoryResponse createCategory(CategoryDto.CategoryRequest request, User admin) {
        if (categoryRepository.existsByNameIgnoreCase(request.getName().trim())) {
            throw new ApiException(HttpStatus.CONFLICT, "Category '" + request.getName() + "' already exists");
        }
        EventCategory category = new EventCategory();
        category.setName(request.getName().trim());
        category.setDescription(request.getDescription());
        category.setIcon(request.getIcon() != null && !request.getIcon().isBlank() ? request.getIcon() : "bi-tag");
        category.setColor(request.getColor() != null && !request.getColor().isBlank() ? request.getColor() : "#4f46e5");
        EventCategory saved = categoryRepository.save(category);
        activityLogService.log(admin, "CATEGORY_CREATED", "CATEGORY", saved.getId(), "Created category " + saved.getName());
        return CategoryDto.CategoryResponse.fromEntity(saved, 0);
    }

    @Transactional
    public CategoryDto.CategoryResponse updateCategory(Long id, CategoryDto.CategoryRequest request, User admin) {
        EventCategory category = categoryRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Category not found"));
        String trimmedName = request.getName().trim();
        categoryRepository.findByNameIgnoreCase(trimmedName).ifPresent(existing -> {
            if (!existing.getId().equals(id)) {
                throw new ApiException(HttpStatus.CONFLICT, "Another category with this name already exists");
            }
        });
        category.setName(trimmedName);
        category.setDescription(request.getDescription());
        if (request.getIcon() != null && !request.getIcon().isBlank()) {
            category.setIcon(request.getIcon());
        }
        if (request.getColor() != null && !request.getColor().isBlank()) {
            category.setColor(request.getColor());
        }
        EventCategory saved = categoryRepository.save(category);
        activityLogService.log(admin, "CATEGORY_UPDATED", "CATEGORY", saved.getId(), "Updated category " + saved.getName());
        return CategoryDto.CategoryResponse.fromEntity(saved, eventRepository.countByCategoryId(saved.getId()));
    }

    @Transactional
    public void deleteCategory(Long id, User admin) {
        EventCategory category = categoryRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Category not found"));
        long count = eventRepository.countByCategoryId(id);
        if (count > 0) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Cannot delete category that is used by " + count + " event(s)");
        }
        categoryRepository.delete(category);
        activityLogService.log(admin, "CATEGORY_DELETED", "CATEGORY", id, "Deleted category " + category.getName());
    }
}
