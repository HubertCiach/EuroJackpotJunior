package org.example.domain.numbergenerator;

import org.example.domain.numberreceiver.NumberReceiverFacade;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class NumberGeneratorConfiguration {

    @Bean
    NumberGeneratorFacade numberGeneratorFacade(WinningNumbersRepository winningNumbersRepository, NumberReceiverFacade numberReceiverFacade, RandomNumberGenerable randomNumberGenerable) {
        WinningsNumberValidator winningsNumberValidator = new WinningsNumberValidator();
        return new NumberGeneratorFacade(numberReceiverFacade, randomNumberGenerable, winningNumbersRepository, winningsNumberValidator);
    }

    NumberGeneratorFacade createForTest(NumberReceiverFacade numberReceiverFacade, RandomNumberGenerable randomNumberGenerator, WinningNumbersRepository winningNumbersRepository) {
        return numberGeneratorFacade(winningNumbersRepository, numberReceiverFacade, randomNumberGenerator);
    }
}
