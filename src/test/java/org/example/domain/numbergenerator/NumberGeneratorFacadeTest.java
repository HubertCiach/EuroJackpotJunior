package org.example.domain.numbergenerator;

import org.example.domain.numbergenerator.Dto.WinningNumbersDto;
import org.example.domain.numberreceiver.NumberReceiverConfiguration;
import org.example.domain.numberreceiver.NumberReceiverFacade;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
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
        RandomNumberGenerable numberGenerator = new NumberGenerator();
        when(numberReceiverFacade.retrieveNextDrawDate()).thenReturn(LocalDateTime.now());
        NumberGeneratorFacade numberGeneratorFacade = new NumberGeneratorConfiguration().createForTest(numberReceiverFacade, numberGenerator, winningNumbersRepository);
//        when
        WinningNumbersDto winningNumbers = numberGeneratorFacade.generateWinningNumbers();
//        then
        assertThat(winningNumbers.winningNumbers().size()).isEqualTo(5);
    }

    @Test
    public void it_should_return_set_of_required_size_within_required_range() {
//        given
        RandomNumberGenerable numberGenerator = new NumberGenerator();
        when(numberReceiverFacade.retrieveNextDrawDate()).thenReturn(LocalDateTime.now());
        NumberGeneratorFacade numberGeneratorFacade = new NumberGeneratorConfiguration().createForTest(numberReceiverFacade, numberGenerator, winningNumbersRepository);
//        when
        WinningNumbersDto winningNumbers = numberGeneratorFacade.generateWinningNumbers();
        Set<Integer> numbers = winningNumbers.winningNumbers().stream().filter(num -> num >= 1 && num <= 50).collect(Collectors.toSet());
//        then
        assertThat(winningNumbers.winningNumbers().size()).isEqualTo(5);
        assertThat(numbers.size()).isEqualTo(5);
    }

    @Test
    public void it_should_throw_an_exception_when_number_not_in_range() {
//        given
        Set<Integer> numbersOutOfRange = Set.of(1, 2, 3, 4, 60);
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
        RandomNumberGenerable numberGenerator = new NumberGenerator();
        when(numberReceiverFacade.retrieveNextDrawDate()).thenReturn(LocalDateTime.now());
        NumberGeneratorFacade numberGeneratorFacade = new NumberGeneratorConfiguration().createForTest(numberReceiverFacade, numberGenerator, winningNumbersRepository);
//        when
        WinningNumbersDto winningNumbersDto = numberGeneratorFacade.generateWinningNumbers();
//        then
        int size = winningNumbersDto.winningNumbers().stream().collect(Collectors.toSet()).size();
        assertThat(size).isEqualTo(5);
    }

    @Test
    public void it_should_return_winning_numbers_by_given_date() {
//        given
        LocalDateTime nextDrawDate = LocalDateTime.of(2026, 1, 17, 12, 0, 0);
        Set<Integer> randomWinningNumbers = Set.of(1, 2, 3, 4, 5);
        String id = "SecretId";
        WinningNumbers winningNumbers = WinningNumbers.builder()
                .drawDate(nextDrawDate)
                .id(id)
                .winningNumbers(randomWinningNumbers)
                .build();
        winningNumbersRepository.save(winningNumbers);
        when(numberReceiverFacade.retrieveNextDrawDate()).thenReturn(nextDrawDate);
        RandomNumberGenerable numberGenerator = new NumberGeneratorTestImpl();
        NumberGeneratorFacade numberGeneratorFacade = new NumberGeneratorConfiguration().createForTest(numberReceiverFacade, numberGenerator, winningNumbersRepository);
//        when
        WinningNumbersDto winningNumbersDto = numberGeneratorFacade.retrieveWinningNumbersByDrawDate(nextDrawDate);
//        then
        WinningNumbersDto expectedWinningNumbers = WinningNumbersDto.builder()
                .winningNumbers(randomWinningNumbers)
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
        Set<Integer> randomWinningNumbers = Set.of(1, 2, 3, 4, 5);
        String id = "SecretId";
        WinningNumbers winningNumbers = WinningNumbers.builder()
                .drawDate(nextDrawDate)
                .id(id)
                .winningNumbers(randomWinningNumbers)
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