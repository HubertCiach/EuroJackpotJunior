package org.example.domain.numbergenerator;

import lombok.AllArgsConstructor;
import org.example.domain.numbergenerator.Dto.SixRandomNumbersDto;
import org.example.domain.numbergenerator.Dto.WinningNumbersDto;
import org.example.domain.numberreceiver.NumberReceiverFacade;

import java.time.LocalDateTime;
import java.util.Set;

@AllArgsConstructor
public class NumberGeneratorFacade {

    private final NumberReceiverFacade numberReceiverFacade;
    private final RandomNumberGenerable numberGenerator;
    private final WinningNumbersRepository winningNumbersRepository;
    private final WinningsNumberValidator winningsNumberValidator;
    private final NumberGeneratorFacadeConfigurationProperties properties;

    public WinningNumbersDto generateWinningNumbers() {
        LocalDateTime nextDrawDate = numberReceiverFacade.retrieveNextDrawDate();
        SixRandomNumbersDto winningNumbers = numberGenerator.generateSixRandomNumbers(properties.count(), properties.lowerBand(), properties.upperBand());
        winningsNumberValidator.validate(winningNumbers.numbers());
        winningNumbersRepository.save(WinningNumbers.builder()
                .drawDate(nextDrawDate)
                .winningNumbers(winningNumbers.numbers())
                .build());
        return WinningNumbersDto.builder()
                .drawDate(nextDrawDate)
                .winningNumbers(winningNumbers.numbers())
                .build();
    }
    public WinningNumbersDto retrieveWinningNumbersByDrawDate(LocalDateTime date) {
        WinningNumbers winningNumbers = winningNumbersRepository.findByDate(date)
                .orElseThrow(() -> new WinningNumbersNotFoundException("numbers not found"));
        return WinningNumbersDto.builder()
                .drawDate(date)
                .winningNumbers(winningNumbers.winningNumbers())
                .build();
    }

    public boolean areWinningNumbersGeneratedByDate() {
        LocalDateTime nextDrawDate = numberReceiverFacade.retrieveNextDrawDate();
        return winningNumbersRepository.existsByDate(nextDrawDate);
    }

}
