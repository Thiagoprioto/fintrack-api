package com.thiago.fintrack.dto.response.transaction.report;

import java.math.BigDecimal;

public record ReportTotalResponse(String categoryName,
                                  BigDecimal total) {
}
