package ru.shim.FileConversionService.inbox;

import org.springframework.beans.factory.annotation.Value;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import ru.shim.FileConversionService.event.RequestConversionEvent;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.core.JacksonException;


@Slf4j
@Component
public class InboxConsumer {

    private final InboxRepository inboxRepository;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;


    public InboxConsumer(InboxRepository inboxRepository,
                         KafkaTemplate<String, String> kafkaTemplate,
                         ObjectMapper objectMapper) {
        this.inboxRepository = inboxRepository;
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
    }

    @Value("${app.kafka.topics.to-convert-dlq}")
    private String dltTopic;

    @KafkaListener(topics = "${app.kafka.topics.to-convert}")
    @Transactional
    public void onMessage(String message) {
        RequestConversionEvent event;
        try {
            event = objectMapper.readValue(message, RequestConversionEvent.class);
        } catch (JacksonException e) {
            log.error("Битое сообщение ушло в DLT: {}", message, e);
            kafkaTemplate.send(dltTopic, message);
            return;
        }

        if (event == null || event.eventId() == null) {
            log.error("Сообщение без eventId ушло в DLT: {}", message);
            kafkaTemplate.send(dltTopic, message);
            return;
        }

        String payload = objectMapper.writeValueAsString(event);
        int inserted = inboxRepository.insertIfAbsent(event.eventId(), payload);
        log.info(inserted == 1 ? "Сообщение inbox сохранено: eventId={}"
                : "Повторная доставка сообщения проигнорирована: eventId={}", event.eventId());
    }


}

