package xyz.demorgan.authservice.store.dto;

import lombok.*;

import java.util.List;
import java.util.UUID;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class TokenValidateResponseDTO {
    private boolean valid;
    private String username;
    private UUID userId;
    private List<String> roles;
    private Long expiresAt;
}