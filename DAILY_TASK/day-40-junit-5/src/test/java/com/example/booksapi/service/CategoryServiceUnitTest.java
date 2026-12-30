package com.example.booksapi.service;

import com.example.booksapi.dto.CategoryRequest;
import com.example.booksapi.dto.CategoryResponse;
import com.example.booksapi.exception.DuplicateResourceException;
import com.example.booksapi.exception.ResourceNotFoundException;
import com.example.booksapi.model.Category;
import com.example.booksapi.repository.CategoryRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CategoryServiceUnitTest {

    @Mock
    private CategoryRepository categoryRepository;

    @InjectMocks
    private CategoryService categoryService;

    @Test
    void create_persistsCategory() {
        CategoryRequest req = new CategoryRequest("Science Fiction", "Sci-fi books", null);
        when(categoryRepository.existsByNameIgnoreCase("Science Fiction")).thenReturn(false);
        when(categoryRepository.saveAndFlush(any(Category.class))).thenAnswer(inv -> {
            Category c = inv.getArgument(0);
            ReflectionTestUtils.setField(c, "id", 1L);
            ReflectionTestUtils.setField(c, "version", 0L);
            return c;
        });

        CategoryResponse res = categoryService.create(req);
        assertThat(res.id()).isEqualTo(1L);
        assertThat(res.name()).isEqualTo("Science Fiction");
    }

    @Test
    void create_rejectsDuplicateName() {
        CategoryRequest req = new CategoryRequest("Fiction", "Desc", null);
        when(categoryRepository.existsByNameIgnoreCase("Fiction")).thenReturn(true);

        assertThatThrownBy(() -> categoryService.create(req))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("Fiction");
    }

    @Test
    void update_rejectsStaleVersion() {
        Category existing = new Category("Fiction", "Old");
        ReflectionTestUtils.setField(existing, "id", 2L);
        ReflectionTestUtils.setField(existing, "version", 3L);
        when(categoryRepository.findById(2L)).thenReturn(Optional.of(existing));

        CategoryRequest req = new CategoryRequest("Fiction", "New", 1L);
        assertThatThrownBy(() -> categoryService.update(2L, req))
                .isInstanceOf(OptimisticLockingFailureException.class);
    }

    @Test
    void findById_throwsWhenMissing() {
        when(categoryRepository.findById(404L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> categoryService.findById(404L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void findAll_rejectsUnsupportedSort() {
        PageRequest req = PageRequest.of(0, 10, Sort.by("unknown"));
        assertThatThrownBy(() -> categoryService.findAll(req))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Unsupported sort field");
    }
}
