package org.example;

import org.example.domain.numbergenerator.NumberGeneratorFacadeConfigurationProperties;
import org.example.infrastructure.numbergenerator.http.RandomNumberGeneratorRestTemplateConfigurationProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties({NumberGeneratorFacadeConfigurationProperties.class, RandomNumberGeneratorRestTemplateConfigurationProperties.class})
public class EuroJackpotJuniorSpringBootApplication {

    public static void main(String[] args) {
        SpringApplication.run(EuroJackpotJuniorSpringBootApplication.class, args);
    }



}