package org.example.domain.resultchecker;

import org.example.domain.numbergenerator.NumberGeneratorFacade;
import org.example.domain.numberreceiver.NumberReceiverFacade;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

@Configuration
public class ResultCheckerConfiguration {

    @Bean
    ResultCheckerFacade resultCheckerFacade(NumberGeneratorFacade numberGeneratorFacade, NumberReceiverFacade numberReceiverFacade, PlayerRepository playerRepository, DrawProcessingRepository drawProcessingRepository, Clock clock) {
        WinnerRetriever winnerRetriever = new WinnerRetriever();
        return new ResultCheckerFacade(numberGeneratorFacade, numberReceiverFacade, winnerRetriever, playerRepository, drawProcessingRepository, clock);
    }

}
