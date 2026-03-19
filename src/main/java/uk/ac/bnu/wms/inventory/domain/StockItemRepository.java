package uk.ac.bnu.wms.inventory.domain;

import java.util.List;

public interface StockItemRepository {

    List<StockItem> findAll();
}

