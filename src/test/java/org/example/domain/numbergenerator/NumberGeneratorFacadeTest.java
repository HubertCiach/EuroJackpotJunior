package org.example.domain.numbergenerator;

import org.example.domain.numbergenerator.dto.GeneratedNumbers;
import org.example.domain.numbergenerator.dto.WinningNumbersDto;
import org.example.domain.numberreceiver.NumberReceiverFacade;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class NumberGeneratorFacadeTest {

    private final WinningNumbersRepository winningNumbersRepository = new WinningNumbersRepositoryForTest();
    NumberReceiverFacade numberReceiverFacade = mock(NumberReceiverFacade.class);

    @Test
    public void it_should_return_set_of_required_size() {
//        given
        RandomNumberGenerable numberGenerator = new NumberGeneratorTestImpl();
        when(numberReceiverFacade.retrieveNextDrawDate()).thenReturn(LocalDateTime.now());
        NumberGeneratorFacade numberGeneratorFacade = new NumberGeneratorConfiguration().createForTest(numberReceiverFacade, numberGenerator, winningNumbersRepository);
//        when
        WinningNumbersDto winningNumbers = numberGeneratorFacade.generateWinningNumbers();
//        then
        assertThat(winningNumbers.mainNumbers().size()).isEqualTo(5);
        assertThat(winningNumbers.euroNumbers().size()).isEqualTo(2);
    }

    @Test
    public void it_should_return_set_of_required_size_within_required_range() {
//        given
        RandomNumberGenerable numberGenerator = new NumberGeneratorTestImpl();
        when(numberReceiverFacade.retrieveNextDrawDate()).thenReturn(LocalDateTime.now());
        NumberGeneratorFacade numberGeneratorFacade = new NumberGeneratorConfiguration().createForTest(numberReceiverFacade, numberGenerator, winningNumbersRepository);
//        when
        WinningNumbersDto winningNumbers = numberGeneratorFacade.generateWinningNumbers();
        Set<Integer> mainNumbers = winningNumbers.mainNumbers().stream().filter(num -> num >= 1 && num <= 50).collect(Collectors.toSet());
        Set<Integer> euroNumbers = winningNumbers.euroNumbers().stream().filter(num -> num >= 1 && num <= 10).collect(Collectors.toSet());
//        then
        assertThat(winningNumbers.mainNumbers().size()).isEqualTo(5);
        assertThat(mainNumbers.size()).isEqualTo(5);
        assertThat(winningNumbers.euroNumbers().size()).isEqualTo(2);
        assertThat(euroNumbers.size()).isEqualTo(2);
    }

    @Test
    public void it_should_throw_an_exception_when_main_number_not_in_range() {
//        given
        GeneratedNumbers numbersOutOfRange = GeneratedNumbers.builder()
                .mainNumbers(Set.of(1, 2, 3, 4, 60))
                .euroNumbers(Set.of(1, 2))
                .build();
        RandomNumberGenerable numberGenerator = new NumberGeneratorTestImpl(numbersOutOfRange);
        when(numberReceiverFacade.retrieveNextDrawDate()).thenReturn(LocalDateTime.now());
        NumberGeneratorFacade numberGeneratorFacade = new NumberGeneratorConfiguration().createForTest(numberReceiverFacade, numberGenerator, winningNumbersRepository);
//        when
//        then
        assertThrows(IllegalStateException.class, numberGeneratorFacade::generateWinningNumbers, "Number out of range!");
    }

    @Test
    public void it_should_throw_an_exception_when_euro_number_not_in_range() {
//        given
        GeneratedNumbers numbersOutOfRange = GeneratedNumbers.builder()
                .mainNumbers(Set.of(1, 2, 3, 4, 5))
                .euroNumbers(Set.of(1, 11))
                .build();
        RandomNumberGenerable numberGenerator = new NumberGeneratorTestImpl(numbersOutOfRange);
        when(numberReceiverFacade.retrieveNextDrawDate()).thenReturn(LocalDateTime.now());
        NumberGeneratorFacade numberGeneratorFacade = new NumberGeneratorConfiguration().createForTest(numberReceiverFacade, numberGenerator, winningNumbersRepository);
//        when
//        then
        assertThrows(IllegalStateException.class, numberGeneratorFacade::generateWinningNumbers, "Number out of range!");
    }

    @Test
    public void it_should_return_collection_of_unique_values() {
//        given
        RandomNumberGenerable numberGenerator = new NumberGeneratorTestImpl();
        when(numberReceiverFacade.retrieveNextDrawDate()).thenReturn(LocalDateTime.now());
        NumberGeneratorFacade numberGeneratorFacade = new NumberGeneratorConfiguration().createForTest(numberReceiverFacade, numberGenerator, winningNumbersRepository);
//        when
        WinningNumbersDto winningNumbersDto = numberGeneratorFacade.generateWinningNumbers();
//        then
        int mainNumbersSize = new HashSet<>(winningNumbersDto.mainNumbers()).size();
        assertThat(mainNumbersSize).isEqualTo(5);
        int euroNumbersSize = new HashSet<>(winningNumbersDto.euroNumbers()).size();
        assertThat(euroNumbersSize).isEqualTo(2);
    }

    @Test
    public void it_should_return_winning_numbers_by_given_date() {
//        given
        LocalDateTime nextDrawDate = LocalDateTime.of(2026, 1, 17, 12, 0, 0);
        Set<Integer> randomWinningMainNumbers = Set.of(1, 2, 3, 4, 5);
        Set<Integer> randomWinningEuroNumbers = Set.of(1, 2);
        String id = "SecretId";
        WinningNumbers winningNumbers = WinningNumbers.builder()
                .drawDate(nextDrawDate)
                .id(id)
                .mainNumbers(randomWinningMainNumbers)
                .euroNumbers(randomWinningEuroNumbers)
                .build();
        winningNumbersRepository.save(winningNumbers);
        when(numberReceiverFacade.retrieveNextDrawDate()).thenReturn(nextDrawDate);
        RandomNumberGenerable numberGenerator = new NumberGeneratorTestImpl();
        NumberGeneratorFacade numberGeneratorFacade = new NumberGeneratorConfiguration().createForTest(numberReceiverFacade, numberGenerator, winningNumbersRepository);
//        when
        WinningNumbersDto winningNumbersDto = numberGeneratorFacade.retrieveWinningNumbersByDrawDate(nextDrawDate);
//        then
        WinningNumbersDto expectedWinningNumbers = WinningNumbersDto.builder()
                .mainNumbers(randomWinningMainNumbers)
                .euroNumbers(randomWinningEuroNumbers)
                .drawDate(nextDrawDate)
                .build();
        assertThat(expectedWinningNumbers).isEqualTo(winningNumbersDto);
    }

    @Test
    public void it_should_throw_an_exception_when_fail_to_retrieve_numbers_by_given_date() {
//        given
        LocalDateTime nextDrawDate = LocalDateTime.of(2026, 1, 17, 12, 0, 0);
        RandomNumberGenerable numberGenerator = new NumberGeneratorTestImpl();
        when(numberReceiverFacade.retrieveNextDrawDate()).thenReturn(LocalDateTime.now());
        NumberGeneratorFacade numberGeneratorFacade = new NumberGeneratorConfiguration().createForTest(numberReceiverFacade, numberGenerator, winningNumbersRepository);
//        when
//        then
        assertThrows(WinningNumbersNotFoundException.class, () -> numberGeneratorFacade.retrieveWinningNumbersByDrawDate(nextDrawDate), "numbers not found");
    }

    @Test
    public void it_should_return_true_if_numbers_are_generated_by_given_date() {
//        given
        LocalDateTime nextDrawDate = LocalDateTime.of(2026, 1, 17, 12, 0, 0);
        Set<Integer> randomWinningMainNumbers = Set.of(1, 2, 3, 4, 5);
        Set<Integer> randomWinningEuroNumbers = Set.of(1, 2);
        String id = "SecretId";
        WinningNumbers winningNumbers = WinningNumbers.builder()
                .drawDate(nextDrawDate)
                .id(id)
                .mainNumbers(randomWinningMainNumbers)
                .euroNumbers(randomWinningEuroNumbers)
                .build();
        winningNumbersRepository.save(winningNumbers);
        RandomNumberGenerable numberGenerator = new NumberGeneratorTestImpl();
        when(numberReceiverFacade.retrieveNextDrawDate()).thenReturn(nextDrawDate);
        NumberGeneratorFacade numberGeneratorFacade = new NumberGeneratorConfiguration().createForTest(numberReceiverFacade, numberGenerator, winningNumbersRepository);
//        when
        boolean areWinningNumbersGeneratedByDate = numberGeneratorFacade.areWinningNumbersGeneratedByDate();
//        then
        assertTrue(areWinningNumbersGeneratedByDate);
    }
}