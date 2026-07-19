package vn.gearshop.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import vn.gearshop.backend.entity.Cart;
import java.util.Optional;

@Repository
public interface CartRepository extends JpaRepository<Cart, Long> {
    // Hàm tùy chỉnh: Tìm giỏ hàng dựa vào ID của người dùng
    Optional<Cart> findByUserId(Long userId);
}