package org.example.domain.numberreceiver;

import lombok.Builder;

import java.util.List;
import java.util.Set;

@Builder
public record PlayerNumbers(
        List<Integer> mainNumbers,
        List<Integer> euroNumbers
) {
}
