package org.example.domain.resultchecker;

import lombok.Builder;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Set;

@Builder
@Document(collection = "results")
public record LotteryResult(
        @Id String hash,
        Set<Integer> numbers,
        Set<Integer> correctNumbers,
        LocalDateTime drawDate,
        boolean isWinner) implements Serializable {
}
