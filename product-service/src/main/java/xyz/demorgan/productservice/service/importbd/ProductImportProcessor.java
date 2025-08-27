package xyz.demorgan.productservice.service.importbd;

import com.opencsv.CSVReader;
import com.opencsv.exceptions.CsvValidationException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import xyz.demorgan.productservice.store.entity.Product;
import xyz.demorgan.productservice.store.repo.ProductRepository;
import xyz.demorgan.productservice.service.PhotoStorageService;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class ProductImportProcessor {

    private final ProductRepository productRepository;
    private final PhotoStorageService photoStorageService;

    public ImportResult processCsv(InputStream csvStream) throws IOException, CsvValidationException {
        List<Product> products = new ArrayList<>();
        List<String> errors = new ArrayList<>();

        try (CSVReader reader = new CSVReader(new InputStreamReader(csvStream))) {
            reader.readNext();

            String[] line;
            int lineNumber = 1;

            while ((line = reader.readNext()) != null) {
                lineNumber++;
                try {
                    Product product = parseProductLine(line, lineNumber);
                    products.add(product);
                } catch (Exception e) {
                    errors.add("Строка " + lineNumber + ": " + e.getMessage());
                    log.warn("Ошибка парсинга строки {}: {}", lineNumber, e.getMessage());
                }
            }
        }

        saveProductsToDatabase(products);

        return new ImportResult(products.size(), errors.size(), errors, products);
    }

    private Product parseProductLine(String[] line, int lineNumber) throws Exception {
        if (line.length < 7) {
            throw new Exception("Недостаточно колонок в строке. Ожидается 7, получено: " + line.length);
        }

        Product product = new Product();

        product.setCategory(line[0] != null ? line[0].trim() : "");

        try {
            product.setCode(Long.parseLong(line[1].trim()));
        } catch (NumberFormatException e) {
            throw new Exception("Неверный формат кода: " + line[1]);
        }

        product.setName(line[2] != null ? line[2].trim() : "");

        try {
            product.setPrice(Double.parseDouble(line[3].trim()));
        } catch (NumberFormatException e) {
            throw new Exception("Неверный формат цены: " + line[3]);
        }

        product.setDescription(line[4] != null ? line[4].trim() : "");

        List<String> minioPhotoUrls = new ArrayList<>();

        for (int i = 5; i < line.length; i++) {
            String photoUrl = line[i] != null ? line[i].trim() : "";
            if (!photoUrl.isEmpty()) {
                try {
                    String minioUrl = downloadAndUploadToMinio(photoUrl);
                    minioPhotoUrls.add(minioUrl);
                    log.info("Успешно загружено фото {} в Minio для строки {}", photoUrl, lineNumber);
                } catch (Exception e) {
                    log.warn("Не удалось загрузить фото {} для строки {}: {}", photoUrl, lineNumber, e.getMessage());
                }
            }
        }

        product.setPhoto(minioPhotoUrls);

        return product;
    }

    private String downloadAndUploadToMinio(String imageUrl) throws Exception {
        String tempFileName = "temp_" + System.currentTimeMillis() + ".jpg";

        try (InputStream imageStream = new URL(imageUrl).openStream()) {
            return photoStorageService.uploadFromStream(imageStream, tempFileName, "image/jpeg");
        }
    }

    private void saveProductsToDatabase(List<Product> products) {
        if (!products.isEmpty()) {
            try {
                productRepository.saveAll(products);
                log.info("Успешно сохранено {} продуктов в базу данных", products.size());
            } catch (Exception e) {
                log.error("Ошибка сохранения продуктов в базу: {}", e.getMessage(), e);
                throw new RuntimeException("Ошибка сохранения в базу данных: " + e.getMessage(), e);
            }
        }
    }
}