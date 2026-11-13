package org.example.domain.resultchecker;

import lombok.Builder;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Set;

@Document
@Builder
public record LotteryResult(
                            @Id String hash,
                            LocalDateTime drawDate,
                            Set<Integer> mainHits,
                            Set<Integer> euroHits,
                            WinningCombination winningCombination) {
}
