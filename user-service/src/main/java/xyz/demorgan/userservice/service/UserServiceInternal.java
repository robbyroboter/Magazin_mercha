package xyz.demorgan.userservice.service;

import xyz.demorgan.userservice.store.dto.*;

public interface UserServiceInternal {

    UserToJWTDTO createUser(UserCreateDTO dto);
    UserToJWTDTO authenticateUser(UserAuthDTO dto);
}