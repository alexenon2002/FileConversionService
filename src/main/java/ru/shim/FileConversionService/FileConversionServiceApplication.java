package ru.shim.FileConversionService;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.scheduling.annotation.EnableScheduling;
import ru.shim.FileConversionService.kafka.KafkaTopicsProperties;

@SpringBootApplication
@EnableScheduling
@EnableConfigurationProperties(KafkaTopicsProperties.class)
public class FileConversionServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(FileConversionServiceApplication.class, args);
    }

}
