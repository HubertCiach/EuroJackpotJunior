package org.example.domain.numbergenerator;

import org.example.domain.numberreceiver.NumberReceiverFacade;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

@Configuration
public class NumberGeneratorConfiguration {

    @Bean
    NumberGeneratorFacade numberGeneratorFacade(WinningNumbersRepository winningNumbersRepository, NumberReceiverFacade numberReceiverFacade, RandomNumberGenerable randomNumberGenerable) {
        WinningsNumberValidator winningsNumberValidator = new WinningsNumberValidator();
        return new NumberGeneratorFacade(numberReceiverFacade, randomNumberGenerable, winningNumbersRepository, winningsNumberValidator);
    }

}
