package xyz.demorgan.userservice.service.Impl;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;
import xyz.demorgan.userservice.service.ResetPass;
import xyz.demorgan.userservice.store.dto.*;
import xyz.demorgan.userservice.store.entity.*;
import xyz.demorgan.userservice.store.mapper.UserMapper;
import xyz.demorgan.userservice.store.repo.*;

import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class ResetPassImpl implements ResetPass {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    private final JavaMailSender javaMailSender;
    private final TemplateEngine templateEngine;

    @Value("${spring.mail.from:no-reply@example.com}")
    private String fromEmail;

    @Transactional
    public UserToJWTDTO updatePassword(UUID userId) {
        User user = getUserById(userId);
        String pass = generateRandomPassword();

        User updatedUser = user.toBuilder()
                .password(passwordEncoder.encode(pass))
                .build();

        updatedUser = userRepository.save(updatedUser);
        sendPasswordResetEmail(user.getEmail(), pass);

        return userMapper.toJWTDTO(updatedUser);
    }

    private String generateRandomPassword() {
        String characters = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789!@#$%^&*";
        StringBuilder password = new StringBuilder();
        Random random = new Random();

        for (int i = 0; i < 12; i++) {
            password.append(characters.charAt(random.nextInt(characters.length())));
        }

        return password.toString();
    }

    private void sendPasswordResetEmail(String email, String newPassword) {
        try {
            MimeMessage mimeMessage = javaMailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");

            Context context = new Context();
            context.setVariable("newPassword", newPassword);
            context.setVariable("email", email);

            String htmlContent = templateEngine.process("password-reset-template", context);

            helper.setTo(email);
            helper.setSubject("Восстановление пароля");
            helper.setFrom(fromEmail);
            helper.setText(htmlContent, true);

            javaMailSender.send(mimeMessage);

            log.info("Электронное письмо для сброса пароля отправленное на: {}", email);

        } catch (MessagingException e) {
            log.error("Не удалось отправить электронное письмо для сброса пароля на: {}. Ошибка: {}", email, e.getMessage(), e);
            throw new RuntimeException("Не удалось отправить электронное письмо для сброса пароля", e);
        }
    }

    private User getUserById(UUID id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Пользователь не найден"));
    }

}
