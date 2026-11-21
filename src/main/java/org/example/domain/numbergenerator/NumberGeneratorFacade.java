package org.example.domain.numbergenerator;

import lombok.AllArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.example.domain.numbergenerator.dto.GeneratedNumbers;
import org.example.domain.numbergenerator.dto.WinningNumbersDto;
import org.example.domain.numberreceiver.NumberReceiverFacade;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Component;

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

        return winningNumbersRepository.findNumbersByDrawDate(nextDrawDate)
                .map(this::mapToDto)
                .orElseGet(() -> generateAndSaveWinningNumbers(nextDrawDate));
    }

    private WinningNumbersDto generateAndSaveWinningNumbers(
            LocalDateTime drawDate) {

        GeneratedNumbers generatedNumbers = numberGenerator.generate();

        winningsNumberValidator.validate(generatedNumbers);

        WinningNumbers winningNumbers = WinningNumbers.builder()
                .drawDate(drawDate)
                .mainNumbers(generatedNumbers.mainNumbers())
                .euroNumbers(generatedNumbers.euroNumbers())
                .build();

        try {
            WinningNumbers savedNumbers = winningNumbersRepository.save(winningNumbers);

            return mapToDto(savedNumbers);

        } catch (DuplicateKeyException exception) {
            log.info("Winning numbers for draw date {} already exist.", drawDate);

            return winningNumbersRepository.findNumbersByDrawDate(drawDate)
                    .map(this::mapToDto)
                    .orElseThrow(() -> exception);
        }
    }

    public WinningNumbersDto retrieveWinningNumbersByDrawDate(
            LocalDateTime date) {

        WinningNumbers winningNumbers = winningNumbersRepository.findNumbersByDrawDate(date)
                        .orElseThrow(() ->
                                new WinningNumbersNotFoundException("numbers not found"));
        return mapToDto(winningNumbers);
    }

    public boolean areWinningNumbersGeneratedByDate(LocalDateTime drawDate) {
        return winningNumbersRepository.existsByDrawDate(drawDate);
    }

    private WinningNumbersDto mapToDto(WinningNumbers winningNumbers) {
        return WinningNumbersDto.builder()
                .drawDate(winningNumbers.drawDate())
                .mainNumbers(winningNumbers.mainNumbers())
                .euroNumbers(winningNumbers.euroNumbers())
                .build();
    }
}
