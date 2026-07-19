package vn.gearshop.backend.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import vn.gearshop.backend.entity.Order;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderResponse {

    private Long id;
    private String orderNumber;
    private LocalDateTime orderDate;
    private BigDecimal totalPrice;
    private String status;
    private String shippingAddress;

    private Long userId;
    private String username;
    private String email;
    private String phone;

    public static OrderResponse fromOrder(Order order) {
        OrderResponse response = new OrderResponse();

        response.setId(order.getId());
        response.setOrderNumber(order.getOrderNumber());
        response.setOrderDate(order.getOrderDate());
        response.setTotalPrice(order.getTotalPrice());
        response.setShippingAddress(order.getShippingAddress());

        if (order.getStatus() != null) {
            response.setStatus(order.getStatus().name());
        } else {
            response.setStatus("PENDING");
        }

        if (order.getUser() != null) {
            response.setUserId(order.getUser().getId());
            response.setUsername(order.getUser().getUsername());
            response.setEmail(order.getUser().getEmail());
            response.setPhone(order.getUser().getPhone());
        }

        return response;
    }
}