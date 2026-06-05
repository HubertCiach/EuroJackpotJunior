package org.example.domain.numbergenerator.Dto;

import lombok.Builder;

import java.util.Set;

@Builder
public record FiveRandomNumbersDto(Set<Integer> numbers) {
}
