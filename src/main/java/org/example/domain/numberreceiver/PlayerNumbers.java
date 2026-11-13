package org.example.domain.numberreceiver;

import jakarta.validation.constraints.NotNull;
import lombok.Builder;

import java.util.List;

@Builder
public record PlayerNumbers(
        List<@NotNull Integer> mainNumbers,
        List<@NotNull Integer> euroNumbers
) {
}
