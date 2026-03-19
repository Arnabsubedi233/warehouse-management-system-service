package uk.ac.bnu.wms.inventory.domain;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface StockItemRepository {

    List<StockItem> findAll();

    Optional<StockItem> findById(UUID stockItemId);

    Optional<StockItem> findBySku(String sku);

    List<StockItem> findBySupplierId(UUID supplierId);

    StockItem save(StockItem stockItem);
}
