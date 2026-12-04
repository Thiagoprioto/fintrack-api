package com.thiago.fintrack.dto.response.transaction;

import com.thiago.fintrack.enums.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDate;

public record TransactionResponse(
        Long id,
        String description,
        BigDecimal amount,
        TransactionType type,
        LocalDate date,
        Long categoryId,
        String categoryName
) {}
