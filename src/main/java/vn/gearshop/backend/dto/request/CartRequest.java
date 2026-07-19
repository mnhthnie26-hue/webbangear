package vn.gearshop.backend.dto.request;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CartRequest {
    private Long userId;    // ID của người dùng (tạm thời gửi từ Postman)
    private Long productId; // ID của sản phẩm muốn mua
    private Integer quantity; // Số lượng muốn thêm
}