package org.example.infrastructure.numbergenerator.scheduler;

import lombok.AllArgsConstructor;
import org.example.domain.numbergenerator.NumberGeneratorFacade;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@AllArgsConstructor
public class WinningNumbersScheduler {

    private final NumberGeneratorFacade numberGeneratorFacade;

    @Scheduled(cron = "${eurojackpot.number-generator.lotteryRunOccurrence}")
    public void generateWinningsNumbers() {
        numberGeneratorFacade.generateWinningNumbers();
    }
}
