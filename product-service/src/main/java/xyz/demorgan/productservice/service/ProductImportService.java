package xyz.demorgan.productservice.service;

import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import xyz.demorgan.productservice.config.KafkaConfig;
import xyz.demorgan.productservice.store.dto.ProductImportMessageDto;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProductImportService {

    private final FileStorageService fileStorageService;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    public String startImportProcess(MultipartFile file, String userId) throws Exception {
        String importId = UUID.randomUUID().toString();

        String filePath = fileStorageService.uploadCsvFile(file, importId);

        ProductImportMessageDto message = new ProductImportMessageDto(
                importId,
                file.getOriginalFilename(),
                filePath,
                userId,
                LocalDateTime.now()
        );

        kafkaTemplate.send(KafkaConfig.PRODUCT_IMPORT_TOPIC, importId, message);
        return importId;
    }
}
