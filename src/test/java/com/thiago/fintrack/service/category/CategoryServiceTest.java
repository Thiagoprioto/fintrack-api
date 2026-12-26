package com.thiago.fintrack.service.category;

import com.thiago.fintrack.dto.request.category.CategoryRequest;
import com.thiago.fintrack.dto.response.category.CategoryResponse;
import com.thiago.fintrack.entity.Category;
import com.thiago.fintrack.entity.User;
import com.thiago.fintrack.exception.AlreadyExistsException;
import com.thiago.fintrack.exception.NotFoundException;
import com.thiago.fintrack.exception.ResourceInUseException;
import com.thiago.fintrack.repository.CategoryRepository;
import com.thiago.fintrack.repository.TransactionRepository;
import com.thiago.fintrack.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CategoryServiceTest {
    @Mock
    private CategoryRepository categoryRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private TransactionRepository transactionRepository;

    @InjectMocks
    private CategoryService categoryService;

    @Test
    void createShouldReturnCreatedCategory() {
        User user = new User(1L, "Test");
        Category saved = new Category(10L, "Alimentação", user);
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(categoryRepository.existsByUserIdAndName(1L, "Alimentação")).thenReturn(false);
        when(categoryRepository.save(any(Category.class))).thenReturn(saved);

        CategoryResponse response = categoryService.create(1L, new CategoryRequest("Alimentação"));

        assertEquals(10L, response.id());
        assertEquals("Alimentação", response.name());

        ArgumentCaptor<Category> categoryCaptor = ArgumentCaptor.forClass(Category.class);
        verify(categoryRepository).save(categoryCaptor.capture());
        assertEquals("Alimentação", categoryCaptor.getValue().getName());
        assertSame(user, categoryCaptor.getValue().getUser());
    }

    @Test
    void createShouldThrowWhenUserNotFound() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class,
                () -> categoryService.create(1L, new CategoryRequest("Uber")));

        verifyNoInteractions(categoryRepository);
    }

    @Test
    void createShouldRejectDuplicateCategory() {
        User user = new User(1L, "Test");
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(categoryRepository.existsByUserIdAndName(1L, "Alimentação")).thenReturn(true);

        assertThrows(AlreadyExistsException.class,
                () -> categoryService.create(1L, new CategoryRequest("Alimentação")));

        verify(categoryRepository, never()).save(any(Category.class));
    }

    @Test
    void findAllShouldMapCategories() {
        User user = new User(1L, "Test");
        when(categoryRepository.findByUserId(1L)).thenReturn(List.of(
                new Category(10L, "Alimentação", user),
                new Category(11L, "Transporte", user)));

        List<CategoryResponse> response = categoryService.findAll(1L);

        assertEquals(2, response.size());
        assertEquals(10L, response.get(0).id());
        assertEquals("Alimentação", response.get(0).name());
        assertEquals(11L, response.get(1).id());
        assertEquals("Transporte", response.get(1).name());
    }

    @Test
    void deleteShouldRemoveOwnedCategory() {
        User user = new User(1L, "Test");
        Category category = new Category(10L, "Alimentação", user);
        when(categoryRepository.findByIdAndUserId(10L, 1L)).thenReturn(Optional.of(category));

        categoryService.delete(1L, 10L);

        verify(transactionRepository).existsByCategory_IdAndUser_Id(10L, 1L);
        verify(categoryRepository).delete(category);
    }

    @Test
    void deleteShouldRejectCategoryWithTransactions() {
        User user = new User(1L, "Test");
        Category category = new Category(10L, "Alimentação", user);
        when(categoryRepository.findByIdAndUserId(10L, 1L)).thenReturn(Optional.of(category));
        when(transactionRepository.existsByCategory_IdAndUser_Id(10L, 1L)).thenReturn(true);

        assertThrows(ResourceInUseException.class, () -> categoryService.delete(1L, 10L));

        verify(categoryRepository, never()).delete(category);
    }

    @Test
    void updateShouldThrowWhenCategoryIsNotFound() {
        when(categoryRepository.findByIdAndUserId(99L, 1L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class,
                () -> categoryService.update(1L, 99L, new CategoryRequest("Nova")));
    }

    @Test
    void updateShouldThrowWhenCategoryNameAlreadyExists() {
        User user = new User(1L, "Test");
        Category category = new Category(10L, "Alimentação", user);
        when(categoryRepository.findByIdAndUserId(10L, 1L)).thenReturn(Optional.of(category));
        when(categoryRepository.existsByUserIdAndName(1L, "Nova")).thenReturn(true);

        assertThrows(AlreadyExistsException.class,
                () -> categoryService.update(1L, 10L, new CategoryRequest("Nova")));
        assertEquals("Alimentação", category.getName());
    }

    @Test
    void updateShouldModifyExistCategory() {
        User user = new User(1L, "Test");
        Category category = new Category(10L, "Alimentação", user);
        when(categoryRepository.findByIdAndUserId(10L, 1L)).thenReturn(Optional.of(category));
        when(categoryRepository.existsByUserIdAndName(1L, "Uber"))
                .thenReturn(false);

        CategoryResponse response =
                categoryService.update(1L, 10L, new CategoryRequest("Uber"));

        assertEquals("Uber", category.getName());
        assertEquals(10L, response.id());
        assertEquals("Uber", response.name());
    }

    @Test
    void deleteShouldThrowWhenCategoryIsNotFound() {
        when(categoryRepository.findByIdAndUserId(99L, 1L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> categoryService.delete(1L, 99L));
    }
}
