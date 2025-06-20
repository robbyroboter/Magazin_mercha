package xyz.demorgan.userservice.store.dto;

import lombok.*;

import java.util.Set;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserProfileDTO {
    private UUID userId;
    private String username;
    private String name;
    private String email;
    private String phone;
    private Set<String> roleNames;
}