package org.example.domain.resultchecker;

import lombok.AllArgsConstructor;
import org.example.domain.numbergenerator.Dto.WinningNumbersDto;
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

    public PlayersDto generateWinners() {
        WinningNumbersDto winningNumbersDto = numberGeneratorFacade.generateWinningNumbers();
        Set<Integer> winningNumbers = winningNumbersDto.winningNumbers();
        if (winningNumbers == null || winningNumbers.isEmpty()) {
            return PlayersDto.builder()
                    .message("failed")
                    .build();
        }
        List<TicketDto> ticketDtos = numberReceiverFacade.retrieveAllTicketsByNextDrawDate();
        List<Ticket> tickets = Mapper.mapFromTicketDtoToTicket(ticketDtos);
        List<LotteryResult> players = winnerRetriever.retrieveAllWinners(tickets, winningNumbers);
        playerRepository.save(players);
        return PlayersDto.builder()
                .results(Mapper.mapFromPlayersToResultsDto(players))
                .message("success")
                .build();
    }

    public ResultDto findByHash(String hash) {
        LotteryResult player = playerRepository.findById(hash)
                .orElseThrow(() -> new PlayerResultNotFoundException("Not found for id: " + hash));
        return ResultDto.builder()
                .hash(player.hash())
                .numbers(player.numbers())
                .correctNumbers(player.correctNumbers())
                .drawDate(player.drawDate())
                .isWinner(player.isWinner())
                .build();
    }
}
