package xyz.demorgan.apigateway.jwt;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import xyz.demorgan.apigateway.client.UserClient;
import xyz.demorgan.apigateway.store.dto.UserProfileDTO;

import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserDetailService implements UserDetailsService {

    private final UserClient userClient;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        UserProfileDTO dto = userClient.getByUsername(username);
        if (dto == null) {
            throw new UsernameNotFoundException("User not found: " + username);
        }

        return new User(
                dto.getUsername(),
                dto.getPassword(),
                dto.getRoleNames()
                        .stream()
                        .map(role -> "ROLE_" + role.toUpperCase())
                        .map(org.springframework.security.core.authority.SimpleGrantedAuthority::new)
                        .collect(Collectors.toList())
        );
    }
}
