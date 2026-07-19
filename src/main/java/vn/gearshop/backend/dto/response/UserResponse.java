package vn.gearshop.backend.dto.response;

import lombok.*;
import vn.gearshop.backend.entity.Role;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserResponse {
    private Long id;
    private String username;
    private String email;
    private String phone;
    private Role role;
}
