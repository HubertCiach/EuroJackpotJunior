package org.example.infrastructure.resultchecker.scheduler;

import lombok.AllArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.example.domain.numbergenerator.NumberGeneratorFacade;
import org.example.domain.resultchecker.Dto.PlayersDto;
import org.example.domain.resultchecker.ResultCheckerFacade;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Log4j2
@Component
@AllArgsConstructor
public class ResultCheckerScheduler {

    private final ResultCheckerFacade resultCheckerFacade;
    private final NumberGeneratorFacade numberGeneratorFacade;

    @Scheduled(cron = "${eurojackpot.number-checker.lotteryRunOccurrence}")
    public PlayersDto generateWinners() {
        log.info("ResultCheckerScheduler started...");
        if (!numberGeneratorFacade.areWinningNumbersGeneratedByDate()) {
            log.info("Winnings numbers are not generetaed yet");
            throw new RuntimeException("Winnings numbers are not generated");
        }
        log.info("Winning numbers has been fetched");
        return resultCheckerFacade.generateResults();
    }
}
