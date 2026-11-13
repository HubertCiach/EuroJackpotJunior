package org.example.domain.numbergenerator.dto;

import lombok.Builder;

import java.util.Set;
@Builder
public record GeneratedNumbers(
        Set<Integer> mainNumbers,
        Set<Integer> euroNumbers
) {
}
