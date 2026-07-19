package vn.gearshop.backend.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.gearshop.backend.dto.request.OrderRequest;
import vn.gearshop.backend.entity.*;
import vn.gearshop.backend.repository.*;
import vn.gearshop.backend.dto.response.OrderResponse;
import java.util.stream.Collectors;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class OrderService {

    @Autowired private OrderRepository orderRepository;
    @Autowired private OrderDetailRepository orderDetailRepository;
    @Autowired private CartRepository cartRepository;
    @Autowired private CartItemRepository cartItemRepository;
    @Autowired private UserRepository userRepository;
    @Autowired private VoucherRepository voucherRepository;
    @Autowired private ProductRepository productRepository; // Thêm kho Sản phẩm để trừ tồn kho

    public List<OrderResponse> getOrderResponsesByUserId(Long userId) {
    return orderRepository.findByUserIdOrderByOrderDateDesc(userId)
            .stream()
            .map(OrderResponse::fromOrder)
            .collect(Collectors.toList());
    }
    @Transactional
    public List<Order> getOrdersByUserId(Long userId) {
    return orderRepository.findByUserIdOrderByOrderDateDesc(userId);
    }
    public String placeOrder(OrderRequest request) {
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy User!"));
        Cart cart = cartRepository.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException("Giỏ hàng không tồn tại!"));

        if (cart.getCartItems() == null || cart.getCartItems().isEmpty()) {
            throw new RuntimeException("Giỏ hàng đang trống!");
        }

        // 1. TÍNH TỔNG TIỀN VÀ TRỪ TỒN KHO
        BigDecimal total = BigDecimal.ZERO;
        for (CartItem item : cart.getCartItems()) {
            Product product = item.getProduct();
            
            // Cú chót: Kiểm tra lại tồn kho trước khi trừ (phòng khi ai đó mua mất trong lúc khách đang lướt web)
            if (product.getStockQuantity() == null || product.getStockQuantity() < item.getQuantity()) {
                throw new RuntimeException("Sản phẩm " + product.getName() + " đã hết hàng hoặc không đủ số lượng!");
            }
            
            // Trừ số lượng trong kho
            product.setStockQuantity(product.getStockQuantity() - item.getQuantity());
            productRepository.save(product);

            // Cộng tiền
            BigDecimal itemTotal = product.getPrice().multiply(new BigDecimal(item.getQuantity()));
            total = total.add(itemTotal);
        }

        // 2. LOGIC VOUCHER: Kiểm tra điều kiện tối thiểu
        Voucher appliedVoucher = null;
        if (request.getVoucherCode() != null && !request.getVoucherCode().isBlank()) {
            appliedVoucher = voucherRepository.findByCode(request.getVoucherCode())
                    .orElseThrow(() -> new RuntimeException("Mã giảm giá không tồn tại!"));

            if (!appliedVoucher.isActive() || appliedVoucher.getExpirationDate().isBefore(LocalDateTime.now())) {
                throw new RuntimeException("Mã giảm giá đã hết hạn hoặc không hoạt động!");
            }

            // Kiểm tra Đơn hàng có đạt giá trị tối thiểu không
            if (appliedVoucher.getMinOrderValue() != null && total.compareTo(appliedVoucher.getMinOrderValue()) < 0) {
                throw new RuntimeException("Đơn hàng phải từ " + appliedVoucher.getMinOrderValue() + " VNĐ mới được áp dụng mã này!");
            }

            // Trừ tiền
            if (appliedVoucher.getDiscountType() == DiscountType.FIXED_AMOUNT) {
                total = total.subtract(appliedVoucher.getDiscountValue());
            } else if (appliedVoucher.getDiscountType() == DiscountType.PERCENTAGE) {
                BigDecimal discountAmount = total.multiply(appliedVoucher.getDiscountValue()).divide(new BigDecimal("100"));
                total = total.subtract(discountAmount);
            }

            if (total.compareTo(BigDecimal.ZERO) < 0) total = BigDecimal.ZERO;
        }

        // 3. LƯU HÓA ĐƠN
        Order order = new Order();
        order.setOrderNumber("ORD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        order.setOrderDate(LocalDateTime.now());
        order.setTotalPrice(total);
        order.setStatus(OrderStatus.PENDING); // Mặc định là Chờ xác nhận
        order.setShippingAddress(request.getShippingAddress());
        order.setUser(user);
        order.setVoucher(appliedVoucher);
        
        Order savedOrder = orderRepository.save(order);

        // LƯU CHI TIẾT HÓA ĐƠN VÀ DỌN GIỎ HÀNG
        for (CartItem cartItem : cart.getCartItems()) {
            OrderDetail orderDetail = new OrderDetail();
            orderDetail.setOrder(savedOrder);
            orderDetail.setProduct(cartItem.getProduct());
            orderDetail.setQuantity(cartItem.getQuantity());
            orderDetail.setUnitPrice(cartItem.getProduct().getPrice());
            orderDetailRepository.save(orderDetail);
        }
        cartItemRepository.deleteAll(cart.getCartItems());

        return "Chốt đơn thành công! Mã đơn: " + savedOrder.getOrderNumber() + ". Tổng thanh toán: " + total + " VNĐ.";
    }

    // ================= LÀM THÊM API CHO ĐỒ ÁN =================

    // Xem tất cả đơn hàng (Cho Admin)
 // Xem tất cả đơn hàng cho Admin - trả DTO gọn, không trả Entity để tránh JSON lặp
public List<OrderResponse> getAllOrders() {
    return orderRepository.findAll()
            .stream()
            .sorted((a, b) -> b.getOrderDate().compareTo(a.getOrderDate()))
            .map(OrderResponse::fromOrder)
            .collect(Collectors.toList());
}
    // Admin cập nhật trạng thái đơn
    @Transactional
    public Order updateOrderStatus(Long orderId, OrderStatus newStatus) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy đơn hàng!"));
        order.setStatus(newStatus);
        return orderRepository.save(order);
    }

    // Khách hàng hủy đơn (Chỉ được hủy khi đang PENDING)
    @Transactional
    public String cancelOrder(Long orderId, Long userId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy đơn hàng!"));

        if (order.getUser() == null || !order.getUser().getId().equals(userId)) {
            throw new RuntimeException("Bạn không có quyền hủy đơn hàng này!");
        }

        if (order.getStatus() != OrderStatus.PENDING) {
            throw new RuntimeException("Chỉ có thể hủy đơn hàng khi đang chờ xác nhận!");
        }

        order.setStatus(OrderStatus.CANCELLED);
        orderRepository.save(order);

        if (order.getOrderDetails() != null) {
            for (OrderDetail detail : order.getOrderDetails()) {
                Product product = detail.getProduct();

                if (product != null) {
                    Integer currentStock = product.getStockQuantity() == null ? 0 : product.getStockQuantity();
                    product.setStockQuantity(currentStock + detail.getQuantity());
                    productRepository.save(product);
                }
            }
        }

        return "Đã hủy đơn hàng thành công!";
    }

    // Admin xóa đơn hàng khỏi database
    @Transactional
    public void deleteOrder(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy đơn hàng!"));

        // Nếu đơn chưa bị hủy, trả lại tồn kho trước khi xóa để tránh lệch kho
        if (order.getStatus() != OrderStatus.CANCELLED && order.getOrderDetails() != null) {
            for (OrderDetail detail : order.getOrderDetails()) {
                Product product = detail.getProduct();

                if (product != null) {
                    Integer currentStock = product.getStockQuantity() == null ? 0 : product.getStockQuantity();
                    product.setStockQuantity(currentStock + detail.getQuantity());
                    productRepository.save(product);
                }
            }
        }

        orderDetailRepository.deleteAllByOrderId(orderId);
        orderRepository.delete(order);
    }

}
