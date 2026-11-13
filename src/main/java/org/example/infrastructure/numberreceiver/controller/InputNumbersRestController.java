package org.example.infrastructure.numberreceiver.controller;

import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.example.domain.numberreceiver.NumberReceiverFacade;
import org.example.domain.numberreceiver.PlayerNumbers;
import org.example.domain.numberreceiver.dto.NumberReceiverResponseDto;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;


@RestController
@AllArgsConstructor
public class InputNumbersRestController {

    private final NumberReceiverFacade numberReceiverFacade;

    @PostMapping("/inputNumbers")
    public ResponseEntity<NumberReceiverResponseDto> inputNumbers(@RequestBody @Valid InputNumbersRequestDto requestDto) {
        PlayerNumbers playerNumbers = PlayerNumbers.builder()
                .mainNumbers(requestDto.mainNumbers())
                .euroNumbers(requestDto.euroNumbers())
                .build();
        NumberReceiverResponseDto numberReceiverResponseDto = numberReceiverFacade.inputNumbers(playerNumbers);
        return ResponseEntity.ok(numberReceiverResponseDto);
    }
}
