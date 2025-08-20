package xyz.demorgan.productservice.config;

import lombok.Getter;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@Getter
public class KafkaConfig {
    public final static String RECEIPT_TOPIC = "receipt-topic";

    @Bean
    public NewTopic receiptTopic() {
        return new NewTopic(RECEIPT_TOPIC, 1, (short) 1);
    }
}
