package org.example;

import org.example.domain.numbergenerator.NumberGeneratorFacadeConfigurationProperties;
import org.example.infrastructure.numbergenerator.http.RandomNumberGeneratorRestTemplateConfigurationProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableConfigurationProperties({NumberGeneratorFacadeConfigurationProperties.class, RandomNumberGeneratorRestTemplateConfigurationProperties.class})
@EnableScheduling
public class EuroJackpotJuniorSpringBootApplication {

    public static void main(String[] args) {
        SpringApplication.run(EuroJackpotJuniorSpringBootApplication.class, args);
    }



}