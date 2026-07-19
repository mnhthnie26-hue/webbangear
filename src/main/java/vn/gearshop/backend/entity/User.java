package vn.gearshop.backend.entity;
import java.time.LocalDate;
import jakarta.persistence.*;
import lombok.*;
import java.util.List;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User extends BaseEntity {

    @Column(nullable = false, unique = true, length = 50)
    private String username;

    @Column(nullable = false)
    private String password; // Nhớ mã hóa Bcrypt trước khi lưu nhé

    @Column(nullable = false, unique = true, length = 100)
    private String email;

    @Column(length = 15)
    private String phone;

    @Builder.Default
    @Column(nullable = false)
    private boolean active = true;
    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role = Role.USER;
    @Column(name = "date_of_birth")
    private LocalDate dateOfBirth;
    // 1 User có 1 Giỏ hàng
    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Cart cart;

    // 1 User có thể có nhiều Đơn hàng
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Order> orders;
        public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}