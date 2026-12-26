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
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryService {
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;
    private final TransactionRepository transactionRepository;

    @Transactional
    public CategoryResponse create(Long userId, CategoryRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("Usuário não encontrado"));

        if (categoryRepository.existsByUserIdAndName(userId, request.name())) {
            throw new AlreadyExistsException("Categoria já cadastrada");
        }

        Category category = new Category();
        category.setName(request.name());
        category.setUser(user);

        Category saved = categoryRepository.save(category);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<CategoryResponse> findAll(Long userId) {
        return categoryRepository.findByUserId(userId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public CategoryResponse update(Long userId, Long categoryId, CategoryRequest request) {
        Category category = categoryRepository.findByIdAndUserId(categoryId, userId)
                .orElseThrow(() -> new NotFoundException("Categoria não encontrada"));

        if (!category.getName().equals(request.name())
                && categoryRepository.existsByUserIdAndName(userId, request.name())) {
            throw new AlreadyExistsException("Categoria já cadastrada");
        }

        category.setName(request.name());

        return toResponse(category);
    }

    @Transactional
    public void delete(Long userId, Long categoryId){
        Category category = categoryRepository.findByIdAndUserId(categoryId, userId)
                .orElseThrow(() -> new NotFoundException("Categoria não encontrada"));

        if (transactionRepository.existsByCategory_IdAndUser_Id(categoryId, userId)) {
            throw new ResourceInUseException(
                    "Não é possível excluir uma categoria que possui transações vinculadas");
        }

        categoryRepository.delete(category);
    }

    private CategoryResponse toResponse(Category category) {
        return new CategoryResponse(category.getId(), category.getName());
    }
}
