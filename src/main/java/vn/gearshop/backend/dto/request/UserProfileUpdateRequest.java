package vn.gearshop.backend.dto.request;

import lombok.Data;

import java.time.LocalDate;

@Data
public class UserProfileUpdateRequest {
    private String email;
    private String phone;
    private LocalDate dateOfBirth;
}