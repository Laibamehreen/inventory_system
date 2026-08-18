package org.inventory.dto.response;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import org.inventory.entity.Role;

@Data
@Builder

public class AuthResponse {
private String token;
@Builder.Default()
private String tokenType="Bearer";
private Long id;
private String username;
private Role role;

}
