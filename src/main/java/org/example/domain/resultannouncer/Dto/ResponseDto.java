package org.example.domain.resultannouncer.Dto;

import lombok.Builder;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Set;

@Builder
public record ResponseDto(String hash,
                          Set<Integer> numbersFromUser,
                          Set<Integer> correctNumbers,
                          LocalDateTime drawDate,
                          boolean isWinner) implements Serializable {
}
