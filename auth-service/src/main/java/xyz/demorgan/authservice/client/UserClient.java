package xyz.demorgan.authservice.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import xyz.demorgan.authservice.store.dto.UserAuthDTO;
import xyz.demorgan.authservice.store.dto.UserCreateDTO;
import xyz.demorgan.authservice.store.dto.UserProfileDTO;
import xyz.demorgan.authservice.store.dto.UserToJWTDTO;

@FeignClient(name = "user-service", path = "/auth")
public interface UserClient {

    @PostMapping("register")
    UserToJWTDTO createUser(@RequestBody UserCreateDTO dto);

    @PostMapping("/login")
    UserToJWTDTO authenticateUser(@RequestBody UserAuthDTO dto);

    @GetMapping("/by-username/{username}")
    UserProfileDTO findByUsername(@PathVariable("username") String username);
}
