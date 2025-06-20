package xyz.demorgan.authservice.store.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Set;


@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserToJWTDTO {
    private Integer userId;
    private String username;
    private Set<String> roleNames;
}
