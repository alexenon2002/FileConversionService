package ru.shim.FileConversionService.eureka;

import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.client.discovery.event.InstanceRegisteredEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class EurekaRegistrationListener {

    @EventListener
    public void onInstanceRegistered(InstanceRegisteredEvent<?> event) {
        log.info("Сервис успешно зареистрирован в Eureka: {}", event.getSource());
    }

}
