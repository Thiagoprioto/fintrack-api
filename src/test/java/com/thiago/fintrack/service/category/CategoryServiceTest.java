package com.thiago.fintrack.service.category;

import com.thiago.fintrack.dto.request.category.CategoryRequest;
import com.thiago.fintrack.dto.response.category.CategoryResponse;
import com.thiago.fintrack.entity.Category;
import com.thiago.fintrack.entity.User;
import com.thiago.fintrack.exception.AlreadyExistsException;
import com.thiago.fintrack.exception.NotFoundException;
import com.thiago.fintrack.repository.CategoryRepository;
import com.thiago.fintrack.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CategoryServiceTest {
    @Mock
    private CategoryRepository categoryRepository;
    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private CategoryService categoryService;

    @Test
    void createShouldReturnCreatedCategory() {
        User user = new User(1L, "Thiago");
        Category saved = new Category(10L, "Alimentação", user);
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(categoryRepository.existsByUserIdAndName(1L, "Alimentação")).thenReturn(false);
        when(categoryRepository.save(any(Category.class))).thenReturn(saved);

        CategoryResponse response = categoryService.create(1L, new CategoryRequest("Alimentação"));

        assertEquals(10L, response.id());
        assertEquals("Alimentação", response.name());
    }

    @Test
    void createShouldRejectDuplicateCategory() {
        User user = new User(1L, "Thiago");
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(categoryRepository.existsByUserIdAndName(1L, "Alimentação")).thenReturn(true);

        assertThrows(AlreadyExistsException.class,
                () -> categoryService.create(1L, new CategoryRequest("Alimentação")));
    }

    @Test
    void findAllShouldMapCategories() {
        User user = new User(1L, "Thiago");
        when(categoryRepository.findByUserId(1L)).thenReturn(List.of(
                new Category(10L, "Alimentação", user),
                new Category(11L, "Transporte", user)));

        List<CategoryResponse> response = categoryService.findAll(1L);

        assertEquals(2, response.size());
        assertEquals("Transporte", response.get(1).name());
    }

    @Test
    void deleteShouldRemoveOwnedCategory() {
        User user = new User(1L, "Thiago");
        Category category = new Category(10L, "Alimentação", user);
        when(categoryRepository.findByIdAndUserId(10L, 1L)).thenReturn(Optional.of(category));

        categoryService.delete(1L, 10L);

        verify(categoryRepository).delete(category);
    }

    @Test
    void updateShouldThrowWhenCategoryIsNotFound() {
        when(categoryRepository.findByIdAndUserId(99L, 1L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class,
                () -> categoryService.update(1L, 99L, new CategoryRequest("Nova")));
    }
}
