package org.example.infrastructure.numberreceiver.controller;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;
import java.util.Set;

public record InputNumbersRequestDto(

        @NotNull(message = "{mainNumbers.not.null}")
        @Size(min = 1, message = "mainNumbers must not be empty")
        List<@NotNull Integer> mainNumbers,

        @NotNull(message = "{euroNumbers.not.null}")
        @Size(min = 1, message = "euroNumbers must not be empty")
        List<@NotNull Integer> euroNumbers
        )



{
}
