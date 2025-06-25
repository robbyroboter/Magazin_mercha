package xyz.demorgan.userservice.store.dto;

import lombok.*;

import java.util.Set;
import java.util.UUID;


@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserToJWTDTO {
    private UUID userId;
    private String username;
    private Set<String> roleNames;
}