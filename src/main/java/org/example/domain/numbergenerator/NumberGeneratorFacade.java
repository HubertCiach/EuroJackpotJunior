package org.example.domain.numbergenerator;

import lombok.AllArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.example.domain.numbergenerator.dto.GeneratedNumbers;
import org.example.domain.numbergenerator.dto.WinningNumbersDto;
import org.example.domain.numberreceiver.NumberReceiverFacade;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.LocalDateTime;
@Log4j2
@AllArgsConstructor
public class NumberGeneratorFacade {

    private final NumberReceiverFacade numberReceiverFacade;
    private final RandomNumberGenerable numberGenerator;
    private final WinningNumbersRepository winningNumbersRepository;
    private final WinningsNumberValidator winningsNumberValidator;

    public WinningNumbersDto generateWinningNumbers() {

        LocalDateTime nextDrawDate = numberReceiverFacade.retrieveNextDrawDate();
        GeneratedNumbers generatedNumbers = numberGenerator.generate();
        winningsNumberValidator.validate(generatedNumbers);
        WinningNumbers save = winningNumbersRepository.save(WinningNumbers.builder()
                .drawDate(nextDrawDate)
                .mainNumbers(generatedNumbers.mainNumbers())
                .euroNumbers(generatedNumbers.euroNumbers())
                .build());
        return WinningNumbersDto.builder()
                .drawDate(save.drawDate())
                .mainNumbers(save.mainNumbers())
                .euroNumbers(save.euroNumbers())
                .build();
    }
    public WinningNumbersDto retrieveWinningNumbersByDrawDate(LocalDateTime date) {
        WinningNumbers winningNumbers = winningNumbersRepository.findNumbersByDrawDate(date)
                .orElseThrow(() -> new WinningNumbersNotFoundException("numbers not found"));
        return WinningNumbersDto.builder()
                .drawDate(date)
                .mainNumbers(winningNumbers.mainNumbers())
                .euroNumbers(winningNumbers.euroNumbers())
                .build();
    }

    public boolean areWinningNumbersGeneratedByDate(LocalDateTime drawDate) {
        return winningNumbersRepository.existsByDrawDate(drawDate);
    }

}
