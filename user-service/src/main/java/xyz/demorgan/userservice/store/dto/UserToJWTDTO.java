package xyz.demorgan.userservice.store.dto;

import lombok.*;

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