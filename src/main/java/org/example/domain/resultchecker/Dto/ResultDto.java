package org.example.domain.resultchecker.Dto;

import java.time.LocalDateTime;
import java.util.Set;

public record ResultDto(String hash,
                        Set<Integer> numbers,
                        Set<Integer> correctNumbers,
                        LocalDateTime drawDate,
                        boolean isWinner) {
}
