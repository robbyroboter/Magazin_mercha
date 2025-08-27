package xyz.demorgan.productservice.store.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProductImportMessageDto {
    private String importId;
    private String fileName;
    private String filePath;
    private String userId;
    private LocalDateTime createdAt;
}
