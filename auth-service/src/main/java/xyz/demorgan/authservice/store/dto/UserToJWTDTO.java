package xyz.demorgan.authservice.store.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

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
