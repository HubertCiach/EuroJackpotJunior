package org.example.domain.resultchecker;

import org.example.domain.numbergenerator.NumberGeneratorFacade;
import org.example.domain.numberreceiver.NumberReceiverFacade;

public class ResultCheckerConfiguration {

    ResultCheckerFacade createForTest(NumberGeneratorFacade numberGeneratorFacade, NumberReceiverFacade numberReceiverFacade, PlayerRepository playerRepository) {
        WinnerRetriever winnerRetriever = new WinnerRetriever();
        return new ResultCheckerFacade(numberGeneratorFacade, numberReceiverFacade, winnerRetriever, playerRepository);
    }

}
