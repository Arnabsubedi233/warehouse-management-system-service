package uk.ac.bnu.wms.supplier.domain;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.UUID;

public final class SupplierPurchaseOrderLine {

    private final UUID stockItemId;
    private final String productName;
    private final int quantity;
    private final BigDecimal unitCost;

    public SupplierPurchaseOrderLine(UUID stockItemId, String productName, int quantity, BigDecimal unitCost) {
        this.stockItemId = Objects.requireNonNull(stockItemId, "stockItemId must not be null");
        this.productName = requireText(productName, "productName");
        this.quantity = requirePositive(quantity, "quantity");
        this.unitCost = requirePositive(unitCost, "unitCost");
    }

    public UUID getStockItemId() {
        return stockItemId;
    }

    public String getProductName() {
        return productName;
    }

    public int getQuantity() {
        return quantity;
    }

    public BigDecimal getUnitCost() {
        return unitCost;
    }

    public BigDecimal lineTotal() {
        return unitCost.multiply(BigDecimal.valueOf(quantity));
    }

    private static String requireText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be blank");
        }
        return value;
    }

    private static int requirePositive(int value, String fieldName) {
        if (value <= 0) {
            throw new IllegalArgumentException(fieldName + " must be greater than zero");
        }
        return value;
    }

    private static BigDecimal requirePositive(BigDecimal value, String fieldName) {
        if (value == null || value.signum() <= 0) {
            throw new IllegalArgumentException(fieldName + " must be greater than zero");
        }
        return value;
    }
}
