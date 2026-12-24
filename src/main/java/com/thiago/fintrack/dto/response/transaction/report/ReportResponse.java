package com.thiago.fintrack.dto.response.transaction.report;

import java.math.BigDecimal;

public record ReportResponse(BigDecimal income,
                             BigDecimal expense,
                             BigDecimal balance) {}
