package uk.ac.bnu.wms.orders.application;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.stereotype.Service;
import uk.ac.bnu.wms.finance.domain.FinancialTransactionRepository;
import uk.ac.bnu.wms.finance.domain.SaleTransaction;
import uk.ac.bnu.wms.inventory.domain.StockItem;
import uk.ac.bnu.wms.inventory.domain.StockItemRepository;
import uk.ac.bnu.wms.orders.application.dto.CreateCustomerOrderRequest;
import uk.ac.bnu.wms.orders.application.dto.CustomerOrderResponse;
import uk.ac.bnu.wms.orders.application.dto.OrderLineResponse;
import uk.ac.bnu.wms.orders.domain.CustomerOrder;
import uk.ac.bnu.wms.orders.domain.CustomerOrderRepository;
import uk.ac.bnu.wms.orders.domain.OrderLine;
import uk.ac.bnu.wms.shared.application.BusinessRuleViolationException;
import uk.ac.bnu.wms.shared.application.ResourceNotFoundException;

@Service
public class OrderApplicationService {

    private final CustomerOrderRepository customerOrderRepository;
    private final StockItemRepository stockItemRepository;
    private final FinancialTransactionRepository financialTransactionRepository;

    public OrderApplicationService(
        CustomerOrderRepository customerOrderRepository,
        StockItemRepository stockItemRepository,
        FinancialTransactionRepository financialTransactionRepository
    ) {
        this.customerOrderRepository = customerOrderRepository;
        this.stockItemRepository = stockItemRepository;
        this.financialTransactionRepository = financialTransactionRepository;
    }

    public List<CustomerOrderResponse> listOrders() {
        return customerOrderRepository.findAll().stream()
            .map(this::toResponse)
            .toList();
    }

    public CustomerOrderResponse getOrder(UUID orderId) {
        return toResponse(findOrder(orderId));
    }

    public CustomerOrderResponse createOrder(CreateCustomerOrderRequest request) {
        List<OrderLine> orderLines = request.orderLines().stream()
            .map(lineRequest -> {
                StockItem stockItem = findStockItem(lineRequest.stockItemId());
                return new OrderLine(
                    stockItem.getId(),
                    stockItem.getName(),
                    lineRequest.quantity(),
                    lineRequest.unitSalePrice()
                );
            })
            .toList();

        CustomerOrder customerOrder = new CustomerOrder(
            UUID.randomUUID(),
            request.customerName(),
            uk.ac.bnu.wms.orders.domain.OrderStatus.DRAFT,
            orderLines
        );

        return toResponse(customerOrderRepository.save(customerOrder));
    }

    public CustomerOrderResponse confirmOrder(UUID orderId) {
        CustomerOrder customerOrder = findOrder(orderId);
        try {
            customerOrder.confirm();
        } catch (IllegalStateException exception) {
            throw new BusinessRuleViolationException(exception.getMessage());
        }
        return toResponse(customerOrderRepository.save(customerOrder));
    }

    public CustomerOrderResponse fulfillOrder(UUID orderId) {
        CustomerOrder customerOrder = findOrder(orderId);
        ensureStockCanBeAllocated(customerOrder);

        try {
            customerOrder.fulfill();
        } catch (IllegalStateException exception) {
            throw new BusinessRuleViolationException(exception.getMessage());
        }

        customerOrder.getOrderLines().forEach(orderLine -> {
            StockItem stockItem = findStockItem(orderLine.getStockItemId());
            stockItem.allocateStock(orderLine.getQuantity());
            stockItemRepository.save(stockItem);
        });

        financialTransactionRepository.save(new SaleTransaction(
            UUID.randomUUID(),
            "Sale to " + customerOrder.getCustomerName(),
            LocalDate.now(),
            customerOrder.totalValue()
        ));

        return toResponse(customerOrderRepository.save(customerOrder));
    }

    private CustomerOrder findOrder(UUID orderId) {
        return customerOrderRepository.findById(orderId)
            .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + orderId));
    }

    private StockItem findStockItem(UUID stockItemId) {
        return stockItemRepository.findById(stockItemId)
            .orElseThrow(() -> new ResourceNotFoundException("Stock item not found: " + stockItemId));
    }

    private void ensureStockCanBeAllocated(CustomerOrder customerOrder) {
        Map<UUID, Integer> requestedQuantities = new LinkedHashMap<>();
        customerOrder.getOrderLines().forEach(orderLine ->
            requestedQuantities.merge(orderLine.getStockItemId(), orderLine.getQuantity(), Integer::sum)
        );

        requestedQuantities.forEach((stockItemId, requestedQuantity) -> {
            StockItem stockItem = findStockItem(stockItemId);
            if (requestedQuantity > stockItem.getQuantityOnHand()) {
                throw new BusinessRuleViolationException(
                    "Not enough stock is available for " + stockItem.getName()
                );
            }
        });
    }

    private CustomerOrderResponse toResponse(CustomerOrder customerOrder) {
        List<OrderLineResponse> orderLines = customerOrder.getOrderLines().stream()
            .map(orderLine -> new OrderLineResponse(
                orderLine.getStockItemId(),
                orderLine.getProductName(),
                orderLine.getQuantity(),
                orderLine.getUnitSalePrice(),
                orderLine.lineTotal()
            ))
            .toList();

        return new CustomerOrderResponse(
            customerOrder.getId(),
            customerOrder.getCustomerName(),
            customerOrder.getStatus(),
            customerOrder.totalValue(),
            orderLines
        );
    }
}
