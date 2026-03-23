package uk.ac.bnu.wms.orders.web;

import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import uk.ac.bnu.wms.orders.application.OrderApplicationService;
import uk.ac.bnu.wms.orders.application.dto.CreateCustomerOrderRequest;
import uk.ac.bnu.wms.orders.application.dto.CustomerOrderResponse;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderApplicationService orderApplicationService;

    public OrderController(OrderApplicationService orderApplicationService) {
        this.orderApplicationService = orderApplicationService;
    }

    @GetMapping
    public List<CustomerOrderResponse> listOrders() {
        return orderApplicationService.listOrders();
    }

    @GetMapping("/{orderId}")
    public CustomerOrderResponse getOrder(@PathVariable UUID orderId) {
        return orderApplicationService.getOrder(orderId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CustomerOrderResponse createOrder(@Valid @RequestBody CreateCustomerOrderRequest request) {
        return orderApplicationService.createOrder(request);
    }

    @PostMapping("/{orderId}/confirm")
    public CustomerOrderResponse confirmOrder(@PathVariable UUID orderId) {
        return orderApplicationService.confirmOrder(orderId);
    }

    @PostMapping("/{orderId}/fulfill")
    public CustomerOrderResponse fulfillOrder(@PathVariable UUID orderId) {
        return orderApplicationService.fulfillOrder(orderId);
    }
}
