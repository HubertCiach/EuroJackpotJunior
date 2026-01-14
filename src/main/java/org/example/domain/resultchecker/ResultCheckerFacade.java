package org.example.domain.resultchecker;

import lombok.AllArgsConstructor;
import org.example.domain.numbergenerator.Dto.WinningNumbersDto;
import org.example.domain.numbergenerator.NumberGeneratorFacade;
import org.example.domain.numberreceiver.NumberReceiverFacade;
import org.example.domain.numberreceiver.dto.TicketDto;
import org.example.domain.resultchecker.Dto.PlayerDto;

import java.util.List;
import java.util.Set;

@AllArgsConstructor
public class ResultCheckerFacade    {

    NumberGeneratorFacade numberGeneratorFacade;
    NumberReceiverFacade numberReceiverFacade;
    WinnerRetriever winnerRetriever;

    public PlayerDto generateWinners() {
        WinningNumbersDto winningNumbersDto = numberGeneratorFacade.generateWinningNumbers();
        Set<Integer> winningNumbers = winningNumbersDto.winningNumbers();

        List<TicketDto> ticketDtos = numberReceiverFacade.retrieveAllTicketsByNextDrawDate();

        winnerRetriever.retrieveAllWinners(tickets, winningNumbers);

        return null;
    }
}
