package xyz.demorgan.productservice.service.importbd;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import xyz.demorgan.productservice.config.KafkaConfig;
import xyz.demorgan.productservice.service.FileStorageService;
import xyz.demorgan.productservice.store.dto.NotificationMessageDto;
import xyz.demorgan.productservice.store.dto.ProductImportMessageDto;

import java.io.InputStream;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductImportConsumer {

    private final FileStorageService fileStorageService;
    private final ProductImportProcessor importProcessor;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    @KafkaListener(topics = KafkaConfig.PRODUCT_IMPORT_TOPIC)
    public void consumeProductImport(ProductImportMessageDto message) {
        log.info("Начало обработки импорта: {}", message.getImportId());

        try {
            // 1. Загружаем файл из Minio
            InputStream fileStream = fileStorageService.getCsvFile(message.getFilePath());

            // 2. Обрабатываем CSV и сохраняем в БД
            ImportResult result = importProcessor.processCsv(fileStream);

            // 3. Отправляем уведомление об успехе
            String successMessage = String.format("Импорт завершен успешно. Обработано: %d продуктов, ошибок: %d",
                    result.getSuccessCount(), result.getErrorCount());

            sendNotification(message.getUserId(), successMessage, "PRODUCT_IMPORT_SUCCESS");

            log.info("Импорт {} завершен успешно. Обработано: {}, ошибок: {}",
                    message.getImportId(), result.getSuccessCount(), result.getErrorCount());

        } catch (Exception e) {
            log.error("Ошибка обработки импорта {}: {}", message.getImportId(), e.getMessage(), e);

            String errorMessage = String.format("Ошибка импорта: %s", e.getMessage());
            sendNotification(message.getUserId(), errorMessage, "PRODUCT_IMPORT_ERROR");
        }
    }

    private void sendNotification(String userId, String message, String type) {
        NotificationMessageDto notification = new NotificationMessageDto(
                userId,
                message,
                type,
                LocalDateTime.now()
        );
        kafkaTemplate.send("notification-topic", notification);
    }
}