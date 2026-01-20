package org.example.domain.resultannouncer.Dto;

import lombok.Builder;

import java.time.LocalDateTime;
import java.util.Set;

@Builder
public record IsWinnerResultDto(String hash,
                                Set<Integer> numbersFromUser,
                                Set<Integer> correctNumbers,
                                LocalDateTime drawDate,
                                boolean isWinner) {
}
