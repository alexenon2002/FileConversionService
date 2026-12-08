package ru.shim.FileConversionService.inbox;

import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import ru.shim.FileConversionService.event.RequestConversionEvent;
import tools.jackson.databind.json.JsonMapper;


@Slf4j
@Component
public class InboxConsumer {

    private final InboxRepository inboxRepository;

    private final JsonMapper jsonMapper;

    public InboxConsumer(InboxRepository inboxRepository, JsonMapper jsonMapper) {
        this.inboxRepository = inboxRepository;
        this.jsonMapper = jsonMapper;
    }

    @KafkaListener(topics = "${app.kafka.topics.conversion-request}")
    @Transactional
    public void onMessage(RequestConversionEvent event) {
        if (event == null || event.eventId() == null) {
            log.warn("Пропуск сообщения без eventId ");
            return;
        }
        String payload = jsonMapper.writeValueAsString(event);
        int inserted = inboxRepository.insertIfAbsent(event.eventId(), payload);
        log.info(inserted == 1 ? "Сообщение inbox сохранено: eventId={}"
                : "Повторная доставка сообщения проигнорирована: eventId={}", event.eventId());
    }

}

