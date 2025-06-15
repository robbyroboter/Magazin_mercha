package xyz.demorgan.apigateway.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import xyz.demorgan.apigateway.store.dto.UserProfileDTO;

@FeignClient(name = "user-service", path = "/users")
public interface UserClient {

    @PostMapping("/users/{username}")
    UserProfileDTO getByUsername(@PathVariable String username);
}
