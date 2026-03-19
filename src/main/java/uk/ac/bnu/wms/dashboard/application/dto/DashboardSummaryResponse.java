package uk.ac.bnu.wms.dashboard.application.dto;

import java.math.BigDecimal;
import java.util.List;
import uk.ac.bnu.wms.inventory.domain.StockStatus;

public record DashboardSummaryResponse(
    int activeSuppliers,
    int trackedItems,
    int lowStockItems,
    int openOrders,
    BigDecimal openOrderValue,
    BigDecimal netCashPosition,
    List<LowStockAlert> lowStockAlerts
) {
    public record LowStockAlert(
        String sku,
        String itemName,
        int quantityOnHand,
        int reorderThreshold,
        StockStatus status
    ) {
    }
}

