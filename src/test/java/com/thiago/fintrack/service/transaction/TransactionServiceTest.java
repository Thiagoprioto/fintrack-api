package com.thiago.fintrack.service.transaction;

import com.thiago.fintrack.dto.request.transaction.TransactionRequest;
import com.thiago.fintrack.dto.response.transaction.TransactionResponse;
import com.thiago.fintrack.entity.Category;
import com.thiago.fintrack.entity.Transaction;
import com.thiago.fintrack.entity.User;
import com.thiago.fintrack.enums.TransactionType;
import com.thiago.fintrack.exception.NotFoundException;
import com.thiago.fintrack.repository.CategoryRepository;
import com.thiago.fintrack.repository.TransactionRepository;
import com.thiago.fintrack.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {
    @Mock
    private TransactionRepository transactionRepository;
    @Mock
    private CategoryRepository categoryRepository;
    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private TransactionService transactionService;

    @Test
    void createShouldSaveAndReturnTransaction() {
        User user = new User(1L, "Thiago");
        Category category = new Category(10L, "Alimentação", user);
        TransactionRequest request = new TransactionRequest(
                "Mercado", new BigDecimal("150.50"), TransactionType.EXPENSE,
                LocalDate.of(2026, 12, 24), 10L);
        Transaction saved = new Transaction(
                20L, request.amount(), request.type(), request.description(),
                request.date(), category, user);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(categoryRepository.findByIdAndUserId(10L, 1L)).thenReturn(Optional.of(category));
        when(transactionRepository.save(any(Transaction.class))).thenReturn(saved);

        TransactionResponse response = transactionService.create(1L, request);

        assertEquals(20L, response.id());
        assertEquals("Mercado", response.description());
        assertEquals("Alimentação", response.categoryName());
        verify(transactionRepository).save(any(Transaction.class));
    }

    @Test
    void findAllShouldFilterByDateRange() {
        LocalDate start = LocalDate.of(2026, 12, 1);
        LocalDate end = LocalDate.of(2026, 12, 31);
        User user = new User(1L, "Thiago");
        Category category = new Category(10L, "Salário", user);
        Transaction transaction = new Transaction(
                20L, new BigDecimal("3000"), TransactionType.INCOME, "Salário",
                LocalDate.of(2026, 12, 5), category, user);

        when(transactionRepository.findByUserIdAndDateBetween(1L, start, end))
                .thenReturn(List.of(transaction));

        List<TransactionResponse> response = transactionService.findAll(1L, start, end);

        assertEquals(1, response.size());
        assertEquals("Salário", response.get(0).description());
    }

    @Test
    void updateShouldUpdateExistingTransaction() {
        User user = new User(1L, "Thiago");
        Category oldCategory = new Category(10L, "Antiga", user);
        Category newCategory = new Category(11L, "Nova", user);
        Transaction transaction = new Transaction(
                20L, new BigDecimal("50"), TransactionType.EXPENSE, "Antigo",
                LocalDate.of(2026, 12, 1), oldCategory, user);
        TransactionRequest request = new TransactionRequest(
                "Atualizado", new BigDecimal("75"), TransactionType.EXPENSE,
                LocalDate.of(2026, 12, 20), 11L);

        when(transactionRepository.findByIdAndUserId(20L, 1L)).thenReturn(Optional.of(transaction));
        when(categoryRepository.findByIdAndUserId(11L, 1L)).thenReturn(Optional.of(newCategory));

        TransactionResponse response = transactionService.update(1L, 20L, request);

        assertEquals("Atualizado", response.description());
        assertEquals(new BigDecimal("75"), response.amount());
        assertEquals("Nova", response.categoryName());
    }

    @Test
    void deleteShouldThrowWhenTransactionDoesNotExist() {
        when(transactionRepository.findByIdAndUserId(99L, 1L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> transactionService.delete(1L, 99L));
    }
}