package xyz.demorgan.productservice.service.importbd;

import lombok.Data;
import xyz.demorgan.productservice.store.entity.Product;

import java.util.List;

@Data
public class ImportResult {
    private int successCount;
    private int errorCount;
    private List<String> errors;
    private List<Product> processedProducts;

    public ImportResult(int successCount, int errorCount, List<String> errors, List<Product> processedProducts) {
        this.successCount = successCount;
        this.errorCount = errorCount;
        this.errors = errors;
        this.processedProducts = processedProducts;
    }

    public ImportResult(int successCount, int errorCount, List<String> errors) {
        this(successCount, errorCount, errors, null);
    }
}