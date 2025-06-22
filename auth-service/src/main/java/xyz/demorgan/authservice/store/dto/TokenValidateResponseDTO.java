package xyz.demorgan.authservice.store.dto;

import lombok.*;

import java.util.List;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class TokenValidateResponseDTO {
    private boolean valid;
    private String username;
    private Integer userId;
    private List<String> roles;
    private Long expiresAt;
}