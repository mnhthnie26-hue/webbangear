package vn.gearshop.backend.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserCreationRequest {
    
    @NotBlank(message = "Tên đăng nhập không được để trống!")
    private String username;

    @Size(min = 6, message = "Mật khẩu quá yếu, phải có ít nhất 6 ký tự!")
    private String password;

    @NotBlank(message = "Email không được để trống!")
    @Email(message = "Email không đúng định dạng (phải có @...)!")
    private String email;

    @Pattern(regexp = "^\\d{10}$", message = "Số điện thoại phải bao gồm đúng 10 chữ số!")
    private String phone;
}