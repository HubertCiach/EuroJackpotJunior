package org.example.domain.resultannouncer;

import lombok.AllArgsConstructor;
import org.example.domain.resultannouncer.Dto.IsWinnerResultAnnouncerDto;
import org.example.domain.resultannouncer.Dto.IsWinnerResultDto;
import org.example.domain.resultchecker.Dto.ResultDto;
import org.example.domain.resultchecker.ResultCheckerFacade;

import static org.example.domain.resultannouncer.isWinnerMessage.HASH_DOES_NOT_EXIST;

@AllArgsConstructor
public class NumberAnnouncerFacade {
    private final ResultCheckerFacade resultCheckerFacade;

    public IsWinnerResultAnnouncerDto checkTicket(String hash) {
        ResultDto byHash = resultCheckerFacade.findByHash(hash);
        if (byHash == null) {
            return new IsWinnerResultAnnouncerDto(null, HASH_DOES_NOT_EXIST.info);
        }
        IsWinnerResultDto.builder()
                .hash(byHash.hash())
                .numbersFromUser(byHash.numbers())
                .correctNumbers(byHash.correctNumbers())
                .drawDate(byHash.drawDate())
                .isWinner(byHash.isWinner())
                .build();

        return null;
    }
}
