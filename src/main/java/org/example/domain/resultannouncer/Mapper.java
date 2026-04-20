package org.example.domain.resultannouncer;

import org.example.domain.resultannouncer.Dto.ResponseDto;

public class Mapper {
    static ResponseDto mapToIsWinnerResultDto(IsWinnerResult isWinnerResult) {
        return ResponseDto.builder()
                .hash(isWinnerResult.hash())
                .drawDate(isWinnerResult.drawDate())
                .numbersFromUser(isWinnerResult.numbersFromUser())
                .correctNumbers(isWinnerResult.correctNumbers())
                .isWinner(isWinnerResult.isWinner())
                .build();
    }
}
