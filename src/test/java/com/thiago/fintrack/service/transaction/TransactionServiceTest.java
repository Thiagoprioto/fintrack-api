package com.thiago.fintrack.service.transaction;

import com.thiago.fintrack.dto.request.transaction.TransactionRequest;
import com.thiago.fintrack.dto.response.transaction.TransactionResponse;
import com.thiago.fintrack.entity.Category;
import com.thiago.fintrack.entity.Transaction;
import com.thiago.fintrack.entity.User;
import com.thiago.fintrack.enums.TransactionType;
import com.thiago.fintrack.exception.InvalidDateException;
import com.thiago.fintrack.exception.NotFoundException;
import com.thiago.fintrack.repository.CategoryRepository;
import com.thiago.fintrack.repository.TransactionRepository;
import com.thiago.fintrack.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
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
        assertEquals(new BigDecimal("150.50"), response.amount());
        assertEquals(TransactionType.EXPENSE, response.type());
        assertEquals(request.date(), response.date());
        assertEquals(10L, response.categoryId());
        assertEquals("Alimentação", response.categoryName());

        ArgumentCaptor<Transaction> transactionCaptor = ArgumentCaptor.forClass(Transaction.class);
        verify(transactionRepository).save(transactionCaptor.capture());
        assertEquals("Mercado", transactionCaptor.getValue().getDescription());
        assertEquals(new BigDecimal("150.50"), transactionCaptor.getValue().getAmount());
        assertEquals(TransactionType.EXPENSE, transactionCaptor.getValue().getType());
        assertEquals(request.date(), transactionCaptor.getValue().getDate());
        assertSame(user, transactionCaptor.getValue().getUser());
        assertSame(category, transactionCaptor.getValue().getCategory());
        verify(userRepository).findById(1L);
        verify(categoryRepository).findByIdAndUserId(10L, 1L);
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
        assertEquals(20L, response.get(0).id());
        assertEquals("Salário", response.get(0).description());
        assertEquals(new BigDecimal("3000"), response.get(0).amount());
        assertEquals(TransactionType.INCOME, response.get(0).type());
        assertEquals(LocalDate.of(2026, 12, 5), response.get(0).date());
        assertEquals(10L, response.get(0).categoryId());
        assertEquals("Salário", response.get(0).categoryName());
        verify(transactionRepository).findByUserIdAndDateBetween(1L, start, end);
        verify(transactionRepository, never()).findByUserId(1L);
    }

    @Test
    void findAllShouldListWithoutDateFilterWhenRangeIsMissing() {
        when(transactionRepository.findByUserId(1L)).thenReturn(List.of());

        List<TransactionResponse> response = transactionService.findAll(1L, null, null);

        assertTrue(response.isEmpty());
        verify(transactionRepository).findByUserId(1L);
        verify(transactionRepository, never()).findByUserIdAndDateBetween(
                any(), any(), any());
    }

    @Test
    void findAllShouldRejectIncompleteDateRange() {
        LocalDate start = LocalDate.of(2026, 12, 1);

        assertThrows(InvalidDateException.class, () -> transactionService.findAll(1L, start, null));
        assertThrows(InvalidDateException.class, () -> transactionService.findAll(1L, null, start));

        verifyNoInteractions(transactionRepository);
    }

    @Test
    void findAllShouldRejectReversedDateRange() {
        LocalDate start = LocalDate.of(2026, 12, 31);
        LocalDate end = LocalDate.of(2026, 12, 1);

        assertThrows(InvalidDateException.class, () -> transactionService.findAll(1L, start, end));

        verifyNoInteractions(transactionRepository);
    }

    @Test
    void createShouldThrowWhenUserDoesNotExist() {
        TransactionRequest request = new TransactionRequest(
                "Mercado", new BigDecimal("150.50"), TransactionType.EXPENSE,
                LocalDate.of(2026, 12, 24), 10L);
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> transactionService.create(1L, request));

        verifyNoInteractions(categoryRepository);
        verify(transactionRepository, never()).save(any(Transaction.class));
    }

    @Test
    void createShouldThrowWhenCategoryDoesNotExist() {
        TransactionRequest request = new TransactionRequest(
                "Mercado", new BigDecimal("150.50"), TransactionType.EXPENSE,
                LocalDate.of(2026, 12, 24), 10L);
        when(userRepository.findById(1L)).thenReturn(Optional.of(new User(1L, "Thiago")));
        when(categoryRepository.findByIdAndUserId(10L, 1L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> transactionService.create(1L, request));

        verify(transactionRepository, never()).save(any(Transaction.class));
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
        assertEquals(TransactionType.EXPENSE, response.type());
        assertEquals(request.date(), response.date());
        assertEquals(11L, response.categoryId());
        assertEquals("Nova", response.categoryName());
        assertEquals("Atualizado", transaction.getDescription());
        assertEquals(new BigDecimal("75"), transaction.getAmount());
        assertEquals(request.date(), transaction.getDate());
        assertSame(newCategory, transaction.getCategory());
        assertSame(user, transaction.getUser());
        verify(transactionRepository).findByIdAndUserId(20L, 1L);
        verify(categoryRepository).findByIdAndUserId(11L, 1L);
    }

    @Test
    void updateShouldThrowWhenTransactionDoesNotExist() {
        TransactionRequest request = new TransactionRequest(
                "Atualizado", new BigDecimal("75"), TransactionType.EXPENSE,
                LocalDate.of(2026, 12, 20), 11L);
        when(transactionRepository.findByIdAndUserId(99L, 1L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> transactionService.update(1L, 99L, request));

        verifyNoInteractions(categoryRepository);
    }

    @Test
    void updateShouldThrowWhenCategoryDoesNotExist() {
        User user = new User(1L, "Thiago");
        Category oldCategory = new Category(10L, "Antiga", user);
        Transaction transaction = new Transaction(
                20L, new BigDecimal("50"), TransactionType.EXPENSE, "Antigo",
                LocalDate.of(2026, 12, 1), oldCategory, user);
        TransactionRequest request = new TransactionRequest(
                "Atualizado", new BigDecimal("75"), TransactionType.EXPENSE,
                LocalDate.of(2026, 12, 20), 11L);
        when(transactionRepository.findByIdAndUserId(20L, 1L)).thenReturn(Optional.of(transaction));
        when(categoryRepository.findByIdAndUserId(11L, 1L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> transactionService.update(1L, 20L, request));

        assertEquals("Antigo", transaction.getDescription());
        assertEquals(new BigDecimal("50"), transaction.getAmount());
        assertSame(oldCategory, transaction.getCategory());
    }

    @Test
    void deleteShouldThrowWhenTransactionDoesNotExist() {
        when(transactionRepository.findByIdAndUserId(99L, 1L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> transactionService.delete(1L, 99L));

        verify(transactionRepository, never()).delete(any(Transaction.class));
    }

    @Test
    void deleteShouldRemoveExistingTransaction() {
        User user = new User(1L, "Thiago");
        Category category = new Category(10L, "Alimentação", user);
        Transaction transaction = new Transaction(
                20L, new BigDecimal("50"), TransactionType.EXPENSE, "Mercado",
                LocalDate.of(2026, 12, 1), category, user);
        when(transactionRepository.findByIdAndUserId(20L, 1L)).thenReturn(Optional.of(transaction));

        transactionService.delete(1L, 20L);

        verify(transactionRepository).delete(transaction);
    }
}