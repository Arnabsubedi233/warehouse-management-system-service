package uk.ac.bnu.wms.finance.application.dto;

import java.math.BigDecimal;

public record FinanceSummaryResponse(
    BigDecimal salesTotal,
    BigDecimal purchaseTotal,
    BigDecimal netCashPosition,
    int transactionCount
) {
}
