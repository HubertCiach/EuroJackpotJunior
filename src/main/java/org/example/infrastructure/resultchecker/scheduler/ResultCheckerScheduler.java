package org.example.infrastructure.resultchecker.scheduler;

import lombok.AllArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.example.domain.numbergenerator.NumberGeneratorFacade;
import org.example.domain.numberreceiver.DrawDateGenerator;
import org.example.domain.resultchecker.ResultCheckerFacade;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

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
    private final DrawDateGenerator drawDateGenerator;

    @Scheduled(cron = "${eurojackpot.number-checker.lotteryRunOccurrence}")
    public void generateWinners() {
        log.info("ResultCheckerScheduler started...");

        LocalDateTime drawDate = drawDateGenerator.getPreviousDrawDate();

        if (!numberGeneratorFacade.areWinningNumbersGeneratedByDate(drawDate)) {
            log.info("Winning numbers for {} are not generated yet. Skipping this run.", drawDate);
            return;
        }

        if (resultCheckerFacade.areResultsCompletedByDate(drawDate)) {
            log.info("Results for {} are already completed.", drawDate);
            return;
        }
        resultCheckerFacade.generateResults(drawDate);
    }
}
