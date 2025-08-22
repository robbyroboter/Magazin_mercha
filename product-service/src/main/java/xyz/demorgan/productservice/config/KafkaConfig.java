package xyz.demorgan.productservice.config;

import lombok.Getter;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@Getter
public class KafkaConfig {
    public final static String PARSING_TOPIC = "parsing-topic";

    @Bean
    public NewTopic parsingTopic() {
        return new NewTopic(PARSING_TOPIC, 1, (short) 1);
    }
}
