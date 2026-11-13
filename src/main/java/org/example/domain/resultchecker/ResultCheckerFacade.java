package org.example.domain.resultchecker;

import lombok.AllArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.example.domain.numbergenerator.dto.WinningNumbersDto;
import org.example.domain.numbergenerator.NumberGeneratorFacade;
import org.example.domain.numberreceiver.NumberReceiverFacade;
import org.example.domain.numberreceiver.dto.TicketDto;
import org.example.domain.resultchecker.Dto.PlayersDto;
import org.example.domain.resultchecker.Dto.ResultDto;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@AllArgsConstructor
@Log4j2
public class ResultCheckerFacade    {

    NumberGeneratorFacade numberGeneratorFacade;
    NumberReceiverFacade numberReceiverFacade;
    WinnerRetriever winnerRetriever;
    PlayerRepository playerRepository;
    DrawProcessingRepository drawProcessingRepository;

    public void generateResults(LocalDateTime drawDate) {

        DrawProcessing processing = drawProcessingRepository
                .findById(drawDate)
                .orElseGet(() -> DrawProcessing.builder()
                        .drawDate(drawDate)
                        .status(DrawProcessingStatus.PENDING)
                        .build());

        if (processing.getStatus() == DrawProcessingStatus.COMPLETED) {
            log.info("Results for {} are already completed.", drawDate);
            return;
        }

        processing.setStatus(DrawProcessingStatus.PROCESSING);
        processing.setStartedAt(LocalDateTime.now());
        processing.setErrorMessage(null);

        drawProcessingRepository.save(processing);

        try {
            WinningNumbersDto winningNumbers = numberGeneratorFacade.retrieveWinningNumbersByDrawDate(drawDate);
            List<TicketDto> ticketDtos = numberReceiverFacade.retrieveAllTicketsByDrawDate(drawDate);
            List<Ticket> tickets = Mapper.mapFromTicketDtoToTicket(ticketDtos);
            List<LotteryResult> results = winnerRetriever.retrieveAllResults(
                    tickets,
                    winningNumbers.mainNumbers(),
                    winningNumbers.euroNumbers()
            );

            playerRepository.saveAll(results);

            processing.setStatus(DrawProcessingStatus.COMPLETED);
            processing.setCompletedAt(LocalDateTime.now());
            drawProcessingRepository.save(processing);

        } catch (RuntimeException exception) {
            processing.setStatus(DrawProcessingStatus.PENDING);
            processing.setErrorMessage(exception.getMessage());
            drawProcessingRepository.save(processing);

            throw exception;
        }
    }

    public ResultDto findByTicketId(String ticketId) {
        LotteryResult player = playerRepository.findByHash(ticketId)
                .orElseThrow(() -> new PlayerResultNotFoundException("Not found for id: " + ticketId));
        return ResultDto.builder()
                .hash(player.hash())
                .drawDate(player.drawDate())
                .mainHits(player.mainHits())
                .euroHits(player.euroHits())
                .winningCombination(player.winningCombination())
                .build();
    }

    public boolean areResultsGeneratedByDate(LocalDateTime drawDate) {
        return playerRepository.existsByDrawDate(drawDate);
    }

    public boolean areResultsCompletedByDate(LocalDateTime drawDate) {
        return drawProcessingRepository.findById(drawDate)
                .map(processing ->
                        processing.getStatus() == DrawProcessingStatus.COMPLETED)
                .orElse(false);
    }
}
