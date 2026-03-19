package uk.ac.bnu.wms.inventory.web;

import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import uk.ac.bnu.wms.inventory.application.InventoryApplicationService;
import uk.ac.bnu.wms.inventory.application.dto.CreateStockItemRequest;
import uk.ac.bnu.wms.inventory.application.dto.LowStockAlertResponse;
import uk.ac.bnu.wms.inventory.application.dto.ReceiveStockRequest;
import uk.ac.bnu.wms.inventory.application.dto.StockItemResponse;
import uk.ac.bnu.wms.inventory.application.dto.UpdateStockItemRequest;

@RestController
@RequestMapping("/api/inventory")
public class InventoryController {

    private final InventoryApplicationService inventoryApplicationService;

    public InventoryController(InventoryApplicationService inventoryApplicationService) {
        this.inventoryApplicationService = inventoryApplicationService;
    }

    @GetMapping
    public List<StockItemResponse> listStockItems() {
        return inventoryApplicationService.listStockItems();
    }

    @GetMapping("/alerts/low-stock")
    public List<LowStockAlertResponse> listLowStockAlerts() {
        return inventoryApplicationService.listLowStockAlerts();
    }

    @GetMapping("/{stockItemId}")
    public StockItemResponse getStockItem(@PathVariable UUID stockItemId) {
        return inventoryApplicationService.getStockItem(stockItemId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public StockItemResponse createStockItem(@Valid @RequestBody CreateStockItemRequest request) {
        return inventoryApplicationService.createStockItem(request);
    }

    @PutMapping("/{stockItemId}")
    public StockItemResponse updateStockItem(@PathVariable UUID stockItemId, @Valid @RequestBody UpdateStockItemRequest request) {
        return inventoryApplicationService.updateStockItem(stockItemId, request);
    }

    @PostMapping("/{stockItemId}/receipts")
    public StockItemResponse receiveStock(@PathVariable UUID stockItemId, @Valid @RequestBody ReceiveStockRequest request) {
        return inventoryApplicationService.receiveStock(stockItemId, request);
    }
}

