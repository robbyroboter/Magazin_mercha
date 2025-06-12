package xyz.demorgan.userservice.store.mapper;

import org.mapstruct.*;
import xyz.demorgan.userservice.store.dto.Internal.*;
import xyz.demorgan.userservice.store.dto.UserProfileDTO;
import xyz.demorgan.userservice.store.entity.User;

@Mapper(builder = @Builder(disableBuilder = false),
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        componentModel = MappingConstants.ComponentModel.SPRING)
public interface UserMapper {

    @Mapping(target = "passwordHash", source = "passwordHash")
    @Mapping(source = "roleId", target = "role.id")
    User toEntityFromCreateDTO(UserCreateDTO userCreateDTO);

    @Mapping(target = "passwordHash", source = "passwordHash")
    User toEntityFromLoginDTO(UserAuthDTO userAuthDTO);

    @Mapping(source = "role.name", target = "roleName")
    UserProfileDTO toProfileDTO(User user);

//    Тоже пока вопрос как это будет работать, мб тупо валидацию сделать
    @Mapping(source = "id", target = "userId")
    @Mapping(source = "role.id", target = "roleId")
    @Mapping(source = "role.name", target = "roleName")
    UserRoleDTO toRoleDTO(User user);


}