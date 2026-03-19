package uk.ac.bnu.wms.orders.domain;

import java.util.List;

public interface CustomerOrderRepository {

    List<CustomerOrder> findAll();
}

