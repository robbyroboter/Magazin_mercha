package xyz.demorgan.apigateway.store.dto;

import lombok.*;

import java.util.Set;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
public class UserProfileDTO {
    private Integer userId;
    private String username;
    private String passwordHash;
    private Set<String> roleNames;
}
