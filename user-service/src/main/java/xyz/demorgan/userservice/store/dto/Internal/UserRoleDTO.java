package xyz.demorgan.userservice.store.dto.Internal;

import lombok.*;

import java.util.Set;


@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserRoleDTO {
    private Integer userId;
    private Set<String> roleNames;

}