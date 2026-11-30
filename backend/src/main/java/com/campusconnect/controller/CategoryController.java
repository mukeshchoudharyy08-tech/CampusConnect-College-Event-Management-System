package com.campusconnect.controller;

import com.campusconnect.dto.CategoryDto;
import com.campusconnect.entity.User;
import com.campusconnect.security.UserPrincipal;
import com.campusconnect.service.AuthService;
import com.campusconnect.service.CategoryService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    private final CategoryService categoryService;
    private final AuthService authService;

    public CategoryController(CategoryService categoryService, AuthService authService) {
        this.categoryService = categoryService;
        this.authService = authService;
    }

    @GetMapping
    public ResponseEntity<List<CategoryDto.CategoryResponse>> listAll() {
        return ResponseEntity.ok(categoryService.getAllCategories());
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CategoryDto.CategoryResponse> create(
            @Valid @RequestBody CategoryDto.CategoryRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        User admin = authService.getUserEntity(principal.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(categoryService.createCategory(request, admin));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CategoryDto.CategoryResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody CategoryDto.CategoryRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        User admin = authService.getUserEntity(principal.getId());
        return ResponseEntity.ok(categoryService.updateCategory(id, request, admin));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, String>> delete(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal principal) {
        User admin = authService.getUserEntity(principal.getId());
        categoryService.deleteCategory(id, admin);
        return ResponseEntity.ok(Map.of("message", "Category deleted successfully"));
    }
}
