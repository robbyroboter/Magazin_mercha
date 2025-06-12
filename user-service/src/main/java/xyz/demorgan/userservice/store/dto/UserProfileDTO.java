package xyz.demorgan.userservice.store.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserProfileDTO {
    private Integer id;
    private String username;
    private String name;
    private String email;
    private String phone;
    private String roleName;
}