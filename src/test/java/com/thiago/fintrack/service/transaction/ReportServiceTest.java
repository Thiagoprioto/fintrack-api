package com.thiago.fintrack.service.transaction;

import com.thiago.fintrack.dto.response.transaction.report.ReportResponse;
import com.thiago.fintrack.dto.response.transaction.report.ReportTotalResponse;
import com.thiago.fintrack.enums.TransactionType;
import com.thiago.fintrack.exception.InvalidDateException;
import com.thiago.fintrack.repository.TransactionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReportServiceTest {
    @Mock
    private TransactionRepository transactionRepository;

    @InjectMocks
    private ReportService reportService;

    @Test
    void reportShouldCalculateBalance() {
        LocalDate start = LocalDate.of(2026, 12, 1);
        LocalDate end = LocalDate.of(2026, 12, 31);
        when(transactionRepository.sumByType(1L, TransactionType.INCOME, start, end))
                .thenReturn(new BigDecimal("3000"));
        when(transactionRepository.sumByType(1L, TransactionType.EXPENSE, start, end))
                .thenReturn(new BigDecimal("800"));

        ReportResponse response = reportService.report(1L, start, end);

        assertEquals(new BigDecimal("3000"), response.income());
        assertEquals(new BigDecimal("800"), response.expense());
        assertEquals(new BigDecimal("2200"), response.balance());
        verify(transactionRepository).sumByType(1L, TransactionType.INCOME, start, end);
        verify(transactionRepository).sumByType(1L, TransactionType.EXPENSE, start, end);
    }

    @Test
    void reportShouldRejectInvalidDateRange() {
        LocalDate start = LocalDate.of(2026, 12, 31);
        LocalDate end = LocalDate.of(2026, 12, 1);

        assertThrows(InvalidDateException.class, () -> reportService.report(1L, start, end));
        verifyNoInteractions(transactionRepository);
    }

    @Test
    void reportTotalShouldReturnTotalsByCategory() {
        LocalDate start = LocalDate.of(2026, 12, 1);
        LocalDate end = LocalDate.of(2026, 12, 31);
        List<ReportTotalResponse> totals = List.of(
                new ReportTotalResponse("Alimentação", new BigDecimal("500")));
        when(transactionRepository.totalByCategory(1L, TransactionType.EXPENSE, start, end))
                .thenReturn(totals);

        List<ReportTotalResponse> response =
                reportService.reportTotal(1L, start, end, TransactionType.EXPENSE);

        assertEquals(totals, response);
        verify(transactionRepository).totalByCategory(1L, TransactionType.EXPENSE, start, end);
    }

    @Test
    void reportTotalShouldRejectInvalidDateRange() {
        LocalDate start = LocalDate.of(2026, 12, 31);
        LocalDate end = LocalDate.of(2026, 12, 1);

        assertThrows(InvalidDateException.class,
                () -> reportService.reportTotal(1L, start, end, TransactionType.EXPENSE));

        verifyNoInteractions(transactionRepository);
    }
}
