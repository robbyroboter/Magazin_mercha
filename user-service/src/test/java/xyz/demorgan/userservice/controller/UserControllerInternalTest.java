package xyz.demorgan.userservice.controller;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import xyz.demorgan.userservice.store.entity.Role;
import xyz.demorgan.userservice.store.entity.User;
import xyz.demorgan.userservice.store.repo.UserRepository;
import xyz.demorgan.userservice.store.repo.RoleRepository;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class UserControllerInternalTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;
    @Autowired
    private RoleRepository roleRepository;

    @BeforeEach
    public void setup() {
        userRepository.deleteAll();
    }

    @Test
    public void createUser() throws Exception {
        String userDto =
            """
            {
                "username": "testuser",
                "password": "Test1234!",
                "email": "test@example.com",
                "roleNames": ["ROLE_ADMIN"]
            }
            """;

        MvcResult result = mockMvc.perform(post("/users")
                        .content(userDto)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.userId").isNotEmpty())
                .andExpect(jsonPath("$.username").value("testuser"))
                .andExpect(jsonPath("$.roleNames[0]").value("ROLE_ADMIN"))
                .andReturn();

        String response = result.getResponse().getContentAsString();
        String userIdStr = JsonPath.parse(response).read("$.userId", String.class);
        UUID userId = UUID.fromString(userIdStr);

        User user = userRepository.findById(userId).orElseThrow();
    }

    @Test
    public void authenticateUser() throws Exception {
        Role userRole = roleRepository.findByName("ROLE_ADMIN")
                .orElseThrow(() -> new IllegalStateException("Role ROLE_USER not found in database"));

        User user = User.builder()
                .username("authuser")
                .password(new BCryptPasswordEncoder().encode("Test1234!"))
                .email("auth@example.com")
                .roles(new HashSet<>(Set.of(userRole)))
                .build();

        userRepository.save(user);

        String authDto =
        """
        {
            "username": "authuser",
            "password": "Test1234!"
        }
        """;

        mockMvc.perform(post("/users/auth")
                        .content(authDto)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId").isNotEmpty())
                .andExpect(jsonPath("$.username").value("authuser"))
                .andExpect(jsonPath("$.roleNames[0]").value("ROLE_ADMIN"));
    }
}