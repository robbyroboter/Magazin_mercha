package xyz.demorgan.productservice.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import xyz.demorgan.productservice.service.ProductImportService;

@RestController
@RequestMapping("/import")
@RequiredArgsConstructor
public class ImportController {

    private final ProductImportService productImportService;

    @PostMapping("/products")
    public ResponseEntity<String> importProducts(
            @RequestParam("file") MultipartFile file,
            @RequestHeader("X-User-Id") String userId) {
        try {
            String importId = productImportService.startImportProcess(file, userId);
            return ResponseEntity.ok("{\"importId\": \"" + importId + "\"}");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Ошибка импорта: " + e.getMessage());
        }
    }
}