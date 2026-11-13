package org.example.domain.numbergenerator.dto;

import lombok.Builder;

import java.time.LocalDateTime;
import java.util.Set;

@Builder
public record WinningNumbersDto(Set<Integer> mainNumbers, Set<Integer> euroNumbers, LocalDateTime drawDate) {
}
