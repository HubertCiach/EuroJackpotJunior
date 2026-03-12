package org.example.domain.numbergenerator;

import org.example.domain.numberreceiver.NumberReceiverFacade;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class NumberGeneratorConfiguration {

    @Bean
    NumberGeneratorFacade numberGeneratorFacade(WinningNumbersRepository winningNumbersRepository, NumberReceiverFacade numberReceiverFacade, RandomNumberGenerable randomNumberGenerable, NumberGeneratorFacadeConfigurationProperties properties) {
        WinningsNumberValidator winningsNumberValidator = new WinningsNumberValidator();
        return new NumberGeneratorFacade(numberReceiverFacade, randomNumberGenerable, winningNumbersRepository, winningsNumberValidator, properties);
    }

    NumberGeneratorFacade createForTest(NumberReceiverFacade numberReceiverFacade, RandomNumberGenerable randomNumberGenerator, WinningNumbersRepository winningNumbersRepository) {
        NumberGeneratorFacadeConfigurationProperties properties = NumberGeneratorFacadeConfigurationProperties.builder()
                .upperBand(50)
                .lowerBand(1)
                .count(5)
                .build();
        return numberGeneratorFacade(winningNumbersRepository, numberReceiverFacade, randomNumberGenerator, properties);
    }
}
