package org.example.domain.numbergenerator;

import lombok.AllArgsConstructor;
import org.example.domain.numbergenerator.Dto.FiveRandomNumbersDto;
import org.example.domain.numbergenerator.Dto.WinningNumbersDto;
import org.example.domain.numberreceiver.NumberReceiverFacade;

import java.time.LocalDateTime;

@AllArgsConstructor
public class NumberGeneratorFacade {

    private final NumberReceiverFacade numberReceiverFacade;
    private final RandomNumberGenerable numberGenerator;
    private final WinningNumbersRepository winningNumbersRepository;
    private final WinningsNumberValidator winningsNumberValidator;
    private final NumberGeneratorFacadeConfigurationProperties properties;

    public WinningNumbersDto generateWinningNumbers() {
        LocalDateTime nextDrawDate = numberReceiverFacade.retrieveNextDrawDate();
        FiveRandomNumbersDto winningNumbers = numberGenerator.generateFiveRandomNumbers(properties.count(), properties.lowerBand(), properties.upperBand());
        winningsNumberValidator.validate(winningNumbers.numbers());
        WinningNumbers save = winningNumbersRepository.save(WinningNumbers.builder()
                .drawDate(nextDrawDate)
                .winningNumbers(winningNumbers.numbers())
                .build());
        return WinningNumbersDto.builder()
                .drawDate(save.drawDate())
                .winningNumbers(save.winningNumbers())
                .build();
    }
    public WinningNumbersDto retrieveWinningNumbersByDrawDate(LocalDateTime date) {
        WinningNumbers winningNumbers = winningNumbersRepository.findNumbersByDrawDate(date)
                .orElseThrow(() -> new WinningNumbersNotFoundException("numbers not found"));
        return WinningNumbersDto.builder()
                .drawDate(date)
                .winningNumbers(winningNumbers.winningNumbers())
                .build();
    }

    public boolean areWinningNumbersGeneratedByDate() {
        LocalDateTime nextDrawDate = numberReceiverFacade.retrieveNextDrawDate();
        return winningNumbersRepository.existsByDrawDate(nextDrawDate);
    }

}
