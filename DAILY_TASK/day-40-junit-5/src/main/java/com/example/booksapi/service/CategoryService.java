package com.example.booksapi.service;

import com.example.booksapi.dto.CategoryRequest;
import com.example.booksapi.dto.CategoryResponse;
import com.example.booksapi.dto.PagedResponse;
import com.example.booksapi.exception.DuplicateResourceException;
import com.example.booksapi.exception.ResourceNotFoundException;
import com.example.booksapi.model.Category;
import com.example.booksapi.repository.CategoryRepository;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;
import java.util.Set;

/**
 * Day 34 Category service using constructor injection, DTO mapping,
 * duplicate checks, pagination, optimistic locking, and @Transactional boundaries.
 */
@Service
@Transactional(readOnly = true)
public class CategoryService {

    private static final Set<String> ALLOWED_SORTS = Set.of("id", "name", "createdAt", "updatedAt");

    private final CategoryRepository categories;

    public CategoryService(CategoryRepository categories) {
        this.categories = categories;
    }

    public PagedResponse<CategoryResponse> findAll(Pageable pageable) {
        Pageable sanitized = sanitizePageable(pageable);
        Page<CategoryResponse> page = categories.findAll(sanitized).map(this::toResponse);
        return PagedResponse.from(page);
    }

    public CategoryResponse findById(Long id) {
        return toResponse(getEntity(id));
    }

    @Transactional
    public CategoryResponse create(CategoryRequest request) {
        String name = request.name().trim();
        if (categories.existsByNameIgnoreCase(name)) {
            throw new DuplicateResourceException("Category '" + name + "' already exists.");
        }
        Category saved = categories.saveAndFlush(new Category(name, normalize(request.description())));
        return toResponse(saved);
    }

    @Transactional
    public CategoryResponse update(Long id, CategoryRequest request) {
        Category category = getEntity(id);
        if (request.version() != null && !Objects.equals(category.getVersion(), request.version())) {
            throw new OptimisticLockingFailureException(
                    "Stale version for category " + id
                            + ": expected=" + request.version() + ", actual=" + category.getVersion());
        }
        String newName = request.name().trim();
        if (!category.getName().equalsIgnoreCase(newName) && categories.existsByNameIgnoreCase(newName)) {
            throw new DuplicateResourceException("Category '" + newName + "' already exists.");
        }
        category.setName(newName);
        category.setDescription(normalize(request.description()));
        return toResponse(categories.saveAndFlush(category));
    }

    @Transactional
    public void delete(Long id) {
        if (!categories.existsById(id)) {
            throw new ResourceNotFoundException("Category not found: " + id);
        }
        categories.deleteById(id);
    }

    private Category getEntity(Long id) {
        return categories.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found: " + id));
    }

    private String normalize(String value) {
        return value == null ? null : value.trim();
    }

    private CategoryResponse toResponse(Category category) {
        return new CategoryResponse(
                category.getId(),
                category.getName(),
                category.getDescription(),
                category.getCreatedAt(),
                category.getUpdatedAt(),
                category.getVersion()
        );
    }

    private Pageable sanitizePageable(Pageable pageable) {
        int page = Math.max(0, pageable.getPageNumber());
        int size = pageable.getPageSize() <= 0 ? 10 : Math.min(pageable.getPageSize(), 50);
        if (pageable.getSort().isUnsorted()) {
            return PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "name"));
        }
        for (Sort.Order order : pageable.getSort()) {
            if (!ALLOWED_SORTS.contains(order.getProperty())) {
                throw new IllegalArgumentException("Unsupported sort field: " + order.getProperty());
            }
        }
        return PageRequest.of(page, size, pageable.getSort());
    }
}
