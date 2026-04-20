package org.example.domain.resultannouncer;

import lombok.Builder;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.Set;

@Builder
@Document
record IsWinnerResult(
        @Id String hash,
        Set<Integer> numbersFromUser,
        Set<Integer> correctNumbers,
        LocalDateTime drawDate,
        boolean isWinner) {
}
