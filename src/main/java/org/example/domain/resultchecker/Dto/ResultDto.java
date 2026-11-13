package org.example.domain.resultchecker.Dto;

import lombok.Builder;
import org.example.domain.resultchecker.WinningCombination;

import java.time.LocalDateTime;
import java.util.Set;

@Builder
public record ResultDto(String hash,
                        Set<Integer> mainHits,
                        Set<Integer> euroHits,
                        LocalDateTime drawDate,
                        WinningCombination winningCombination) {
}
