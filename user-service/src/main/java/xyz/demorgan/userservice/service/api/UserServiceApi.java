package xyz.demorgan.userservice.service.api;

import xyz.demorgan.userservice.store.entity.User;

public interface UserServiceApi {

    User getUserById(Integer userId);
    User getUserByUsername(String username);

}