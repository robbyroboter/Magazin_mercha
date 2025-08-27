package xyz.demorgan.productservice.store.dto;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@Data
@AllArgsConstructor
@NoArgsConstructor
public class NotificationMessageDto {
    private String userId;
    private String message;
    private String type;
    private LocalDateTime timestamp;
}
