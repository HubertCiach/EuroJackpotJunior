package org.example.infrastructure.numbergenerator.scheduler;

import lombok.AllArgsConstructor;
import org.example.domain.numbergenerator.NumberGeneratorFacade;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(
        name = "scheduling.enabled",
        havingValue = "true",
        matchIfMissing = true
)
@AllArgsConstructor
public class WinningNumbersScheduler {

    private final NumberGeneratorFacade numberGeneratorFacade;

    @Scheduled(cron = "${eurojackpot.number-generator.lotteryRunOccurrence}")
    public void generateWinningsNumbers() {
        numberGeneratorFacade.generateWinningNumbers();
    }
}
