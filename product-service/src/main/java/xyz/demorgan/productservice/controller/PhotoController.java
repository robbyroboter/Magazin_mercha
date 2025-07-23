package xyz.demorgan.productservice.controller;


import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import xyz.demorgan.productservice.service.PhotoStorageService;
import xyz.demorgan.productservice.service.ProductService;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/products/{productId}/photos")
@RequiredArgsConstructor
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
    public ResponseEntity<Void> deletePhoto(
            @PathVariable UUID productId,
            @RequestParam("url") String url
    ) {
        productService.removePhotoUrl(productId, url);
        return ResponseEntity.noContent().build();
    }
}
