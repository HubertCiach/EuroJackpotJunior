package org.example.domain.numbergenerator;

import org.example.domain.numberreceiver.NumberReceiverFacade;

public class NumberGeneratorConfiguration {

    NumberGeneratorFacade createForTest(NumberReceiverFacade numberReceiverFacade, RandomNumberGenerable randomNumberGenerator, WinningNumbersRepository winningNumbersRepository) {
        WinningsNumberValidator winningsNumberValidator = new WinningsNumberValidator();
        return new NumberGeneratorFacade(numberReceiverFacade, randomNumberGenerator, winningNumbersRepository, winningsNumberValidator);
    }
}
