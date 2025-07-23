package xyz.demorgan.productservice.controller;


import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import xyz.demorgan.productservice.service.PhotoStorageService;
import xyz.demorgan.productservice.service.ProductService;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/products/{productId}/photos")
@RequiredArgsConstructor
@Slf4j
public class PhotoController {

    private final PhotoStorageService storageService;
    private final ProductService productService;

    @PostMapping
    public ResponseEntity<Map<String, String>> uploadPhoto(
            @PathVariable UUID productId,
            @RequestParam("file") MultipartFile file
    ) throws Exception {
        String url = storageService.uploadPhoto(file);
        productService.addPhotoUrl(productId, url);
        Map<String, String> response = new HashMap<>();
        response.put("url", url);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping
    public ResponseEntity<Map<String, Object>> deleteAllPhotos(@PathVariable UUID productId) {
        log.info("Starting deletion of all photos for product: {}", productId);
        
        try {
            List<String> photoUrls = productService.removeAllPhotos(productId);
            log.info("Removed {} photo URLs from product {}", photoUrls.size(), productId);
            
            int deletedCount = 0;
            int failedCount = 0;
            
            for (String photoUrl : photoUrls) {
                try {
                    storageService.deletePhoto(photoUrl);
                    deletedCount++;
                    log.debug("Successfully deleted photo from storage: {}", photoUrl);
                } catch (Exception e) {
                    failedCount++;
                    log.warn("Failed to delete photo from storage: {} - {}", photoUrl, e.getMessage());
                }
            }
            
            log.info("Photo deletion completed for product {}: {} deleted, {} failed", 
                    productId, deletedCount, failedCount);
            
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Photos deletion completed");
            response.put("totalPhotos", photoUrls.size());
            response.put("deletedFromStorage", deletedCount);
            response.put("failedToDeleteFromStorage", failedCount);
            response.put("removedFromProduct", photoUrls.size());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Failed to delete photos for product {}: {}", productId, e.getMessage(), e);
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "Failed to delete photos: " + e.getMessage());
            return ResponseEntity.internalServerError().body(errorResponse);
        }
    }
}
