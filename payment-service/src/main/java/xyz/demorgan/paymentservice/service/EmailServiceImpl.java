package xyz.demorgan.paymentservice.service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;
import xyz.demorgan.paymentservice.store.dto.PaymentEvent;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailServiceImpl implements EmailService {

    private final JavaMailSender javaMailSender;
    private final TemplateEngine templateEngine;

    @Value("${spring.mail.from:no-reply@example.com}")
    private String fromEmail;

    @Override
    @KafkaListener(topics = "receipt-topic", groupId = "receipt-group-id")
    public void sendEmail(PaymentEvent event, Acknowledgment acknowledgment) {
        log.info("Received payment event for order ID: {}, receipt ID: {}, email: {}, phone: {}, deliveryAddress: {}",
                event.getOrderId(), event.getReceiptId(), event.getEmail(), event.getPhone(), event.getDeliveryAddress());

        try {
            MimeMessage mimeMessage = javaMailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");

            Context context = new Context();
            context.setVariable("orderId", event.getOrderId());
            context.setVariable("receiptId", event.getReceiptId());
            context.setVariable("customerEmail", event.getEmail());
            if (!StringUtils.isBlank(event.getPhone()))
                context.setVariable("customerPhone", event.getPhone());
            context.setVariable("deliveryAddress", event.getDeliveryAddress());

            String htmlContent = templateEngine.process("mail-template", context);

            helper.setTo(event.getEmail());
            helper.setSubject("Ваш электронный чек для заказа №" + event.getOrderId());
            helper.setFrom(fromEmail);
            helper.setText(htmlContent, true);

            javaMailSender.send(mimeMessage);

            if (acknowledgment != null) {
                acknowledgment.acknowledge();
            }

            log.info("Email sent successfully to {} for order ID: {}", event.getEmail(), event.getOrderId());

        } catch (MessagingException e) {
            log.error("Failed to send email for order ID: {}. Error: {}", event.getOrderId(), e.getMessage(), e);
        } catch (Exception e) {
            log.error("An unexpected error occurred while sending email for order ID: {}. Error: {}", event.getOrderId(), e.getMessage(), e);
        }
    }
}