package uk.ac.bnu.wms.orders.domain;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CustomerOrderRepository {

    List<CustomerOrder> findAll();

    Optional<CustomerOrder> findById(UUID orderId);

    CustomerOrder save(CustomerOrder customerOrder);
}
