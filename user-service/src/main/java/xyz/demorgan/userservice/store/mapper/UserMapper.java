package xyz.demorgan.userservice.store.mapper;

import org.mapstruct.*;
import xyz.demorgan.userservice.store.dto.UserCreateDTO;
import xyz.demorgan.userservice.store.dto.UserProfileDTO;
import xyz.demorgan.userservice.store.dto.UserToJWTDTO;
import xyz.demorgan.userservice.store.entity.Role;
import xyz.demorgan.userservice.store.entity.User;

import java.util.Set;
import java.util.stream.Collectors;

@Mapper(builder = @Builder(disableBuilder = false),
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        componentModel = MappingConstants.ComponentModel.SPRING)
public interface UserMapper {

    @Mapping(target = "passwordHash", source = "passwordHash")
    User toEntityFromCreateDTO(UserCreateDTO userCreateDTO);

    @Mapping(target = "userId", source = "id")
    @Mapping(target = "roleNames", source = "roles")
    UserProfileDTO toProfileDTO(User user);

    @Mapping(target = "userId", source = "id")
    @Mapping(target = "roleNames", source = "roles")
    UserToJWTDTO toJWTDTO(User user);

    default Set<String> mapRolesToRoleNames(Set<Role> roles) {
        if (roles == null) {
            return null;
        }
        return roles.stream()
                .map(Role::getName)
                .collect(Collectors.toSet());
    }

}