package org.example.domain.resultannouncer;

import org.assertj.core.api.Assertions;
import org.example.domain.resultannouncer.Dto.IsWinnerResultAnnouncerDto;
import org.example.domain.resultannouncer.Dto.IsWinnerResultDto;
import org.example.domain.resultchecker.Dto.ResultDto;
import org.example.domain.resultchecker.ResultCheckerFacade;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.example.domain.resultannouncer.isWinnerMessage.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class NumberAnnouncerFacadeTest {
    ResultCheckerFacade resultCheckerFacade = mock(ResultCheckerFacade.class);
    IsWinnerResultRepository isWinnerResultRepository = new IsWinnerResultRepositoryTestImpl();

    @Test
    public void it_should_return_response_with_lose_message_if_ticket_is_not_winning_ticket() {
//        given
        ResultAnnouncerFacade resultAnnouncerFacade = new ResultAnnouncerConfiguration().createFotTest(resultCheckerFacade, isWinnerResultRepository, Clock.systemUTC());
        LocalDateTime drawDate = LocalDateTime.of(2026, 1, 24, 12, 0, 0);
        ResultDto resultDto = ResultDto.builder()
                .hash("abc")
                .numbers(Set.of(1, 2, 3, 4, 5))
                .correctNumbers(Set.of())
                .drawDate(drawDate)
                .isWinner(false)
                .build();
        when(resultCheckerFacade.findByHash(resultDto.hash())).thenReturn(resultDto);
//        when
        IsWinnerResultAnnouncerDto isWinnerResultAnnouncerDto = resultAnnouncerFacade.checkTicket("abc");
//        then
        IsWinnerResultDto isWinnerResultDto = IsWinnerResultDto.builder()
                .hash("abc")
                .numbersFromUser(Set.of(1, 2, 3, 4, 5))
                .correctNumbers(Set.of())
                .drawDate(drawDate)
                .isWinner(false)
                .build();
        IsWinnerResultAnnouncerDto expectedIsWinnerResultDto = new IsWinnerResultAnnouncerDto(isWinnerResultDto, LOSE.info);
        assertThat(isWinnerResultAnnouncerDto).isEqualTo(expectedIsWinnerResultDto);
    }

    @Test
    public void it_should_return_response_with_win_message_if_ticket_is_winning_ticket() {
        LocalDateTime drawDate = LocalDateTime.of(2026, 1, 24, 12, 0, 0);
        ResultAnnouncerFacade resultAnnouncerFacade = new ResultAnnouncerConfiguration().createFotTest(resultCheckerFacade, isWinnerResultRepository, Clock.systemUTC());
        ResultDto resultDto = ResultDto.builder()
                .hash("abc")
                .numbers(Set.of(1, 2, 3, 4, 5))
                .correctNumbers(Set.of(1, 2, 3, 4, 5))
                .drawDate(drawDate)
                .isWinner(true)
                .build();
        when(resultCheckerFacade.findByHash(resultDto.hash())).thenReturn(resultDto);
//        when
        IsWinnerResultAnnouncerDto isWinnerResultAnnouncerDto = resultAnnouncerFacade.checkTicket("abc");
//        then
        IsWinnerResultDto isWinnerResultDto = IsWinnerResultDto.builder()
                .hash("abc")
                .numbersFromUser(Set.of(1, 2, 3, 4, 5))
                .correctNumbers(Set.of(1, 2, 3, 4, 5))
                .drawDate(drawDate)
                .isWinner(true)
                .build();
        IsWinnerResultAnnouncerDto expectedIsWinnerResultDto = new IsWinnerResultAnnouncerDto(isWinnerResultDto, WIN.info);
        assertThat(isWinnerResultAnnouncerDto).isEqualTo(expectedIsWinnerResultDto);
    }

    @Test
    public void it_should_return_response_with_wait_message_if_date_is_before_announcement_time() {
        LocalDateTime drawDate = LocalDateTime.of(2026, 1, 24, 12, 0, 0);
        Clock clock = Clock.fixed(LocalDateTime.of(2026, 1, 24, 12, 1, 0).toInstant(ZoneOffset.UTC), ZoneOffset.UTC);
        ResultAnnouncerFacade resultAnnouncerFacade = new ResultAnnouncerConfiguration().createFotTest(resultCheckerFacade, isWinnerResultRepository, clock);
        ResultDto resultDto = ResultDto.builder()
                .hash("abc")
                .numbers(Set.of(1, 2, 3, 4, 5))
                .correctNumbers(Set.of(1, 2, 3, 4, 5))
                .drawDate(drawDate)
                .isWinner(true)
                .build();
        when(resultCheckerFacade.findByHash(resultDto.hash())).thenReturn(resultDto);
//        when
        IsWinnerResultAnnouncerDto isWinnerResultAnnouncerDto = resultAnnouncerFacade.checkTicket("abc");
//        then
        IsWinnerResultDto isWinnerResultDto = IsWinnerResultDto.builder()
                .hash("abc")
                .numbersFromUser(Set.of(1, 2, 3, 4, 5))
                .correctNumbers(Set.of(1, 2, 3, 4, 5))
                .drawDate(drawDate)
                .isWinner(true)
                .build();
        IsWinnerResultAnnouncerDto expectedIsWinnerResultDto = new IsWinnerResultAnnouncerDto(isWinnerResultDto, WAIT.info);
        assertThat(isWinnerResultAnnouncerDto).isEqualTo(expectedIsWinnerResultDto);
    }

    @Test
    public void it_should_return_response_with_hash_does_not_exist_message_if_hash_does_not_exist() {
//        given
        LocalDateTime drawDate = LocalDateTime.of(2026, 1, 24, 12, 0, 0);
        String hash = "abc";
        ResultAnnouncerFacade resultAnnouncerFacade = new ResultAnnouncerConfiguration().createFotTest(resultCheckerFacade, isWinnerResultRepository, Clock.systemUTC());
        when(resultCheckerFacade.findByHash(hash)).thenReturn(null);
//        when
        IsWinnerResultAnnouncerDto isWinnerResultAnnouncerDto = resultAnnouncerFacade.checkTicket(hash);
//        then
        IsWinnerResultAnnouncerDto expectedIsWinnerResultDto = new IsWinnerResultAnnouncerDto(null, HASH_DOES_NOT_EXIST.info);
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
        when(resultCheckerFacade.findByHash(hash)).thenReturn(resultDto);

        ResultAnnouncerFacade resultAnnouncerFacade = new ResultAnnouncerConfiguration().createFotTest(resultCheckerFacade, isWinnerResultRepository, Clock.systemUTC());
        IsWinnerResultAnnouncerDto isWinnerResultAnnouncerDto1 = resultAnnouncerFacade.checkTicket(hash);
//        String underTest = isWinnerResultAnnouncerDto1.isWinnerResultDto().hash();
        //when
        IsWinnerResultAnnouncerDto isWinnerResultAnnouncerDto = resultAnnouncerFacade.checkTicket(hash);
        //then
        IsWinnerResultAnnouncerDto expectedResult = new IsWinnerResultAnnouncerDto(
                isWinnerResultAnnouncerDto.isWinnerResultDto()
                ,CHECKED.info);
        assertThat(isWinnerResultAnnouncerDto).isEqualTo(expectedResult);
    }

}