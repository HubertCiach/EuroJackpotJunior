package org.example.infrastructure.resultchecker.scheduler;

import lombok.AllArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.example.domain.numbergenerator.NumberGeneratorFacade;
import org.example.domain.resultchecker.Dto.PlayersDto;
import org.example.domain.resultchecker.ResultCheckerFacade;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Log4j2
@Component
@AllArgsConstructor
@ConditionalOnProperty(
        name = "scheduling.enabled",
        havingValue = "true",
        matchIfMissing = true
)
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

        PlayersDto playersDto = resultCheckerFacade.generateResults();
        log.info("Generated results: {}", playersDto);
        return playersDto;
    }
}
