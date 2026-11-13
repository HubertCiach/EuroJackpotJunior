package org.example.domain.resultchecker;

import org.example.domain.numberreceiver.dto.TicketDto;
import org.example.domain.resultchecker.Dto.ResultDto;

import java.util.List;

public class Mapper {

    static List<Ticket> mapFromTicketDtoToTicket(List<TicketDto> ticketDtos) {
        return ticketDtos.stream()
                .map(ticketDto -> Ticket.builder()
                        .hash(ticketDto.hash())
                        .mainNumbers(ticketDto.mainNumbers())
                        .euroNumbers(ticketDto.euroNumbers())
                        .drawDate(ticketDto.drawDate())
                        .build())
                .toList();
    }

    static List<ResultDto> mapFromLotteryResultsToResultsDto(List<LotteryResult> results) {
        return results.stream()
                .map(result -> ResultDto.builder()
                        .mainHits(result.mainHits())
                        .euroHits(result.euroHits())
                        .hash(result.hash())
                        .drawDate(result.drawDate())
                        .winningCombination(result.winningCombination())
                        .build())
                .toList();
    }
}
