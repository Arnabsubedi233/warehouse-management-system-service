package uk.ac.bnu.wms.inventory.infrastructure;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Repository;
import uk.ac.bnu.wms.inventory.domain.StockItem;
import uk.ac.bnu.wms.inventory.domain.StockItemRepository;

@Repository
public class InMemoryStockItemRepository implements StockItemRepository {

    private final Map<UUID, StockItem> stockItems = new LinkedHashMap<>();

    public InMemoryStockItemRepository() {
        save(new StockItem(
            UUID.fromString("a46cb636-3d08-46d1-a2f6-e9cc90f2fb6c"),
            "BNU-BOLT-100",
            "Steel Bolts",
            UUID.fromString("8d7277f1-4452-4d96-bdc2-e7b0e77e87f1"),
            new BigDecimal("2.50"),
            18,
            20
        ));
        save(new StockItem(
            UUID.fromString("df98a7fa-6868-4f6a-9b82-cdfef5b24071"),
            "BNU-GLOVE-20",
            "Safety Gloves",
            UUID.fromString("b8b0bf0e-7e92-4c90-9f3d-35a86f3d2f34"),
            new BigDecimal("5.40"),
            72,
            30
        ));
        save(new StockItem(
            UUID.fromString("ba743932-f91a-4634-9ebf-f7b9257d8f8e"),
            "BNU-CABLE-5",
            "Power Cable",
            UUID.fromString("d8b7d400-30a0-4813-8f13-a3d337d8898d"),
            new BigDecimal("18.75"),
            0,
            10
        ));
        save(new StockItem(
            UUID.fromString("06ba91fa-c0cc-449a-9cd9-7d5355209a03"),
            "BNU-HELMET-10",
            "Safety Helmet",
            UUID.fromString("b8b0bf0e-7e92-4c90-9f3d-35a86f3d2f34"),
            new BigDecimal("24.90"),
            15,
            12
        ));
    }

    @Override
    public List<StockItem> findAll() {
        return List.copyOf(stockItems.values());
    }

    @Override
    public Optional<StockItem> findById(UUID stockItemId) {
        return Optional.ofNullable(stockItems.get(stockItemId));
    }

    @Override
    public Optional<StockItem> findBySku(String sku) {
        return stockItems.values().stream()
            .filter(item -> item.getSku().equalsIgnoreCase(sku))
            .findFirst();
    }

    @Override
    public List<StockItem> findBySupplierId(UUID supplierId) {
        return stockItems.values().stream()
            .filter(item -> item.getSupplierId().equals(supplierId))
            .toList();
    }

    @Override
    public StockItem save(StockItem stockItem) {
        stockItems.put(stockItem.getId(), stockItem);
        return stockItem;
    }
}
