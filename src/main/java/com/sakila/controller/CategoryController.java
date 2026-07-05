package com.sakila.controller;

import com.sakila.dto.*;
import com.sakila.service.CategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequiredArgsConstructor
@Tag(name = "2. Categories", description = "Category management")
public class CategoryController {

    private final CategoryService categoryService;

    @PostMapping("/api/admin/categories")
    @Operation(summary = "Create category — ADMIN only",
               security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<CategoryResponse> create(@Valid @RequestBody CategoryRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(categoryService.create(request));
    }

    @GetMapping("/api/categories")
    @Operation(summary = "Get all categories",
               security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<List<CategoryResponse>> findAll() {
        return ResponseEntity.ok(categoryService.findAll());
    }

    @GetMapping("/api/categories/{id}")
    @Operation(summary = "Get category by ID",
               security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<CategoryResponse> findById(@PathVariable Integer id) {
        return ResponseEntity.ok(categoryService.findById(id));
    }

    @PutMapping("/api/admin/categories/{id}")
    @Operation(summary = "Update category — ADMIN only",
               security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<CategoryResponse> update(@PathVariable Integer id,
                                                   @Valid @RequestBody CategoryRequest request) {
        return ResponseEntity.ok(categoryService.update(id, request));
    }

    @DeleteMapping("/api/admin/categories/{id}")
    @Operation(summary = "Delete category — ADMIN only",
               security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        categoryService.delete(id);
        return ResponseEntity.noContent().build();
    }
}