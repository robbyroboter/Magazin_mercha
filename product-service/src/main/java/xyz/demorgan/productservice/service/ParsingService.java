package xyz.demorgan.productservice.service;

import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Service;
import xyz.demorgan.productservice.store.dto.ParsingDTO;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ParsingService {
    private final KafkaTemplate<String, Map<String, Object>> kafkaTemplate;

    private static final String PARSING_TOPIC = "parsing-topic";

    public ParsingDTO startParsing(ParsingDTO dto, Acknowledgment acknowledgment) {

        Map<String, Object> message = new HashMap<>();
        message.put("search", dto.getSearch());
        message.put("count", dto.getCount());
        message.put("clean", dto.getClean());
        message.put("warehouse", dto.getWarehouse());
        message.put("timestamp", System.currentTimeMillis());

        kafkaTemplate.send(PARSING_TOPIC, message);

        if (acknowledgment != null) {
            acknowledgment.acknowledge();
        }

        return dto;
    }
}