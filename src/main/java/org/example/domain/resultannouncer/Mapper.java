package org.example.domain.resultannouncer;

import org.example.domain.resultannouncer.dto.ResponseDto;

public class Mapper {
    static ResponseDto mapToResponseDto(IsWinnerResult isWinnerResult) {
        return ResponseDto.builder()
                .hash(isWinnerResult.hash())
                .mainHits(isWinnerResult.mainHits())
                .euroHits(isWinnerResult.euroHits())
                .drawDate(isWinnerResult.drawDate())
                .winningCombination(isWinnerResult.winningCombination())
                .build();
    }
}
