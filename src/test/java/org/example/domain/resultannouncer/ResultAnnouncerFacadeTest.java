package org.example.domain.resultannouncer;

import org.example.domain.resultannouncer.dto.ResponseDto;
import org.example.domain.resultannouncer.dto.ResultAnnouncerResponseDto;
import org.example.domain.resultchecker.dto.ResultDto;
import org.example.domain.resultchecker.PlayerResultNotFoundException;
import org.example.domain.resultchecker.ResultCheckerFacade;
import org.example.domain.resultchecker.WinningCombination;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.example.domain.resultannouncer.WinnerMessage.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ResultAnnouncerFacadeTest {

    private static final String HASH = "abc";

    private static final LocalDateTime DRAW_DATE =
            LocalDateTime.of(2026, 1, 24, 12, 0);

    @Mock
    private ResultCheckerFacade resultCheckerFacade;

    @Mock
    private IsWinnerResultRepository repository;

    private ResultAnnouncerFacade facade;

    @BeforeEach
    void setUp() {
        facade = createFacade(afterDrawClock());
    }

    @Test
    void shouldReturnCheckedMessageWhenResultIsAlreadyCached() {
        // given
        IsWinnerResult cachedResult = cachedResult(
                WinningCombination.THREE_PLUS_ONE
        );

        when(repository.findById(HASH))
                .thenReturn(Optional.of(cachedResult));

        // when
        ResultAnnouncerResponseDto response = facade.checkTicket(HASH);

        // then
        assertThat(response).isEqualTo(
                new ResultAnnouncerResponseDto(
                        responseDto(cachedResult),
                        CHECKED.info
                )
        );

        verify(repository).findById(HASH);
        verifyNoInteractions(resultCheckerFacade);
        verify(repository, never()).save(any(IsWinnerResult.class));
    }

    @Test
    void shouldPropagateExceptionWhenTicketDoesNotExist() {
        // given
        when(resultCheckerFacade.findByTicketId(HASH))
                .thenThrow(
                        new PlayerResultNotFoundException(
                                "Not found for id: " + HASH
                        )
                );

        // when
        Throwable throwable =
                catchThrowable(() -> facade.checkTicket(HASH));

        // then
        assertThat(throwable)
                .isInstanceOf(PlayerResultNotFoundException.class)
                .hasMessage("Not found for id: " + HASH);

        verify(repository).findById(HASH);
        verify(resultCheckerFacade).findByTicketId(HASH);
        verify(repository, never()).save(any(IsWinnerResult.class));
    }

    @Test
    void shouldReturnWaitBeforeDrawTimeAndNotSaveResult() {
        // given
        ResultDto resultDto = resultDto(
                WinningCombination.FIVE_PLUS_TWO
        );

        when(resultCheckerFacade.findByTicketId(HASH))
                .thenReturn(resultDto);

        facade = createFacade(clockAt("2026-01-24T11:00:00Z"));

        // when
        ResultAnnouncerResponseDto response = facade.checkTicket(HASH);

        // then
        assertThat(response).isEqualTo(
                new ResultAnnouncerResponseDto(
                        responseDto(resultDto),
                        WAIT.info
                )
        );

        verify(repository, never()).save(any(IsWinnerResult.class));
    }

    @Test
    void shouldReturnWaitAtExactDrawTimeAndNotSaveResult() {
        // given
        ResultDto resultDto = resultDto(
                WinningCombination.FIVE_PLUS_TWO
        );

        when(resultCheckerFacade.findByTicketId(HASH))
                .thenReturn(resultDto);

        facade = createFacade(clockAt("2026-01-24T12:00:00Z"));

        // when
        ResultAnnouncerResponseDto response = facade.checkTicket(HASH);

        // then
        assertThat(response).isEqualTo(
                new ResultAnnouncerResponseDto(
                        responseDto(resultDto),
                        WAIT.info
                )
        );

        verify(repository, never()).save(any(IsWinnerResult.class));
    }

    @Test
    void shouldReturnWinAndSaveResultForWinningTicket() {
        // given
        ResultDto resultDto = resultDto(
                WinningCombination.FIVE_PLUS_TWO
        );

        when(resultCheckerFacade.findByTicketId(HASH))
                .thenReturn(resultDto);

        // when
        ResultAnnouncerResponseDto response = facade.checkTicket(HASH);

        // then
        assertThat(response).isEqualTo(
                new ResultAnnouncerResponseDto(
                        responseDto(resultDto),
                        WIN.info
                )
        );

        ArgumentCaptor<IsWinnerResult> captor =
                ArgumentCaptor.forClass(IsWinnerResult.class);

        verify(repository).save(captor.capture());

        IsWinnerResult savedResult = captor.getValue();

        assertThat(savedResult.hash()).isEqualTo(HASH);
        assertThat(savedResult.drawDate()).isEqualTo(DRAW_DATE);
        assertThat(savedResult.mainHits()).isEqualTo(resultDto.mainHits());
        assertThat(savedResult.euroHits()).isEqualTo(resultDto.euroHits());
        assertThat(savedResult.winningCombination())
                .isEqualTo(WinningCombination.FIVE_PLUS_TWO);
    }

    @Test
    void shouldReturnLoseAndSaveResultForNonWinningTicket() {
        // given
        ResultDto resultDto = resultDto(
                WinningCombination.ZERO_PLUS_ZERO
        );

        when(resultCheckerFacade.findByTicketId(HASH))
                .thenReturn(resultDto);

        // when
        ResultAnnouncerResponseDto response = facade.checkTicket(HASH);

        // then
        assertThat(response).isEqualTo(
                new ResultAnnouncerResponseDto(
                        responseDto(resultDto),
                        LOSE.info
                )
        );

        ArgumentCaptor<IsWinnerResult> captor =
                ArgumentCaptor.forClass(IsWinnerResult.class);

        verify(repository).save(captor.capture());

        assertThat(captor.getValue().winningCombination())
                .isEqualTo(WinningCombination.ZERO_PLUS_ZERO);
    }

    @Test
    void shouldReturnCheckedOnSecondCheckAfterResultWasSaved() {
        // given
        ResultDto resultDto = resultDto(
                WinningCombination.FIVE_PLUS_TWO
        );

        IsWinnerResult cachedResult = cachedResult(
                WinningCombination.FIVE_PLUS_TWO
        );

        when(repository.findById(HASH))
                .thenReturn(Optional.empty())
                .thenReturn(Optional.of(cachedResult));

        when(resultCheckerFacade.findByTicketId(HASH))
                .thenReturn(resultDto);

        // when
        ResultAnnouncerResponseDto firstResponse = facade.checkTicket(HASH);
        ResultAnnouncerResponseDto secondResponse = facade.checkTicket(HASH);

        // then
        assertThat(firstResponse.message()).isEqualTo(WIN.info);

        assertThat(secondResponse).isEqualTo(
                new ResultAnnouncerResponseDto(
                        responseDto(cachedResult),
                        CHECKED.info
                )
        );

        verify(resultCheckerFacade, times(1)).findByTicketId(HASH);
        verify(repository, times(1)).save(any(IsWinnerResult.class));
        verify(repository, times(2)).findById(HASH);
    }

    @Test
    void shouldNotSaveResultWhenResultCheckerThrowsException() {
        // given
        when(resultCheckerFacade.findByTicketId(HASH))
                .thenThrow(new PlayerResultNotFoundException("Ticket not found"));

        // when
        Throwable throwable =
                catchThrowable(() -> facade.checkTicket(HASH));

        // then
        assertThat(throwable)
                .isInstanceOf(PlayerResultNotFoundException.class);

        verify(repository, never()).save(any(IsWinnerResult.class));
    }

    private ResultAnnouncerFacade createFacade(Clock clock) {
        return new ResultAnnouncerFacade(
                resultCheckerFacade,
                repository,
                clock
        );
    }

    private Clock afterDrawClock() {
        return clockAt("2026-01-24T13:00:00Z");
    }

    private Clock clockAt(String instant) {
        return Clock.fixed(
                Instant.parse(instant),
                ZoneOffset.UTC
        );
    }

    private ResultDto resultDto(WinningCombination combination) {
        return ResultDto.builder()
                .hash(HASH)
                .mainHits(Set.of(1, 2, 3, 4, 5))
                .euroHits(Set.of(6, 7))
                .drawDate(DRAW_DATE)
                .winningCombination(combination)
                .build();
    }

    private IsWinnerResult cachedResult(
            WinningCombination combination
    ) {
        return IsWinnerResult.builder()
                .hash(HASH)
                .mainHits(Set.of(1, 2, 3))
                .euroHits(Set.of(7))
                .drawDate(DRAW_DATE)
                .winningCombination(combination)
                .build();
    }

    private ResponseDto responseDto(ResultDto resultDto) {
        return ResponseDto.builder()
                .hash(resultDto.hash())
                .mainHits(resultDto.mainHits())
                .euroHits(resultDto.euroHits())
                .drawDate(resultDto.drawDate())
                .winningCombination(resultDto.winningCombination())
                .build();
    }

    private ResponseDto responseDto(IsWinnerResult result) {
        return ResponseDto.builder()
                .hash(result.hash())
                .mainHits(result.mainHits())
                .euroHits(result.euroHits())
                .drawDate(result.drawDate())
                .winningCombination(result.winningCombination())
                .build();
    }
}
