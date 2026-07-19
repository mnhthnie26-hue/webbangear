package vn.gearshop.backend.dto.response;

import lombok.*;
import vn.gearshop.backend.entity.Role;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LoginResponse {
    private String token;
    private Long userId;
    private String username;
    private String email;
    private String phone;
    private Role role;
}
