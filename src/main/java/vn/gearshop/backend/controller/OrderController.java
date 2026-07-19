package vn.gearshop.backend.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import vn.gearshop.backend.dto.request.CancelOrderRequest;
import vn.gearshop.backend.dto.request.OrderRequest;
import vn.gearshop.backend.dto.response.OrderResponse;
import vn.gearshop.backend.entity.Order;
import vn.gearshop.backend.entity.OrderStatus;
import vn.gearshop.backend.service.OrderService;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/orders")
@CrossOrigin(origins = "*")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @PostMapping("/checkout")
    public String checkout(@RequestBody OrderRequest request) {
        return orderService.placeOrder(request);
    }

    @GetMapping
    public List<OrderResponse> getAllOrders() {
        return orderService.getAllOrders();
    }

    @GetMapping("/user/{userId}")
    public List<OrderResponse> getOrdersByUserId(@PathVariable Long userId) {
        return orderService.getOrderResponsesByUserId(userId);
    }

    @PutMapping("/{id}/status")
    public OrderResponse updateStatus(
            @PathVariable Long id,
            @RequestBody(required = false) Map<String, Object> body,
            @RequestParam(required = false) String status
    ) {
        String statusText = status;

        if ((statusText == null || statusText.isBlank()) && body != null && body.get("status") != null) {
            statusText = body.get("status").toString();
        }

        if (statusText == null || statusText.isBlank()) {
            throw new RuntimeException("Thiếu trạng thái đơn hàng");
        }

        OrderStatus newStatus = OrderStatus.valueOf(statusText.toUpperCase());

        Order updatedOrder = orderService.updateOrderStatus(id, newStatus);

        return OrderResponse.fromOrder(updatedOrder);
    }

    @DeleteMapping("/{id}")
    public String deleteOrder(@PathVariable Long id) {
        orderService.deleteOrder(id);
        return "Đã xóa đơn hàng khỏi database";
    }

    @PutMapping("/{orderId}/cancel")
    public String cancelOrder(
            @PathVariable Long orderId,
            @RequestBody CancelOrderRequest request
    ) {
        if (request.getUserId() == null) {
            throw new RuntimeException("Thiếu userId!");
        }

        return orderService.cancelOrder(orderId, request.getUserId());
    }
}