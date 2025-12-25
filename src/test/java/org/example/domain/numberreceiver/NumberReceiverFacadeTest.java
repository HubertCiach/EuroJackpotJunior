package org.example.domain.numberreceiver;

/*
 * Klient podaje 5 liczb z 50 i 2 z 12
 * Nie mogą się powtarzać
 * klient dostaje informację o dacie losowania
 * klient dostaje numer id swoje kuponu
 * */



import org.example.domain.AdjustableClock;
import org.example.domain.numberreceiver.dto.InputNumberResultDto;
import org.example.domain.numberreceiver.dto.TicketDto;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;

class NumberReceiverFacadeTest {

    AdjustableClock clock = new AdjustableClock(LocalDateTime.of(2025, 12, 20, 12, 0, 0)
            .toInstant(ZoneOffset.UTC), ZoneOffset.UTC);

    NumberReceiverFacade numberReceiverFacade = new NumberReceiverFacade(
                new NumberValidator(),
                new InMemoryNumberReceiverRepository(),
                clock
    );

    @Test
    public void should_return_success_when_user_give_5_numbers() {
        Set<Integer> numbersFromUser = Set.of(1, 2, 3, 4, 5);
        InputNumberResultDto result = numberReceiverFacade.inputNumbers(numbersFromUser);
        assertThat(result.message()).isEqualTo("success");
    }

    @Test
    public void should_return_failed_when_user_give_less_than_5_numbers() {
        Set<Integer> numbersFromUser = Set.of(1, 2, 3, 4);
        InputNumberResultDto result = numberReceiverFacade.inputNumbers(numbersFromUser);
        assertThat(result.message()).isEqualTo("failed");
    }

    @Test
    public void should_return_failed_when_user_give_more_than_5_numbers() {
        Set<Integer> numbersFromUser = Set.of(1, 2, 3, 4, 5, 6);
        InputNumberResultDto result = numberReceiverFacade.inputNumbers(numbersFromUser);
        assertThat(result.message()).isEqualTo("failed");
    }

    @Test
    public void should_return_failed_when_user_give_number_out_of_range_of_1_to_50() {
        Set<Integer> numbersFromUser = Set.of(1, 2, 3, 4, 500);
        InputNumberResultDto result = numberReceiverFacade.inputNumbers(numbersFromUser);
        assertThat(result.message()).isEqualTo("failed");
    }

    @Test
    public void should_return_save_to_database_when_user_gave_five_numbers() {
        Set<Integer> numbersFromUser = Set.of(1, 2, 3, 4, 5);
        InputNumberResultDto result = numberReceiverFacade.inputNumbers(numbersFromUser);
        LocalDateTime drawDate = LocalDateTime.of(2025,12, 20, 12, 0, 0);

        List<TicketDto> ticketDtos = numberReceiverFacade.userNumbers(drawDate);

        assertThat(ticketDtos).contains(
                TicketDto.builder()
                        .ticketId(result.ticketId())
                        .drawDate(result.drawDate())
                        .numbersFromUser(result.numbersFromUser())
                        .build()
        );
    }
}