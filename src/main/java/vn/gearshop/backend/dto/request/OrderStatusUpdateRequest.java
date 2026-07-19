package vn.gearshop.backend.dto.request;

import lombok.*;
import vn.gearshop.backend.entity.OrderStatus;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderStatusUpdateRequest {
    private OrderStatus status;
}
