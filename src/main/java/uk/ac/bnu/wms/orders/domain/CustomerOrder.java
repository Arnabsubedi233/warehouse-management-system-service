package uk.ac.bnu.wms.orders.domain;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public final class CustomerOrder {

    private final UUID id;
    private final String customerName;
    private final List<OrderLine> orderLines;
    private OrderStatus status;

    public CustomerOrder(UUID id, String customerName, OrderStatus status, List<OrderLine> orderLines) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        this.customerName = requireText(customerName, "customerName");
        this.status = Objects.requireNonNull(status, "status must not be null");
        if (orderLines == null || orderLines.isEmpty()) {
            throw new IllegalArgumentException("orderLines must not be empty");
        }
        this.orderLines = List.copyOf(orderLines);
    }

    public UUID getId() {
        return id;
    }

    public String getCustomerName() {
        return customerName;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public List<OrderLine> getOrderLines() {
        return orderLines;
    }

    public void confirm() {
        if (status != OrderStatus.DRAFT) {
            throw new IllegalStateException("Only draft orders can be confirmed");
        }
        status = OrderStatus.CONFIRMED;
    }

    public void fulfill() {
        if (status != OrderStatus.CONFIRMED) {
            throw new IllegalStateException("Only confirmed orders can be fulfilled");
        }
        status = OrderStatus.FULFILLED;
    }

    public BigDecimal totalValue() {
        return orderLines.stream()
            .map(OrderLine::lineTotal)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private static String requireText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be blank");
        }
        return value;
    }
}

