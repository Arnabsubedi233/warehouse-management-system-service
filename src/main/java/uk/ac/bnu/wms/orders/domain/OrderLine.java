package uk.ac.bnu.wms.orders.domain;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.UUID;

public final class OrderLine {

    private final UUID stockItemId;
    private final String productName;
    private final int quantity;
    private final BigDecimal unitSalePrice;

    public OrderLine(UUID stockItemId, String productName, int quantity, BigDecimal unitSalePrice) {
        this.stockItemId = Objects.requireNonNull(stockItemId, "stockItemId must not be null");
        this.productName = requireText(productName, "productName");
        this.quantity = requirePositive(quantity, "quantity");
        this.unitSalePrice = Objects.requireNonNull(unitSalePrice, "unitSalePrice must not be null");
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

    public BigDecimal getUnitSalePrice() {
        return unitSalePrice;
    }

    public BigDecimal lineTotal() {
        return unitSalePrice.multiply(BigDecimal.valueOf(quantity));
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
}

