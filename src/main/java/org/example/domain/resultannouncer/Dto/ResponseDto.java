package org.example.domain.resultannouncer.Dto;

import lombok.Builder;
import org.example.domain.resultchecker.WinningCombination;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Set;

@Builder
public record ResponseDto(String hash,
                          Set<Integer> mainHits,
                          Set<Integer> euroHits,
                          LocalDateTime drawDate,
                          WinningCombination winningCombination) {
}
