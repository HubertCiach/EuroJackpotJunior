package org.example.domain.resultchecker.Dto;

import lombok.Builder;

import java.time.LocalDateTime;
import java.util.Set;

@Builder
public record ResultDto(String hash,
                        Set<Integer> numbers,
                        Set<Integer> correctNumbers,
                        LocalDateTime drawDate,
                        boolean isWinner) {
}
