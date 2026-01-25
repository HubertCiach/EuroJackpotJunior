package org.example.domain.resultchecker;

import org.example.domain.numbergenerator.Dto.WinningNumbersDto;
import org.example.domain.numbergenerator.NumberGeneratorFacade;
import org.example.domain.numberreceiver.NumberReceiverFacade;
import org.example.domain.numberreceiver.dto.TicketDto;
import org.example.domain.resultchecker.Dto.PlayersDto;
import org.example.domain.resultchecker.Dto.ResultDto;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ResultCheckerFacadeTest {

    private final NumberGeneratorFacade numberGeneratorFacade = mock(NumberGeneratorFacade.class);
    private final NumberReceiverFacade numberReceiverFacade = mock(NumberReceiverFacade.class);
    private final PlayerRepository playerRepository = new PlayerRepositoryTestImpl();

    @Test
    public void it_should_generate_all_players_with_correct_message() {
//        given
        LocalDateTime nextDrawDate = LocalDateTime.of(2026, 1, 17, 12, 0, 0);
        ResultCheckerFacade resultCheckerFacade = new ResultCheckerConfiguration().createForTest(numberGeneratorFacade, numberReceiverFacade, playerRepository);
        when(numberGeneratorFacade.generateWinningNumbers()).thenReturn(WinningNumbersDto.builder()
                        .winningNumbers(Set.of(1, 2, 3, 4, 5))
                .build());
        when(numberReceiverFacade.retrieveAllTicketsByNextDrawDate()).thenReturn(List.of(TicketDto.builder()
                        .hash("1")
                        .drawDate(nextDrawDate)
                        .numbersFromUser(Set.of(1, 2, 3, 4, 5))
                        .build(),
                TicketDto.builder()
                        .hash("2")
                        .drawDate(nextDrawDate)
                        .numbersFromUser(Set.of(1, 2, 3, 4, 6))
                        .build(),
                TicketDto.builder()
                        .hash("3")
                        .drawDate(nextDrawDate)
                        .numbersFromUser(Set.of(1, 2, 3, 4, 7))
                        .build())
        );
//        when
        PlayersDto playersDto = resultCheckerFacade.generateWinners();
        List<ResultDto> results = playersDto.results();
        ResultDto resultDto = ResultDto.builder()
                .hash("1")
                .numbers(Set.of(1, 2, 3, 4, 5))
                .correctNumbers(Set.of(1, 2, 3, 4, 5))
                .drawDate(nextDrawDate)
                .isWinner(true)
                .build();
        ResultDto resultDto1 = ResultDto.builder()
                .hash("2")
                .numbers(Set.of(1, 2, 3, 4, 6))
                .correctNumbers(Set.of(1, 2, 3, 4))
                .drawDate(nextDrawDate)
                .isWinner(true)
                .build();
        ResultDto resultDto2 = ResultDto.builder()
                .hash("3")
                .numbers(Set.of(1, 2, 3, 4, 7))
                .correctNumbers(Set.of(1, 2, 3, 4))
                .drawDate(nextDrawDate)
                .isWinner(true)
                .build();
//         then
        assertThat(results).contains(resultDto, resultDto1, resultDto2);
        String message = playersDto.message();
        assertThat(message).isEqualTo("success");
    }

    @Test
    public void it_should_generate_fail_message_when_winningNumbers_equal_null() {
//        given
        when(numberGeneratorFacade.generateWinningNumbers()).thenReturn(WinningNumbersDto.builder()
                        .winningNumbers(null)
                .build());
        ResultCheckerFacade resultCheckerFacade = new ResultCheckerConfiguration().createForTest(numberGeneratorFacade, numberReceiverFacade, playerRepository);
//        when
        PlayersDto playersDto = resultCheckerFacade.generateWinners();
//        then
        String message = playersDto.message();
        assertThat(message).isEqualTo("failed");
    }

    @Test
    public void it_should_generate_fail_message_when_winningNumbers_is_empty() {
        //        given
        when(numberGeneratorFacade.generateWinningNumbers()).thenReturn(WinningNumbersDto.builder()
                .winningNumbers(Set.of())
                .build());
        ResultCheckerFacade resultCheckerFacade = new ResultCheckerConfiguration().createForTest(numberGeneratorFacade, numberReceiverFacade, playerRepository);
//        when
        PlayersDto playersDto = resultCheckerFacade.generateWinners();
//        then
        String message = playersDto.message();
        assertThat(message).isEqualTo("failed");
    }

    @Test
    public void it_should_generate_result_with_correct_credentials() {
        LocalDateTime nextDrawDate = LocalDateTime.of(2026, 1, 17, 12, 0, 0);
        ResultCheckerFacade resultCheckerFacade = new ResultCheckerConfiguration().createForTest(numberGeneratorFacade, numberReceiverFacade, playerRepository);
        when(numberGeneratorFacade.generateWinningNumbers()).thenReturn(WinningNumbersDto.builder()
                .winningNumbers(Set.of(1, 2, 3, 4, 5))
                .build());
        String hash = "hash";
        when(numberReceiverFacade.retrieveAllTicketsByNextDrawDate()).thenReturn(List.of(TicketDto.builder()
                        .hash(hash)
                        .drawDate(nextDrawDate)
                        .numbersFromUser(Set.of(1, 2, 10, 12, 50))
                        .build())
        );
        resultCheckerFacade.generateWinners();
        ResultDto byHash = resultCheckerFacade.findByHash(hash);

        ResultDto expectedResult = ResultDto.builder()
                .hash(hash)
                .numbers(Set.of(1, 2, 10, 12, 50))
                .correctNumbers(Set.of(1, 2))
                .drawDate(nextDrawDate)
                .isWinner(false)
                .build();

        assertThat(expectedResult).isEqualTo(byHash);
    }
}