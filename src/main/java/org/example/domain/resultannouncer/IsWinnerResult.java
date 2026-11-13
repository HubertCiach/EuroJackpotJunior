package org.example.domain.resultannouncer;

import lombok.Builder;
import org.example.domain.resultchecker.WinningCombination;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.Set;

@Builder
@Document
record IsWinnerResult(
        @Id String hash,
        Set<Integer> mainHits,
        Set<Integer> euroHits,
        LocalDateTime drawDate,
        WinningCombination winningCombination) {
}
