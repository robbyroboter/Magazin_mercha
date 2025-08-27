package xyz.demorgan.productservice.service.importbd;

import com.opencsv.CSVReader;
import com.opencsv.exceptions.CsvValidationException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import xyz.demorgan.productservice.store.entity.Product;
import xyz.demorgan.productservice.store.repo.ProductRepository;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class ProductImportProcessor {

    private final ProductRepository productRepository;

    public ImportResult processCsv(InputStream csvStream) throws IOException, CsvValidationException {
        List<Product> products = new ArrayList<>();
        List<String> errors = new ArrayList<>();

        try (CSVReader reader = new CSVReader(new InputStreamReader(csvStream))) {
            // Пропускаем заголовок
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

        // Сохраняем в базу
        saveProductsToDatabase(products);

        return new ImportResult(products.size(), errors.size(), errors, products);
    }

    private Product parseProductLine(String[] line, int lineNumber) throws Exception {
        if (line.length < 7) {
            throw new Exception("Недостаточно колонок в строке. Ожидается 7, получено: " + line.length);
        }

        Product product = new Product();

        // Обработка категории
        product.setCategory(line[0] != null ? line[0].trim() : "");

        // Обработка кода
        try {
            product.setCode(Long.parseLong(line[1].trim()));
        } catch (NumberFormatException e) {
            throw new Exception("Неверный формат кода: " + line[1]);
        }

        // Обработка названия
        product.setName(line[2] != null ? line[2].trim() : "");

        // Обработка цены
        try {
            product.setPrice(Double.parseDouble(line[3].trim()));
        } catch (NumberFormatException e) {
            throw new Exception("Неверный формат цены: " + line[3]);
        }

        // Обработка описания
        product.setDescription(line[4] != null ? line[4].trim() : "");

        // Обрабатываем фото
        List<String> photos = new ArrayList<>();
        if (line[5] != null && !line[5].trim().isEmpty()) photos.add(line[5].trim());
        if (line[6] != null && !line[6].trim().isEmpty()) photos.add(line[6].trim());
        product.setPhoto(photos);

        return product;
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