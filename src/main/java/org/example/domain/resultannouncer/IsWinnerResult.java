package org.example.domain.resultannouncer;

import lombok.Builder;

import java.time.LocalDateTime;
import java.util.Set;

@Builder
record IsWinnerResult(String hash,
                             Set<Integer> numbersFromUser,
                             Set<Integer> correctNumbers,
                             LocalDateTime drawDate,
                             boolean isWinner) {
}
