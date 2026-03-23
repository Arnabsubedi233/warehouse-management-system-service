package uk.ac.bnu.wms.orders.application;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;
import uk.ac.bnu.wms.finance.infrastructure.InMemoryFinancialTransactionRepository;
import uk.ac.bnu.wms.inventory.infrastructure.InMemoryStockItemRepository;
import uk.ac.bnu.wms.orders.application.dto.CreateCustomerOrderRequest;
import uk.ac.bnu.wms.orders.application.dto.CreateOrderLineRequest;
import uk.ac.bnu.wms.orders.domain.OrderStatus;
import uk.ac.bnu.wms.orders.infrastructure.InMemoryCustomerOrderRepository;

class OrderApplicationServiceTest {

    @Test
    void shouldCreateDraftOrderFromStockItems() {
        InMemoryCustomerOrderRepository customerOrderRepository = new InMemoryCustomerOrderRepository();
        OrderApplicationService service = new OrderApplicationService(
            customerOrderRepository,
            new InMemoryStockItemRepository(),
            new InMemoryFinancialTransactionRepository()
        );

        var response = service.createOrder(new CreateCustomerOrderRequest(
            "Atlas Engineering",
            List.of(new CreateOrderLineRequest(
                java.util.UUID.fromString("a46cb636-3d08-46d1-a2f6-e9cc90f2fb6c"),
                5,
                new BigDecimal("4.50")
            ))
        ));

        assertEquals(OrderStatus.DRAFT, response.status());
        assertEquals("22.50", response.totalValue().toPlainString());
        assertEquals(4, customerOrderRepository.findAll().size());
    }

    @Test
    void shouldFulfillConfirmedOrderAndRecordSale() {
        InMemoryCustomerOrderRepository customerOrderRepository = new InMemoryCustomerOrderRepository();
        InMemoryStockItemRepository stockItemRepository = new InMemoryStockItemRepository();
        InMemoryFinancialTransactionRepository financialTransactionRepository = new InMemoryFinancialTransactionRepository();
        OrderApplicationService service = new OrderApplicationService(
            customerOrderRepository,
            stockItemRepository,
            financialTransactionRepository
        );

        var confirmedOrderId = customerOrderRepository.findAll().stream()
            .filter(order -> order.getStatus() == OrderStatus.CONFIRMED)
            .findFirst()
            .orElseThrow()
            .getId();

        var response = service.fulfillOrder(confirmedOrderId);

        assertEquals(OrderStatus.FULFILLED, response.status());
        assertEquals(5, financialTransactionRepository.findAll().size());
        assertEquals(62, stockItemRepository.findById(java.util.UUID.fromString("df98a7fa-6868-4f6a-9b82-cdfef5b24071"))
            .orElseThrow()
            .getQuantityOnHand());
    }
}
