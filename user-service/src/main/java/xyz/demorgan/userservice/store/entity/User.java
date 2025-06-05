package xyz.demorgan.userservice.store.entity;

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
    String passwordHash;

    @Size(max = 100)
    String name;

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
    @Setter(AccessLevel.NONE)
    @ManyToOne
    @JoinColumn(name = "role_id")
    Role role;

    // Для проверки хеша
    // Должен приходить хеш или пароль?
    public boolean verifyPasswordHash(String inputPasswordHash, PasswordEncoder encoder) {
        return encoder.matches(inputPasswordHash + "dummy", this.passwordHash + "dummy");
    }

    // Обновление пароля
    protected void updatePassword(String newHash) {
        this.passwordHash = Objects.requireNonNull(newHash);
    }

}