
package org.example.domain.numbergenerator;

import org.example.domain.numbergenerator.dto.GeneratedNumbers;
import org.example.domain.numbergenerator.dto.WinningNumbersDto;
import org.example.domain.numberreceiver.NumberReceiverFacade;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NumberGeneratorFacadeTest {

    @Mock
    private WinningNumbersRepository winningNumbersRepository;

    @Mock
    private NumberReceiverFacade numberReceiverFacade;

    @Mock
    private RandomNumberGenerable numberGenerator;

    private NumberGeneratorFacade numberGeneratorFacade;

    private final LocalDateTime drawDate =
            LocalDateTime.of(2026, 1, 17, 12, 0);

    private final GeneratedNumbers validNumbers = GeneratedNumbers.builder()
            .mainNumbers(Set.of(1, 2, 3, 4, 5))
            .euroNumbers(Set.of(1, 2))
            .build();

    @BeforeEach
    void setUp() {
        numberGeneratorFacade = new NumberGeneratorFacade(
                numberReceiverFacade,
                numberGenerator,
                winningNumbersRepository,
                new WinningsNumberValidator()
        );
    }

    @Test
    void shouldGenerateAndSaveWinningNumbers() {
        // given
        when(numberReceiverFacade.retrieveNextDrawDate()).thenReturn(drawDate);
        when(numberGenerator.generate()).thenReturn(validNumbers);

        when(winningNumbersRepository.save(any(WinningNumbers.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // when
        WinningNumbersDto result = numberGeneratorFacade.generateWinningNumbers();

        // then
        assertThat(result.drawDate()).isEqualTo(drawDate);
        assertThat(result.mainNumbers()).isEqualTo(validNumbers.mainNumbers());
        assertThat(result.euroNumbers()).isEqualTo(validNumbers.euroNumbers());

        ArgumentCaptor<WinningNumbers> captor =
                ArgumentCaptor.forClass(WinningNumbers.class);

        verify(winningNumbersRepository).save(captor.capture());

        WinningNumbers savedNumbers = captor.getValue();

        assertThat(savedNumbers.drawDate()).isEqualTo(drawDate);
        assertThat(savedNumbers.mainNumbers()).isEqualTo(Set.of(1, 2, 3, 4, 5));
        assertThat(savedNumbers.euroNumbers()).isEqualTo(Set.of(1, 2));
    }

    @Test
    void shouldNotSaveNumbersWhenMainNumbersAreOutOfRange() {
        // given
        GeneratedNumbers invalidNumbers = GeneratedNumbers.builder()
                .mainNumbers(Set.of(1, 2, 3, 4, 60))
                .euroNumbers(Set.of(1, 2))
                .build();

        when(numberReceiverFacade.retrieveNextDrawDate()).thenReturn(drawDate);
        when(numberGenerator.generate()).thenReturn(invalidNumbers);

        // when / then
        assertThrows(
                IllegalStateException.class,
                () -> numberGeneratorFacade.generateWinningNumbers()
        );

        verify(winningNumbersRepository, never()).save(any());
    }

    @Test
    void shouldNotSaveNumbersWhenEuroNumbersAreOutOfRange() {
        // given
        GeneratedNumbers invalidNumbers = GeneratedNumbers.builder()
                .mainNumbers(Set.of(1, 2, 3, 4, 5))
                .euroNumbers(Set.of(1, 11))
                .build();

        when(numberReceiverFacade.retrieveNextDrawDate()).thenReturn(drawDate);
        when(numberGenerator.generate()).thenReturn(invalidNumbers);

        // when / then
        assertThrows(
                IllegalStateException.class,
                () -> numberGeneratorFacade.generateWinningNumbers()
        );

        verify(winningNumbersRepository, never()).save(any());
    }

    @Test
    void shouldThrowExceptionWhenMainNumbersCountIsInvalid() {
        // given
        GeneratedNumbers invalidNumbers = GeneratedNumbers.builder()
                .mainNumbers(Set.of(1, 2, 3, 4))
                .euroNumbers(Set.of(1, 2))
                .build();

        when(numberReceiverFacade.retrieveNextDrawDate()).thenReturn(drawDate);
        when(numberGenerator.generate()).thenReturn(invalidNumbers);

        // when / then
        assertThrows(
                IllegalStateException.class,
                () -> numberGeneratorFacade.generateWinningNumbers()
        );

        verify(winningNumbersRepository, never()).save(any());
    }

    @Test
    void shouldThrowExceptionWhenEuroNumbersCountIsInvalid() {
        // given
        GeneratedNumbers invalidNumbers = GeneratedNumbers.builder()
                .mainNumbers(Set.of(1, 2, 3, 4, 5))
                .euroNumbers(Set.of(1))
                .build();

        when(numberReceiverFacade.retrieveNextDrawDate()).thenReturn(drawDate);
        when(numberGenerator.generate()).thenReturn(invalidNumbers);

        // when / then
        assertThrows(
                IllegalStateException.class,
                () -> numberGeneratorFacade.generateWinningNumbers()
        );

        verify(winningNumbersRepository, never()).save(any());
    }

    @Test
    void shouldRetrieveWinningNumbersByGivenDrawDate() {
        // given
        WinningNumbers savedNumbers = WinningNumbers.builder()
                .id("test-id")
                .drawDate(drawDate)
                .mainNumbers(Set.of(1, 2, 3, 4, 5))
                .euroNumbers(Set.of(1, 2))
                .build();

        when(winningNumbersRepository.findNumbersByDrawDate(drawDate))
                .thenReturn(Optional.of(savedNumbers));

        // when
        WinningNumbersDto result =
                numberGeneratorFacade.retrieveWinningNumbersByDrawDate(drawDate);

        // then
        assertThat(result.drawDate()).isEqualTo(drawDate);
        assertThat(result.mainNumbers()).isEqualTo(savedNumbers.mainNumbers());
        assertThat(result.euroNumbers()).isEqualTo(savedNumbers.euroNumbers());

        verify(winningNumbersRepository).findNumbersByDrawDate(drawDate);
    }

    @Test
    void shouldThrowExceptionWhenWinningNumbersDoNotExistForGivenDate() {
        // given
        when(winningNumbersRepository.findNumbersByDrawDate(drawDate))
                .thenReturn(Optional.empty());

        // when / then
        assertThrows(
                WinningNumbersNotFoundException.class,
                () -> numberGeneratorFacade.retrieveWinningNumbersByDrawDate(drawDate)
        );

        verify(winningNumbersRepository).findNumbersByDrawDate(drawDate);
    }

    @Test
    void shouldReturnTrueWhenWinningNumbersExistForGivenDate() {
        // given
        when(winningNumbersRepository.existsByDrawDate(drawDate))
                .thenReturn(true);

        // when
        boolean result =
                numberGeneratorFacade.areWinningNumbersGeneratedByDate(drawDate);

        // then
        assertThat(result).isTrue();

        verify(winningNumbersRepository).existsByDrawDate(drawDate);
        verifyNoInteractions(numberReceiverFacade);
    }

    @Test
    void shouldReturnFalseWhenWinningNumbersDoNotExistForGivenDate() {
        // given
        when(winningNumbersRepository.existsByDrawDate(drawDate))
                .thenReturn(false);

        // when
        boolean result =
                numberGeneratorFacade.areWinningNumbersGeneratedByDate(drawDate);

        // then
        assertThat(result).isFalse();

        verify(winningNumbersRepository).existsByDrawDate(drawDate);
        verifyNoInteractions(numberReceiverFacade);
    }

    @Test
    void shouldReturnExistingWinningNumbersWithoutGeneratingNewOnes() {
        // given
        WinningNumbers existingNumbers = WinningNumbers.builder()
                .id("existing-id")
                .drawDate(drawDate)
                .mainNumbers(Set.of(1, 2, 3, 4, 5))
                .euroNumbers(Set.of(1, 2))
                .build();

        when(numberReceiverFacade.retrieveNextDrawDate()).thenReturn(drawDate);
        when(winningNumbersRepository.findNumbersByDrawDate(drawDate)).thenReturn(Optional.of(existingNumbers));

        // when
        WinningNumbersDto result = numberGeneratorFacade.generateWinningNumbers();

        // then
        assertThat(result.drawDate()).isEqualTo(drawDate);
        assertThat(result.mainNumbers()).isEqualTo(existingNumbers.mainNumbers());
        assertThat(result.euroNumbers()).isEqualTo(existingNumbers.euroNumbers());

        verify(numberGenerator, never()).generate();
        verify(winningNumbersRepository, never()).save(any());
    }

    @Test
    void shouldReturnExistingNumbersWhenAnotherProcessSavedThemFirst() {
        // given
        WinningNumbers existingNumbers = WinningNumbers.builder()
                .id("existing-id")
                .drawDate(drawDate)
                .mainNumbers(Set.of(1, 2, 3, 4, 5))
                .euroNumbers(Set.of(1, 2))
                .build();

        when(numberReceiverFacade.retrieveNextDrawDate())
                .thenReturn(drawDate);

        when(winningNumbersRepository.findNumbersByDrawDate(drawDate))
                .thenReturn(Optional.empty(), Optional.of(existingNumbers));

        when(numberGenerator.generate()).thenReturn(validNumbers);

        when(winningNumbersRepository.save(any(WinningNumbers.class)))
                .thenThrow(new org.springframework.dao.DuplicateKeyException(
                        "Duplicate draw date"
                ));

        // when
        WinningNumbersDto result =
                numberGeneratorFacade.generateWinningNumbers();

        // then
        assertThat(result.mainNumbers())
                .isEqualTo(existingNumbers.mainNumbers());

        assertThat(result.euroNumbers())
                .isEqualTo(existingNumbers.euroNumbers());

        verify(winningNumbersRepository, times(2))
                .findNumbersByDrawDate(drawDate);
    }
}
