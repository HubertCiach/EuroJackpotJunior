package org.example.domain.resultchecker;

import org.example.domain.numbergenerator.NumberGeneratorFacade;
import org.example.domain.numbergenerator.dto.WinningNumbersDto;
import org.example.domain.numberreceiver.NumberReceiverFacade;
import org.example.domain.numberreceiver.dto.TicketDto;
import org.example.domain.resultchecker.Dto.PlayersDto;
import org.example.domain.resultchecker.Dto.ResultDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

class ResultCheckerFacadeTest {

    private NumberGeneratorFacade numberGeneratorFacade;
    private NumberReceiverFacade numberReceiverFacade;
    private PlayerRepository playerRepository;
    private ResultCheckerFacade resultCheckerFacade;

    @BeforeEach
    void setUp() {

        numberGeneratorFacade = mock(NumberGeneratorFacade.class);
        numberReceiverFacade = mock(NumberReceiverFacade.class);
        playerRepository = mock(PlayerRepository.class);
        resultCheckerFacade = new ResultCheckerFacade(
                numberGeneratorFacade,
                numberReceiverFacade,
                new WinnerRetriever(),
                playerRepository
        );
    }

    @Test
    void should_generate_results_for_all_tickets() {

        LocalDateTime drawDate = LocalDateTime.of(2026, 1, 17, 12, 0);

        when(numberGeneratorFacade.generateWinningNumbers())
                .thenReturn(
                        WinningNumbersDto.builder()
                                .mainNumbers(Set.of(1, 2, 3, 4, 5))
                                .euroNumbers(Set.of(1, 2))
                                .drawDate(drawDate)
                                .build()
                );

        when(numberReceiverFacade.retrieveAllTicketsByNextDrawDate())
                .thenReturn(
                        List.of(
                                TicketDto.builder()
                                        .hash("first")
                                        .drawDate(drawDate)
                                        .mainNumbers(Set.of(1, 2, 3, 4, 5))
                                        .euroNumbers(Set.of(1, 2))
                                        .build(),
                                TicketDto.builder()
                                        .hash("second")
                                        .drawDate(drawDate)
                                        .mainNumbers(Set.of(1, 2, 10, 11, 12))
                                        .euroNumbers(Set.of(8, 9))
                                        .build()
                        )
                );

        PlayersDto results = resultCheckerFacade.generateResults();

        assertThat(results.message()).isEqualTo("success");
        assertThat(results.results()).hasSize(2);

        ResultDto first = results.results().get(0);
        assertThat(first.hash()).isEqualTo("first");
        assertThat(first.mainHits()).containsExactlyInAnyOrder(1, 2, 3, 4, 5);
        assertThat(first.euroHits()).containsExactlyInAnyOrder(1, 2);
        assertThat(first.winningCombination()).isEqualTo(WinningCombination.FIVE_PLUS_TWO);

        ResultDto second = results.results().get(1);
        assertThat(second.hash()).isEqualTo("second");
        assertThat(second.mainHits()).containsExactlyInAnyOrder(1, 2);
        assertThat(second.euroHits()).isEmpty();
        assertThat(second.winningCombination()).isEqualTo(WinningCombination.TWO_PLUS_ZERO);

        verify(playerRepository)
                .saveAll(any());
    }


    @Test
    void should_return_failed_message_when_main_winning_numbers_are_null() {

        when(numberGeneratorFacade.generateWinningNumbers())
                .thenReturn(
                        WinningNumbersDto.builder()
                                .mainNumbers(null)
                                .euroNumbers(Set.of(1, 2))
                                .build()
                );

        PlayersDto results = resultCheckerFacade.generateResults();
        assertThat(results.message()).isEqualTo("failed");
        verifyNoInteractions(
                numberReceiverFacade,
                playerRepository
        );
    }

    @Test
    void should_return_failed_message_when_euro_winning_numbers_are_null() {

        when(numberGeneratorFacade.generateWinningNumbers())
                .thenReturn(
                        WinningNumbersDto.builder()
                                .mainNumbers(Set.of(1, 2, 3, 4, 5))
                                .euroNumbers(null)
                                .build()
                );

        PlayersDto results = resultCheckerFacade.generateResults();
        assertThat(results.message()).isEqualTo("failed");
        verifyNoInteractions(
                numberReceiverFacade,
                playerRepository
        );
    }

    @Test
    void should_return_failed_message_when_main_winning_numbers_are_empty() {

        when(numberGeneratorFacade.generateWinningNumbers())
                .thenReturn(
                        WinningNumbersDto.builder()
                                .mainNumbers(Set.of())
                                .euroNumbers(Set.of(1, 2))
                                .build()
                );

        PlayersDto results = resultCheckerFacade.generateResults();
        assertThat(results.message()).isEqualTo("failed");
        verifyNoInteractions(
                numberReceiverFacade,
                playerRepository
        );
    }

    @Test
    void should_return_failed_message_when_euro_winning_numbers_are_empty() {

        when(numberGeneratorFacade.generateWinningNumbers())
                .thenReturn(
                        WinningNumbersDto.builder()
                                .mainNumbers(Set.of(1, 2, 3, 4, 5))
                                .euroNumbers(Set.of())
                                .build()
                );

        PlayersDto results = resultCheckerFacade.generateResults();
        assertThat(results.message()).isEqualTo("failed");
        verifyNoInteractions(
                numberReceiverFacade,
                playerRepository
        );
    }

    @Test
    void should_find_result_by_ticket_id() {

        LocalDateTime drawDate = LocalDateTime.of(2026, 1, 17, 12, 0);

        LotteryResult lotteryResult =
                LotteryResult.builder()
                        .hash("hash")
                        .drawDate(drawDate)
                        .mainHits(Set.of(1, 2, 3))
                        .euroHits(Set.of(1))
                        .winningCombination(
                                WinningCombination.THREE_PLUS_ONE
                        )
                        .build();

        when(playerRepository.findById("hash")).thenReturn(Optional.of(lotteryResult));

        ResultDto result = resultCheckerFacade.findByTicketId("hash");
        assertThat(result.hash()).isEqualTo("hash");
        assertThat(result.drawDate()).isEqualTo(drawDate);
        assertThat(result.mainHits()).containsExactlyInAnyOrder(1, 2, 3);
        assertThat(result.euroHits()).containsExactly(1);
        assertThat(result.winningCombination()).isEqualTo(WinningCombination.THREE_PLUS_ONE);
    }

    @Test
    void should_throw_exception_when_result_is_not_found() {

        when(playerRepository.findById("missing")).thenReturn(Optional.empty());

        assertThatThrownBy(
                () -> resultCheckerFacade.findByTicketId("missing")
        )
                .isInstanceOf(PlayerResultNotFoundException.class)
                .hasMessage("Not found for id: missing");
    }


}