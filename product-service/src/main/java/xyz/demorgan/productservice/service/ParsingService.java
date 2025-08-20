package xyz.demorgan.productservice.service;

import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Service;
import xyz.demorgan.productservice.store.dto.ParsingDTO;

@Service
@RequiredArgsConstructor
public class ParsingService {
    private final KafkaTemplate<String, ParsingDTO> kafkaTemplate;

    private static final String PARSING_TOPIC = "parsing-topic";

    public ParsingDTO startParsing(ParsingDTO dto, Acknowledgment acknowledgment) {

        kafkaTemplate.send(PARSING_TOPIC, dto);

        if (acknowledgment != null) {
            acknowledgment.acknowledge();
        }

        return dto;
    }
}
