
package org.example.domain.resultchecker;

import org.example.domain.AdjustableClock;
import org.example.domain.numbergenerator.NumberGeneratorFacade;
import org.example.domain.numbergenerator.dto.WinningNumbersDto;
import org.example.domain.numberreceiver.NumberReceiverFacade;
import org.example.domain.numberreceiver.dto.TicketDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ResultCheckerFacadeTest {

    private static final LocalDateTime DRAW_DATE =
            LocalDateTime.of(2026, 1, 17, 12, 0);

    @Mock
    private NumberGeneratorFacade numberGeneratorFacade;

    @Mock
    private NumberReceiverFacade numberReceiverFacade;

    @Mock
    private PlayerRepository playerRepository;

    @Mock
    private DrawProcessingRepository drawProcessingRepository;

    private ResultCheckerFacade resultCheckerFacade;

    private AdjustableClock clock;



    @BeforeEach
    void setUp() {
        clock = AdjustableClock.ofLocalDateAndLocalTime(
                DRAW_DATE.toLocalDate(),
                DRAW_DATE.toLocalTime(),
                ZoneId.of("Europe/Warsaw")
        );
        resultCheckerFacade = new ResultCheckerFacade(
                numberGeneratorFacade,
                numberReceiverFacade,
                new WinnerRetriever(),
                playerRepository,
                drawProcessingRepository,
                clock
        );
    }

    @Test
    void shouldGenerateAndSaveResultsForAllTickets() {
        givenWinningNumbers();
        givenTickets();

        when(drawProcessingRepository.findById(DRAW_DATE))
                .thenReturn(Optional.empty());

        resultCheckerFacade.generateResults(DRAW_DATE);

        ArgumentCaptor<Iterable<LotteryResult>> resultsCaptor =
                ArgumentCaptor.forClass(Iterable.class);

        verify(playerRepository).saveAll(resultsCaptor.capture());

        List<LotteryResult> results = toList(resultsCaptor.getValue());

        assertThat(results).hasSize(2);

        LotteryResult first = results.get(0);
        assertThat(first.hash()).isEqualTo("first");
        assertThat(first.drawDate()).isEqualTo(DRAW_DATE);
        assertThat(first.mainHits())
                .containsExactlyInAnyOrder(1, 2, 3, 4, 5);
        assertThat(first.euroHits())
                .containsExactlyInAnyOrder(1, 2);
        assertThat(first.winningCombination())
                .isEqualTo(WinningCombination.FIVE_PLUS_TWO);

        LotteryResult second = results.get(1);
        assertThat(second.hash()).isEqualTo("second");
        assertThat(second.mainHits())
                .containsExactlyInAnyOrder(1, 2);
        assertThat(second.euroHits()).isEmpty();
        assertThat(second.winningCombination())
                .isEqualTo(WinningCombination.TWO_PLUS_ZERO);

        verify(numberGeneratorFacade)
                .retrieveWinningNumbersByDrawDate(DRAW_DATE);
        verify(numberReceiverFacade)
                .retrieveAllTicketsByDrawDate(DRAW_DATE);

        ArgumentCaptor<DrawProcessing> processingCaptor =
                ArgumentCaptor.forClass(DrawProcessing.class);

        verify(drawProcessingRepository, times(2))
                .save(processingCaptor.capture());

        DrawProcessing finalProcessing =
                processingCaptor.getAllValues().get(1);

        assertThat(finalProcessing.getStatus())
                .isEqualTo(DrawProcessingStatus.COMPLETED);
        assertThat(finalProcessing.getStartedAt()).isNotNull();
        assertThat(finalProcessing.getCompletedAt()).isNotNull();
        assertThat(finalProcessing.getErrorMessage()).isNull();
    }

    @Test
    void shouldNotProcessDrawAgainWhenAlreadyCompleted() {
        DrawProcessing completed = DrawProcessing.builder()
                .drawDate(DRAW_DATE)
                .status(DrawProcessingStatus.COMPLETED)
                .build();

        when(drawProcessingRepository.findById(DRAW_DATE))
                .thenReturn(Optional.of(completed));

        resultCheckerFacade.generateResults(DRAW_DATE);

        verify(drawProcessingRepository).findById(DRAW_DATE);
        verifyNoMoreInteractions(drawProcessingRepository);

        verifyNoInteractions(
                numberGeneratorFacade,
                numberReceiverFacade,
                playerRepository
        );
    }

    @Test
    void shouldResetProcessingStatusAndRethrowWhenGenerationFails() {
        when(drawProcessingRepository.findById(DRAW_DATE))
                .thenReturn(Optional.empty());

        when(numberGeneratorFacade.retrieveWinningNumbersByDrawDate(DRAW_DATE))
                .thenThrow(new IllegalStateException("Winning numbers unavailable"));

        assertThatThrownBy(
                () -> resultCheckerFacade.generateResults(DRAW_DATE)
        )
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Winning numbers unavailable");

        ArgumentCaptor<DrawProcessing> processingCaptor =
                ArgumentCaptor.forClass(DrawProcessing.class);

        verify(drawProcessingRepository, times(2))
                .save(processingCaptor.capture());

        DrawProcessing finalProcessing =
                processingCaptor.getAllValues().get(1);

        assertThat(finalProcessing.getStatus())
                .isEqualTo(DrawProcessingStatus.PENDING);
        assertThat(finalProcessing.getErrorMessage())
                .isEqualTo("Winning numbers unavailable");
        assertThat(finalProcessing.getCompletedAt()).isNull();

        verify(numberGeneratorFacade)
                .retrieveWinningNumbersByDrawDate(DRAW_DATE);
        verifyNoInteractions(numberReceiverFacade, playerRepository);
    }

    @Test
    void shouldResetProcessingStatusWhenSavingResultsFails() {
        givenWinningNumbers();
        givenTickets();

        when(drawProcessingRepository.findById(DRAW_DATE))
                .thenReturn(Optional.empty());

        when(playerRepository.saveAll(any(Iterable.class)))
                .thenThrow(new IllegalStateException("Database unavailable"));

        assertThatThrownBy(
                () -> resultCheckerFacade.generateResults(DRAW_DATE)
        )
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Database unavailable");

        ArgumentCaptor<DrawProcessing> processingCaptor =
                ArgumentCaptor.forClass(DrawProcessing.class);

        verify(drawProcessingRepository, times(2))
                .save(processingCaptor.capture());

        DrawProcessing finalProcessing =
                processingCaptor.getAllValues().get(1);

        assertThat(finalProcessing.getStatus())
                .isEqualTo(DrawProcessingStatus.PENDING);
        assertThat(finalProcessing.getErrorMessage())
                .isEqualTo("Database unavailable");
        assertThat(finalProcessing.getCompletedAt()).isNull();
    }

    @Test
    void shouldReturnResultWhenTicketExists() {
        LotteryResult lotteryResult = LotteryResult.builder()
                .hash("hash")
                .drawDate(DRAW_DATE)
                .mainHits(Set.of(1, 2, 3))
                .euroHits(Set.of(1))
                .winningCombination(WinningCombination.THREE_PLUS_ONE)
                .build();

        when(playerRepository.findById("hash"))
                .thenReturn(Optional.of(lotteryResult));

        var result = resultCheckerFacade.findByTicketId("hash");

        assertThat(result.hash()).isEqualTo("hash");
        assertThat(result.drawDate()).isEqualTo(DRAW_DATE);
        assertThat(result.mainHits()).containsExactlyInAnyOrder(1, 2, 3);
        assertThat(result.euroHits()).containsExactly(1);
        assertThat(result.winningCombination())
                .isEqualTo(WinningCombination.THREE_PLUS_ONE);
    }

    @Test
    void shouldThrowExceptionWhenTicketResultDoesNotExist() {
        when(playerRepository.findById("missing"))
                .thenReturn(Optional.empty());

        assertThatThrownBy(
                () -> resultCheckerFacade.findByTicketId("missing")
        )
                .isInstanceOf(PlayerResultNotFoundException.class)
                .hasMessage("Not found for id: missing");
    }

    @Test
    void shouldCheckWhetherResultsExistForDrawDate() {
        when(playerRepository.existsByDrawDate(DRAW_DATE))
                .thenReturn(true);

        assertThat(resultCheckerFacade.areResultsGeneratedByDate(DRAW_DATE))
                .isTrue();

        verify(playerRepository).existsByDrawDate(DRAW_DATE);
    }

    @Test
    void shouldReportResultsAsCompletedOnlyWhenProcessingIsCompleted() {
        when(drawProcessingRepository.findById(DRAW_DATE))
                .thenReturn(Optional.of(DrawProcessing.builder()
                        .drawDate(DRAW_DATE)
                        .status(DrawProcessingStatus.COMPLETED)
                        .build()));

        assertThat(resultCheckerFacade.areResultsCompletedByDate(DRAW_DATE))
                .isTrue();

        when(drawProcessingRepository.findById(DRAW_DATE))
                .thenReturn(Optional.of(DrawProcessing.builder()
                        .drawDate(DRAW_DATE)
                        .status(DrawProcessingStatus.PROCESSING)
                        .build()));

        assertThat(resultCheckerFacade.areResultsCompletedByDate(DRAW_DATE))
                .isFalse();
    }

    private void givenWinningNumbers() {
        when(numberGeneratorFacade.retrieveWinningNumbersByDrawDate(DRAW_DATE))
                .thenReturn(WinningNumbersDto.builder()
                        .mainNumbers(Set.of(1, 2, 3, 4, 5))
                        .euroNumbers(Set.of(1, 2))
                        .drawDate(DRAW_DATE)
                        .build());
    }

    private void givenTickets() {
        when(numberReceiverFacade.retrieveAllTicketsByDrawDate(DRAW_DATE))
                .thenReturn(List.of(
                        TicketDto.builder()
                                .hash("first")
                                .drawDate(DRAW_DATE)
                                .mainNumbers(Set.of(1, 2, 3, 4, 5))
                                .euroNumbers(Set.of(1, 2))
                                .build(),
                        TicketDto.builder()
                                .hash("second")
                                .drawDate(DRAW_DATE)
                                .mainNumbers(Set.of(1, 2, 10, 11, 12))
                                .euroNumbers(Set.of(8, 9))
                                .build()
                ));
    }

    private List<LotteryResult> toList(Iterable<LotteryResult> results) {
        java.util.ArrayList<LotteryResult> list = new java.util.ArrayList<>();
        results.forEach(list::add);
        return list;
    }
}
