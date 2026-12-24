package com.thiago.fintrack.service.transaction;

import com.thiago.fintrack.dto.response.transaction.report.ReportResponse;
import com.thiago.fintrack.dto.response.transaction.report.ReportTotalResponse;
import com.thiago.fintrack.enums.TransactionType;
import com.thiago.fintrack.exception.InvalidDateException;
import com.thiago.fintrack.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReportService {

    private final TransactionRepository transactionRepository;

    @Transactional(readOnly = true)
    public ReportResponse report(Long userId, LocalDate start, LocalDate end){

        if (start.isAfter(end)){
            throw new InvalidDateException("a data inicial não pode ser depois da data final");
        }

        BigDecimal income = transactionRepository.sumByType(userId, TransactionType.INCOME, start, end);
        BigDecimal expense = transactionRepository.sumByType(userId, TransactionType.EXPENSE, start, end);
        BigDecimal balance = income.subtract(expense);

        return new ReportResponse(income, expense, balance);
    }

    @Transactional(readOnly = true)
    public List<ReportTotalResponse> reportTotal(Long userId, LocalDate start, LocalDate end, TransactionType type) {

        if (start.isAfter(end)) {
            throw new InvalidDateException("a data inicial não pode ser depois da data final");
        }

        return transactionRepository.totalByCategory(userId, type, start, end);
    }
}
