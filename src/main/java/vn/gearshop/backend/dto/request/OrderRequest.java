package vn.gearshop.backend.dto.request;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderRequest {
    private Long userId;
    private String shippingAddress; 
    private String voucherCode; // Thêm dòng này để hứng mã giảm giá
}