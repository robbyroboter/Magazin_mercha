package xyz.demorgan.productservice.config;

import lombok.Getter;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@Getter
public class KafkaConfig {
    public final static String PARSING_TOPIC = "parsing-topic";
    public final static String PRODUCT_IMPORT_TOPIC = "product-import-topic";

    @Bean
    public NewTopic parsingTopic() {
        return new NewTopic(PARSING_TOPIC, 1, (short) 1);
    }

    @Bean
    public NewTopic productImportTopic() {
        return new NewTopic(PRODUCT_IMPORT_TOPIC, 1, (short) 1);
    }
}
