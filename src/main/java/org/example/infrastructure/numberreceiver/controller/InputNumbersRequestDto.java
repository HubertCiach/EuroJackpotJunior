package org.example.infrastructure.numberreceiver.controller;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;
import java.util.Set;

public record InputNumbersRequestDto(

        @NotNull(message = "{mainNumbers.not.null}")
        @NotEmpty(message = "{mainNumbers.not.empty}")
        List<@NotNull Integer> mainNumbers,

        @NotNull(message = "{euroNumbers.not.null}")
        @NotEmpty(message = "{euroNumbers.not.empty}")
        List<@NotNull Integer> euroNumbers
        )



{
}
