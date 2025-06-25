package xyz.demorgan.authservice.store.dto;

import lombok.*;

import java.util.Set;
import java.util.UUID;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
public class UserProfileDTO {
    private UUID userId;
    private String username;
    private String password;
    private Set<String> roleNames;
}
