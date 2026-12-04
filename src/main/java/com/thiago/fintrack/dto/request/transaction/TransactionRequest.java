package com.thiago.fintrack.dto.request.transaction;

import com.thiago.fintrack.enums.TransactionType;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

public record TransactionRequest(
        @NotBlank @Size(max = 255) String description,
        @NotNull @Positive @Digits(integer = 8, fraction = 2) BigDecimal amount,
        @NotNull TransactionType type,
        @NotNull LocalDate date,
        @NotNull Long categoryId
) {}
