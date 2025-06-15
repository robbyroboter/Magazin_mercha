package xyz.demorgan.userservice.store.dto;

import lombok.*;

import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserProfileDTO {
    private Integer userId;
    private String username;
    private String name;
    private String email;
    private String phone;
    private Set<String> roleNames;
}