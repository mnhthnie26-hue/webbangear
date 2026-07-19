package vn.gearshop.backend.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import vn.gearshop.backend.dto.request.LoginRequest;
import vn.gearshop.backend.dto.request.UserCreationRequest;
import vn.gearshop.backend.dto.response.LoginResponse;
import vn.gearshop.backend.dto.response.UserResponse;
import vn.gearshop.backend.entity.Role;
import vn.gearshop.backend.entity.User;
import vn.gearshop.backend.repository.UserRepository;
import vn.gearshop.backend.utils.JwtUtils;
import vn.gearshop.backend.dto.request.UserProfileUpdateRequest;
import java.util.List;
@Service
public class UserService {

    @Autowired private UserRepository userRepository;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private JwtUtils jwtUtils;

    public UserResponse register(UserCreationRequest request) {
        userRepository.findByUsername(request.getUsername()).ifPresent(u -> {
            throw new RuntimeException("Tên đăng nhập đã tồn tại!");
        });

        String hashedPassword = passwordEncoder.encode(request.getPassword());

        User user = User.builder()
                .username(request.getUsername())
                .password(hashedPassword)
                .email(request.getEmail())
                .phone(request.getPhone())
                .role(Role.USER)
                .active(true)
                .build();

        User savedUser = userRepository.save(user);

        return UserResponse.builder()
                .id(savedUser.getId())
                .username(savedUser.getUsername())
                .email(savedUser.getEmail())
                .phone(savedUser.getPhone())
                .role(savedUser.getRole())
                .build();
    }

    public LoginResponse login(LoginRequest request) {
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new RuntimeException("Tài khoản không tồn tại!"));

        if (!user.isActive()) {
            throw new RuntimeException("Tài khoản đã bị khóa!");
        }

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new RuntimeException("Sai mật khẩu!");
        }

        return LoginResponse.builder()
                .token(jwtUtils.generateToken(user.getUsername()))
                .userId(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .phone(user.getPhone())
                .role(user.getRole())
                .build();
    }

    public User lockUser(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy user!"));
        user.setActive(false);
        return userRepository.save(user);
    }

    public User unlockUser(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy user!"));
        user.setActive(true);
        return userRepository.save(user);
    }
    public User getUserById(Long id) {
    return userRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Không tìm thấy người dùng!"));
    }

    public User updateProfile(Long id, UserProfileUpdateRequest request) {
        User user = getUserById(id);

        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());
        user.setDateOfBirth(request.getDateOfBirth());

        return userRepository.save(user);
    }
    public java.util.List<User> getAllUsers() {
        return userRepository.findAll();
    }
}
