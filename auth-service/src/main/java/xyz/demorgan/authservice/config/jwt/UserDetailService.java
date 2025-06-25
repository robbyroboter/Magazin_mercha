package xyz.demorgan.authservice.config.jwt;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import xyz.demorgan.authservice.client.UserClient;
import xyz.demorgan.authservice.store.dto.UserProfileDTO;


import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserDetailService implements UserDetailsService {

    private final UserClient userClient;

    @Override
    public UserDetails loadUserByUsername(String username) {
        UserProfileDTO dto = userClient.findByUsername(username);
        if (dto == null) {
            throw new UsernameNotFoundException("User not found: " + username);
        }
        return User.builder()
                .username(dto.getUsername())
                .password(dto.getPassword())
                .authorities(
                        dto.getRoleNames().stream()
                                .map(role -> new SimpleGrantedAuthority(role.toUpperCase()))
                                .collect(Collectors.toList())
                )
                .build();
    }
}