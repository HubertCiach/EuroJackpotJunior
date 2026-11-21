package org.example.domain.resultchecker;

import org.example.domain.numberreceiver.dto.TicketDto;
import org.example.domain.resultchecker.dto.ResultDto;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

public class MapperTest {

    @Test
    void should_map_ticket_dto_to_ticket() {

        LocalDateTime drawDate =
                LocalDateTime.of(2026, 1, 17, 12, 0);

        TicketDto ticketDto = TicketDto.builder()
                .hash("hash")
                .drawDate(drawDate)
                .mainNumbers(Set.of(1, 2, 3, 4, 5))
                .euroNumbers(Set.of(1, 2))
                .build();

        List<Ticket> tickets =
                Mapper.mapFromTicketDtoToTicket(List.of(ticketDto));

        assertThat(tickets)
                .hasSize(1);

        Ticket ticket = tickets.get(0);

        assertThat(ticket.hash())
                .isEqualTo("hash");

        assertThat(ticket.drawDate())
                .isEqualTo(drawDate);

        assertThat(ticket.mainNumbers())
                .containsExactlyInAnyOrder(1, 2, 3, 4, 5);

        assertThat(ticket.euroNumbers())
                .containsExactlyInAnyOrder(1, 2);
    }

    @Test
    void should_map_lottery_results_to_result_dto() {

        LocalDateTime drawDate =
                LocalDateTime.of(2026, 1, 17, 12, 0);

        LotteryResult result = LotteryResult.builder()
                .hash("hash")
                .drawDate(drawDate)
                .mainHits(Set.of(1, 2, 3))
                .euroHits(Set.of(1))
                .winningCombination(
                        WinningCombination.THREE_PLUS_ONE
                )
                .build();

        List<ResultDto> resultDtos =
                Mapper.mapFromLotteryResultsToResultsDto(List.of(result));

        assertThat(resultDtos)
                .hasSize(1);

        ResultDto dto = resultDtos.get(0);

        assertThat(dto.hash())
                .isEqualTo("hash");

        assertThat(dto.drawDate())
                .isEqualTo(drawDate);

        assertThat(dto.mainHits())
                .containsExactlyInAnyOrder(1, 2, 3);

        assertThat(dto.euroHits())
                .containsExactly(1);

        assertThat(dto.winningCombination())
                .isEqualTo(WinningCombination.THREE_PLUS_ONE);
    }

    @Test
    void should_return_empty_list_when_no_tickets_are_provided() {
        assertThat(Mapper.mapFromTicketDtoToTicket(List.of()))
                .isEmpty();
    }

    @Test
    void should_return_empty_list_when_no_results_are_provided() {
        assertThat(Mapper.mapFromLotteryResultsToResultsDto(List.of()))
                .isEmpty();
    }
}
