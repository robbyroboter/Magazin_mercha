package xyz.demorgan.apigateway.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;
import xyz.demorgan.apigateway.store.dto.UserProfileDTO;
import xyz.demorgan.apigateway.store.dto.UserCreateDTO;
import xyz.demorgan.apigateway.store.dto.UserToJWTDTO;
import xyz.demorgan.apigateway.store.dto.UserAuthDTO;

@FeignClient(name = "user-service", path = "/users")
public interface UserClient {

    @PostMapping
    UserToJWTDTO createUser(@RequestBody UserCreateDTO dto);

    @PostMapping("/auth")
    UserToJWTDTO authenticateUser(@RequestBody UserAuthDTO dto);

    @GetMapping("/by-username/{username}")
    UserProfileDTO findByUsername(@PathVariable("username") String username);
}
