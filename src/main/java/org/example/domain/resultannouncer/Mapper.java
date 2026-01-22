package org.example.domain.resultannouncer;

import org.example.domain.resultannouncer.Dto.IsWinnerResultDto;

public class Mapper {
    static IsWinnerResultDto mapToIsWinnerResultDto(IsWinnerResult isWinnerResult) {
        return IsWinnerResultDto.builder()
                .hash(isWinnerResult.hash())
                .drawDate(isWinnerResult.drawDate())
                .numbersFromUser(isWinnerResult.numbersFromUser())
                .correctNumbers(isWinnerResult.correctNumbers())
                .isWinner(isWinnerResult.isWinner())
                .build();
    }
}
