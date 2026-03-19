package uk.ac.bnu.wms.orders.infrastructure;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Repository;
import uk.ac.bnu.wms.orders.domain.CustomerOrder;
import uk.ac.bnu.wms.orders.domain.CustomerOrderRepository;
import uk.ac.bnu.wms.orders.domain.OrderLine;
import uk.ac.bnu.wms.orders.domain.OrderStatus;

@Repository
public class InMemoryCustomerOrderRepository implements CustomerOrderRepository {

    private final List<CustomerOrder> orders = List.of(
        new CustomerOrder(
            UUID.fromString("8fb8308d-8614-48bb-bde2-c1ca4cd7d422"),
            "Horizon Logistics",
            OrderStatus.DRAFT,
            List.of(
                new OrderLine(
                    UUID.fromString("a46cb636-3d08-46d1-a2f6-e9cc90f2fb6c"),
                    "Steel Bolts",
                    40,
                    new BigDecimal("4.50")
                ),
                new OrderLine(
                    UUID.fromString("df98a7fa-6868-4f6a-9b82-cdfef5b24071"),
                    "Safety Gloves",
                    10,
                    new BigDecimal("12.00")
                )
            )
        ),
        new CustomerOrder(
            UUID.fromString("490b31b1-70a4-48e7-9a0d-290f97db7d4c"),
            "Crown Build UK",
            OrderStatus.CONFIRMED,
            List.of(
                new OrderLine(
                    UUID.fromString("06ba91fa-c0cc-449a-9cd9-7d5355209a03"),
                    "Safety Helmet",
                    5,
                    new BigDecimal("35.00")
                ),
                new OrderLine(
                    UUID.fromString("ba743932-f91a-4634-9ebf-f7b9257d8f8e"),
                    "Power Cable",
                    10,
                    new BigDecimal("25.00")
                )
            )
        ),
        new CustomerOrder(
            UUID.fromString("8b268fd4-c4ee-422d-a2a2-dc6809d272ce"),
            "Metro Facilities",
            OrderStatus.FULFILLED,
            List.of(
                new OrderLine(
                    UUID.fromString("df98a7fa-6868-4f6a-9b82-cdfef5b24071"),
                    "Safety Gloves",
                    20,
                    new BigDecimal("12.50")
                )
            )
        )
    );

    @Override
    public List<CustomerOrder> findAll() {
        return orders;
    }
}

