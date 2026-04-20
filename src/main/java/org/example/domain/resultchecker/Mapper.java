package org.example.domain.resultchecker;

import org.example.domain.numberreceiver.dto.TicketDto;
import org.example.domain.resultchecker.Dto.ResultDto;

import java.util.List;

public class Mapper {

    static List<Ticket> mapFromTicketDtoToTicket(List<TicketDto> ticketDtos) {
        return ticketDtos.stream()
                .map(ticketDto -> Ticket.builder()
                        .hash(ticketDto.hash())
                        .numbersFromUser(ticketDto.numbersFromUser())
                        .drawDate(ticketDto.drawDate())
                        .build())
                .toList();
    }

    static List<ResultDto> mapFromPlayersToResultsDto(List<LotteryResult> players) {
        return players.stream()
                .map(player -> ResultDto.builder()
                        .correctNumbers(player.correctNumbers())
                        .numbers(player.numbers())
                        .hash(player.hash())
                        .drawDate(player.drawDate())
                        .isWinner(player.isWinner())
                        .build())
                .toList();
    }
}
