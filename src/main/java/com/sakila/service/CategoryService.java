package com.sakila.service;

import com.sakila.dto.*;
import com.sakila.entity.Category;
import com.sakila.exception.*;
import com.sakila.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryResponse create(CategoryRequest request) {
        if (categoryRepository.existsByName(request.getName())) {
            throw new DuplicateResourceException(
                "Category '" + request.getName() + "' already exists");
        }
        Category category = new Category();
        category.setName(request.getName());
        return toResponse(categoryRepository.save(category));
    }

    public List<CategoryResponse> findAll() {
        return categoryRepository.findAll().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public CategoryResponse findById(Integer id) {
        return toResponse(getOrThrow(id));
    }

    public CategoryResponse update(Integer id, CategoryRequest request) {
        Category category = getOrThrow(id);
        if (!category.getName().equalsIgnoreCase(request.getName())
                && categoryRepository.existsByName(request.getName())) {
            throw new DuplicateResourceException(
                "Category '" + request.getName() + "' already exists");
        }
        category.setName(request.getName());
        return toResponse(categoryRepository.save(category));
    }

    public void delete(Integer id) {
        Category category = getOrThrow(id);
        try {
            categoryRepository.delete(category);
        } catch (DataIntegrityViolationException e) {
            throw new DuplicateResourceException(
                "Cannot delete category '" + category.getName() +
                "': it is associated with one or more films.");
        }
    }

    private Category getOrThrow(Integer id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                    "Category not found with id: " + id));
    }

    private CategoryResponse toResponse(Category c) {
        return new CategoryResponse(c.getCategoryId(), c.getName());
    }
}