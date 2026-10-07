package org.example.domain.resultchecker;

import lombok.AllArgsConstructor;
import org.example.domain.numbergenerator.dto.WinningNumbersDto;
import org.example.domain.numbergenerator.NumberGeneratorFacade;
import org.example.domain.numberreceiver.NumberReceiverFacade;
import org.example.domain.numberreceiver.dto.TicketDto;
import org.example.domain.resultchecker.Dto.PlayersDto;
import org.example.domain.resultchecker.Dto.ResultDto;

import java.util.List;
import java.util.Set;

@AllArgsConstructor
public class ResultCheckerFacade    {

    NumberGeneratorFacade numberGeneratorFacade;
    NumberReceiverFacade numberReceiverFacade;
    WinnerRetriever winnerRetriever;
    PlayerRepository playerRepository;

    public PlayersDto generateResults() {
        WinningNumbersDto winningNumbersDto = numberGeneratorFacade.generateWinningNumbers();
        Set<Integer> winningMainNumbers = winningNumbersDto.mainNumbers();
        Set<Integer> winningEuroNumbers = winningNumbersDto.euroNumbers();
        if ((winningMainNumbers == null || winningMainNumbers.isEmpty()) || (winningEuroNumbers == null || winningEuroNumbers.isEmpty())) {
            return PlayersDto.builder()
                    .message("failed")
                    .build();
        }
        List<TicketDto> ticketDtos = numberReceiverFacade.retrieveAllTicketsByNextDrawDate();
        List<Ticket> tickets = Mapper.mapFromTicketDtoToTicket(ticketDtos);
        List<LotteryResult> results = winnerRetriever.retrieveAllResults(tickets, winningMainNumbers, winningEuroNumbers);
        playerRepository.saveAll(results);
        return PlayersDto.builder()
                .results(Mapper.mapFromLotteryResultsToResultsDto(results))
                .message("success")
                .build();
    }

    public ResultDto findByTicketId(String ticketId) {
        LotteryResult player = playerRepository.findById(ticketId)
                .orElseThrow(() -> new PlayerResultNotFoundException("Not found for id: " + ticketId));
        return ResultDto.builder()
                .hash(player.hash())
                .drawDate(player.drawDate())
                .mainHits(player.mainHits())
                .euroHits(player.euroHits())
                .winningCombination(player.winningCombination())
                .build();
    }
}
