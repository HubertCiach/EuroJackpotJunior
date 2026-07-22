package org.example.domain.resultannouncer;

import org.example.domain.resultannouncer.Dto.ResultAnnouncerResponseDto;
import org.example.domain.resultannouncer.Dto.ResponseDto;
import org.example.domain.resultchecker.Dto.ResultDto;
import org.example.domain.resultchecker.ResultCheckerFacade;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.example.domain.resultannouncer.isWinnerMessage.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class NumberAnnouncerFacadeTest {
    ResultCheckerFacade resultCheckerFacade = mock(ResultCheckerFacade.class);
    IsWinnerResultRepository isWinnerResultRepository = new IsWinnerResultRepositoryTestImpl();

    @Test
    public void it_should_return_response_with_lose_message_if_ticket_is_not_winning_ticket() {
//        given
        ResultAnnouncerFacade resultAnnouncerFacade = new ResultAnnouncerConfiguration().resultAnnouncerFacade(resultCheckerFacade, isWinnerResultRepository, Clock.systemUTC());
        LocalDateTime drawDate = LocalDateTime.of(2026, 1, 24, 12, 0, 0);
        ResultDto resultDto = ResultDto.builder()
                .hash("abc")
                .numbers(Set.of(1, 2, 3, 4, 5))
                .correctNumbers(Set.of())
                .drawDate(drawDate)
                .isWinner(false)
                .build();
        when(resultCheckerFacade.findByTicketId(resultDto.hash())).thenReturn(resultDto);
//        when
        ResultAnnouncerResponseDto isWinnerResultAnnouncerDto = resultAnnouncerFacade.checkTicket("abc");
//        then
        ResponseDto isWinnerResultDto = ResponseDto.builder()
                .hash("abc")
                .numbersFromUser(Set.of(1, 2, 3, 4, 5))
                .correctNumbers(Set.of())
                .drawDate(drawDate)
                .isWinner(false)
                .build();
        ResultAnnouncerResponseDto expectedIsWinnerResultDto = new ResultAnnouncerResponseDto(isWinnerResultDto, LOSE.info);
        assertThat(isWinnerResultAnnouncerDto).isEqualTo(expectedIsWinnerResultDto);
    }

    @Test
    public void it_should_return_response_with_win_message_if_ticket_is_winning_ticket() {
        LocalDateTime drawDate = LocalDateTime.of(2026, 1, 24, 12, 0, 0);
        ResultAnnouncerFacade resultAnnouncerFacade = new ResultAnnouncerConfiguration().resultAnnouncerFacade(resultCheckerFacade, isWinnerResultRepository, Clock.systemUTC());
        ResultDto resultDto = ResultDto.builder()
                .hash("abc")
                .numbers(Set.of(1, 2, 3, 4, 5))
                .correctNumbers(Set.of(1, 2, 3, 4, 5))
                .drawDate(drawDate)
                .isWinner(true)
                .build();
        when(resultCheckerFacade.findByTicketId(resultDto.hash())).thenReturn(resultDto);
//        when
        ResultAnnouncerResponseDto isWinnerResultAnnouncerDto = resultAnnouncerFacade.checkTicket("abc");
//        then
        ResponseDto isWinnerResultDto = ResponseDto.builder()
                .hash("abc")
                .numbersFromUser(Set.of(1, 2, 3, 4, 5))
                .correctNumbers(Set.of(1, 2, 3, 4, 5))
                .drawDate(drawDate)
                .isWinner(true)
                .build();
        ResultAnnouncerResponseDto expectedIsWinnerResultDto = new ResultAnnouncerResponseDto(isWinnerResultDto, WIN.info);
        assertThat(isWinnerResultAnnouncerDto).isEqualTo(expectedIsWinnerResultDto);
    }

    @Test
    public void it_should_return_response_with_wait_message_if_date_is_before_announcement_time() {
        LocalDateTime drawDate = LocalDateTime.of(2026, 1, 24, 12, 0, 0);
        Clock clock = Clock.fixed(LocalDateTime.of(2026, 1, 24, 11, 0, 0).toInstant(ZoneOffset.UTC), ZoneOffset.UTC);
        ResultAnnouncerFacade resultAnnouncerFacade = new ResultAnnouncerConfiguration().resultAnnouncerFacade(resultCheckerFacade, isWinnerResultRepository, clock);
        ResultDto resultDto = ResultDto.builder()
                .hash("abc")
                .numbers(Set.of(1, 2, 3, 4, 5))
                .correctNumbers(Set.of(1, 2, 3, 4, 5))
                .drawDate(drawDate)
                .isWinner(true)
                .build();
        when(resultCheckerFacade.findByTicketId(resultDto.hash())).thenReturn(resultDto);
//        when
        ResultAnnouncerResponseDto isWinnerResultAnnouncerDto = resultAnnouncerFacade.checkTicket(resultDto.hash());
//        then
        ResponseDto isWinnerResultDto = ResponseDto.builder()
                .hash("abc")
                .numbersFromUser(Set.of(1, 2, 3, 4, 5))
                .correctNumbers(Set.of(1, 2, 3, 4, 5))
                .drawDate(drawDate)
                .isWinner(true)
                .build();
        ResultAnnouncerResponseDto expectedIsWinnerResultDto = new ResultAnnouncerResponseDto(isWinnerResultDto, WAIT.info);
        assertThat(isWinnerResultAnnouncerDto).isEqualTo(expectedIsWinnerResultDto);
    }

    @Test
    public void it_should_return_response_with_hash_does_not_exist_message_if_hash_does_not_exist() {
//        given
        LocalDateTime drawDate = LocalDateTime.of(2026, 1, 24, 12, 0, 0);
        String hash = "abc";
        ResultAnnouncerFacade resultAnnouncerFacade = new ResultAnnouncerConfiguration().resultAnnouncerFacade(resultCheckerFacade, isWinnerResultRepository, Clock.systemUTC());
        when(resultCheckerFacade.findByTicketId(hash)).thenReturn(null);
//        when
        ResultAnnouncerResponseDto isWinnerResultAnnouncerDto = resultAnnouncerFacade.checkTicket(hash);
//        then
        ResultAnnouncerResponseDto expectedIsWinnerResultDto = new ResultAnnouncerResponseDto(null, HASH_DOES_NOT_EXIST.info);
        assertThat(expectedIsWinnerResultDto).isEqualTo(isWinnerResultAnnouncerDto);
    }

    @Test
    public void it_should_return_response_with_hash_does_not_exist_message_if_response_is_not_saved_to_db_yet() {
        //given
        LocalDateTime drawDate = LocalDateTime.of(2022, 12, 17, 12, 0, 0);
        String hash = "abc";
        ResultDto resultDto = ResultDto.builder()
                .hash("abc")
                .numbers(Set.of(1, 2, 3, 4, 5))
                .correctNumbers(Set.of(1, 2, 3, 4, 5))
                .drawDate(drawDate)
                .isWinner(true)
                .build();
        when(resultCheckerFacade.findByTicketId(hash)).thenReturn(resultDto);

        ResultAnnouncerFacade resultAnnouncerFacade = new ResultAnnouncerConfiguration().resultAnnouncerFacade(resultCheckerFacade, isWinnerResultRepository, Clock.systemUTC());
        ResultAnnouncerResponseDto isWinnerResultAnnouncerDto1 = resultAnnouncerFacade.checkTicket(hash);
//        String underTest = isWinnerResultAnnouncerDto1.responseDto().hash();
        //when
        ResultAnnouncerResponseDto isWinnerResultAnnouncerDto = resultAnnouncerFacade.checkTicket(hash);
        //then
        ResultAnnouncerResponseDto expectedResult = new ResultAnnouncerResponseDto(
                isWinnerResultAnnouncerDto.responseDto()
                ,CHECKED.info);
        assertThat(isWinnerResultAnnouncerDto).isEqualTo(expectedResult);
    }

}