package com.thiago.fintrack.service.transaction;
import com.thiago.fintrack.dto.request.transaction.TransactionRequest;
import com.thiago.fintrack.dto.response.transaction.TransactionResponse;
import com.thiago.fintrack.entity.Category;
import com.thiago.fintrack.entity.Transaction;
import com.thiago.fintrack.entity.User;
import com.thiago.fintrack.exception.InvalidDateException;
import com.thiago.fintrack.exception.NotFoundException;
import com.thiago.fintrack.repository.CategoryRepository;
import com.thiago.fintrack.repository.TransactionRepository;
import com.thiago.fintrack.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;

    @Transactional
    public TransactionResponse create(Long userId, TransactionRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("Usuário não encontrado"));
        Category category = findCategory(request.categoryId(), userId);

        Transaction transaction = new Transaction();
        transaction.setUser(user);
        fill(transaction, request, category);

        return toResponse(transactionRepository.save(transaction));
    }

    @Transactional(readOnly = true)
    public List<TransactionResponse> findAll(Long userId, LocalDate start, LocalDate end) {
        if ((start == null) != (end == null)) {
            throw new InvalidDateException("As datas inicial e final devem ser informadas juntas");
        }
        if (start != null && start.isAfter(end)) {
            throw new InvalidDateException("A data inicial não pode ser depois da data final");
        }

        List<Transaction> transactions = (start != null && end != null)
                ? transactionRepository.findByUserIdAndDateBetween(userId, start, end)
                : transactionRepository.findByUserId(userId);

        return transactions.stream().map(this::toResponse).toList();
    }
    @Transactional
    public TransactionResponse update(Long userId, Long transactionId, TransactionRequest request) {
        Transaction transaction = findTransaction(transactionId, userId);
        Category category = findCategory(request.categoryId(), userId);

        fill(transaction, request, category);

        return toResponse(transaction);
    }

    @Transactional
    public void delete(Long userId, Long transactionId) {
        transactionRepository.delete(findTransaction(transactionId, userId));
    }

    private Transaction findTransaction(Long transactionId, Long userId) {
        return transactionRepository.findByIdAndUserId(transactionId, userId)
                .orElseThrow(() -> new NotFoundException("Transação não encontrada"));
    }

    private Category findCategory(Long categoryId, Long userId) {
        return categoryRepository.findByIdAndUserId(categoryId, userId)
                .orElseThrow(() -> new NotFoundException("Categoria não encontrada"));
    }

    private void fill(Transaction transaction, TransactionRequest request, Category category) {
        transaction.setDescription(request.description());
        transaction.setAmount(request.amount());
        transaction.setType(request.type());
        transaction.setDate(request.date());
        transaction.setCategory(category);
    }

    private TransactionResponse toResponse(Transaction t) {
        return new TransactionResponse(
                t.getId(),
                t.getDescription(),
                t.getAmount(),
                t.getType(),
                t.getDate(),
                t.getCategory().getId(),
                t.getCategory().getName());
    }
}
