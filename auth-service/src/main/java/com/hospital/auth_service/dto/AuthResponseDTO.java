package main.java.com.hospital.auth_service.dto;

import com.hospital.authservice.entity.User.Role;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AuthResponseDTO {
    private String token;
    private String email;
    private Role role;
    private long expiresIn;   // milliseconds
}