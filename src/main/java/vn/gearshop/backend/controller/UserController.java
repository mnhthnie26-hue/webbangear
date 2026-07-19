package vn.gearshop.backend.controller;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;
import vn.gearshop.backend.dto.request.LoginRequest;
import vn.gearshop.backend.dto.request.UserCreationRequest;
import vn.gearshop.backend.dto.response.LoginResponse;
import vn.gearshop.backend.dto.response.UserResponse;
import vn.gearshop.backend.entity.Role;
import vn.gearshop.backend.entity.User;
import vn.gearshop.backend.repository.UserRepository;
import vn.gearshop.backend.service.UserService;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "*")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private UserRepository userRepository;

    @PersistenceContext
    private EntityManager entityManager;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @PostMapping("/register")
    public UserResponse register(@Valid @RequestBody UserCreationRequest request) {
        return userService.register(request);
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        return userService.login(request);
    }

    @PostMapping("/forgot-password")
    public String forgotPassword(@RequestBody Map<String, Object> request) {
        Object identifierObj = request.get("usernameOrEmail");
        Object newPasswordObj = request.get("newPassword");

        if (identifierObj == null || identifierObj.toString().trim().isEmpty()) {
            throw new RuntimeException("Vui lòng nhập username hoặc email");
        }

        if (newPasswordObj == null || newPasswordObj.toString().trim().isEmpty()) {
            throw new RuntimeException("Vui lòng nhập mật khẩu mới");
        }

        String identifier = identifierObj.toString().trim();
        String newPassword = newPasswordObj.toString().trim();

        if (newPassword.length() < 6) {
            throw new RuntimeException("Mật khẩu mới phải có ít nhất 6 ký tự");
        }

        User user = userRepository.findByUsername(identifier)
                .orElseGet(() -> userRepository.findByEmail(identifier)
                        .orElseThrow(() -> new RuntimeException("Không tìm thấy tài khoản")));

        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);

        return "Đổi mật khẩu thành công";
    }

    @GetMapping
    public List<Map<String, Object>> getAllUsers() {
        return userRepository.findAll()
                .stream()
                .map(this::toUserMap)
                .toList();
    }

    @PutMapping("/{id}/lock")
    public Map<String, Object> lockUser(@PathVariable Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy tài khoản"));

        user.setActive(false);
        User saved = userRepository.save(user);

        return toUserMap(saved);
    }

    @PutMapping("/{id}/unlock")
    public Map<String, Object> unlockUser(@PathVariable Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy tài khoản"));

        user.setActive(true);
        User saved = userRepository.save(user);

        return toUserMap(saved);
    }

    @PutMapping("/{id}/role")
    public Map<String, Object> updateRole(
            @PathVariable Long id,
            @RequestBody Map<String, Object> request
    ) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy tài khoản"));

        Object roleObj = request.get("role");

        if (roleObj == null || roleObj.toString().isBlank()) {
            throw new RuntimeException("Thiếu vai trò");
        }

        String roleText = roleObj.toString().toUpperCase();

        user.setRole(Role.valueOf(roleText));

        User saved = userRepository.save(user);

        return toUserMap(saved);
    }

    @PutMapping("/{id}/password")
    public Map<String, Object> changePassword(
            @PathVariable Long id,
            @RequestBody Map<String, Object> request
    ) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy tài khoản"));

        Object passwordObj = request.get("password");

        if (passwordObj == null || passwordObj.toString().isBlank()) {
            throw new RuntimeException("Mật khẩu không được để trống");
        }

        String newPassword = passwordObj.toString();

        if (newPassword.length() < 6) {
            throw new RuntimeException("Mật khẩu mới phải có ít nhất 6 ký tự");
        }

        user.setPassword(passwordEncoder.encode(newPassword));

        User saved = userRepository.save(user);

        return toUserMap(saved);
    }

    @DeleteMapping("/{id}")
    @Transactional
    public String deleteUser(@PathVariable Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy tài khoản"));

        if (user.getRole() != null && user.getRole().toString().equalsIgnoreCase("ADMIN")) {
            long adminCount = userRepository.findAll()
                    .stream()
                    .filter(u -> u.getRole() != null && u.getRole().toString().equalsIgnoreCase("ADMIN"))
                    .count();

            if (adminCount <= 1) {
                throw new RuntimeException("Không thể xóa admin cuối cùng");
            }
        }

        entityManager.createNativeQuery("""
                DELETE FROM order_details
                WHERE order_id IN (
                    SELECT id FROM orders WHERE user_id = :userId
                )
                """)
                .setParameter("userId", id)
                .executeUpdate();

        entityManager.createNativeQuery("""
                DELETE FROM orders
                WHERE user_id = :userId
                """)
                .setParameter("userId", id)
                .executeUpdate();

        entityManager.createNativeQuery("""
                DELETE FROM cart_items
                WHERE cart_id IN (
                    SELECT id FROM carts WHERE user_id = :userId
                )
                """)
                .setParameter("userId", id)
                .executeUpdate();

        entityManager.createNativeQuery("""
                DELETE FROM carts
                WHERE user_id = :userId
                """)
                .setParameter("userId", id)
                .executeUpdate();

        entityManager.createNativeQuery("""
                DELETE FROM reviews
                WHERE user_id = :userId
                """)
                .setParameter("userId", id)
                .executeUpdate();

        entityManager.createNativeQuery("""
                DELETE FROM users
                WHERE id = :userId
                """)
                .setParameter("userId", id)
                .executeUpdate();

        entityManager.flush();
        entityManager.clear();

        return "Đã xóa tài khoản khỏi database";
    }

    private Map<String, Object> toUserMap(User user) {
        Map<String, Object> map = new HashMap<>();

        map.put("id", user.getId());
        map.put("username", user.getUsername());
        map.put("email", user.getEmail());
        map.put("phone", user.getPhone());
        map.put("role", user.getRole() == null ? "USER" : user.getRole().toString());
        map.put("active", user.isActive());
        map.put("dateOfBirth", user.getDateOfBirth());

        return map;
    }
}
