package xyz.demorgan.userservice.store.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.CreationTimestamp;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Instant;
import java.util.Objects;

@Entity
@Table(name = "user")
@Getter
@Setter(AccessLevel.PRIVATE)
@ToString(exclude = {"passwordHash", "email", "phone"})
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Builder(toBuilder = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class User {

    @Id
    @Setter(AccessLevel.NONE)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Integer id;

    @NotBlank
    @Size(min = 3, max = 50)
    @Column(nullable = false, unique = true)
    String username;

    @NotBlank
    @Getter(AccessLevel.NONE)
    @Setter(AccessLevel.NONE)
    @Column(name = "pass_hash", nullable = false)
    @JsonIgnore
    String passwordHash;

    @NotBlank
    @Size(max = 100)
    String name;

    @NotBlank
    @Email
    @Column(unique = true)
    String email;

    @Size(max = 18)
    String phone;

    @Setter(AccessLevel.NONE)
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    Instant createdAt;

    @NotNull
    @ManyToOne
    @JoinColumn(name = "role_id")
    Role role;

    // Обновление пароля
    public void updatePassword(String passwordHash) {
    // тут должна быть проверка шифрования хеша
        if (passwordHash == null) {
            throw new IllegalArgumentException("Невалидный хеш");
        }
        this.passwordHash = passwordHash;
    }

    // Маскировка хеша в логах
    public String getPasswordHash() {
        return "******";
    }

    // Метод для отправки хеша в сервис аутентификации, нужно будет добавить проверку, но пока без нее
    public String getPasswordHashUnmasked() {
        return this.passwordHash;
    }
}