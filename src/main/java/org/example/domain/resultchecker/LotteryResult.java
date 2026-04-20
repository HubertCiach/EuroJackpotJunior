package org.example.domain.resultchecker;

import lombok.Builder;

import java.time.LocalDateTime;
import java.util.Set;

@Builder
public record LotteryResult(String hash,
                            Set<Integer> numbers,
                            Set<Integer> correctNumbers,
                            LocalDateTime drawDate,
                            boolean isWinner) {
}
