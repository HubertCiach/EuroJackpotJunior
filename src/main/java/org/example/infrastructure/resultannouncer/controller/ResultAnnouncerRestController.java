package org.example.infrastructure.resultannouncer.controller;

import lombok.AllArgsConstructor;
import org.example.domain.resultannouncer.Dto.ResultAnnouncerResponseDto;
import org.example.domain.resultannouncer.ResultAnnouncerFacade;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
@AllArgsConstructor
public class ResultAnnouncerRestController {

    ResultAnnouncerFacade resultAnnouncerFacade;

    @GetMapping("/results/{id}")
    public ResponseEntity<ResultAnnouncerResponseDto> checkResultsById(@PathVariable String id) {
        ResultAnnouncerResponseDto resultAnnouncerResponseDto = resultAnnouncerFacade.checkTicket(id);
        return ResponseEntity.ok(resultAnnouncerResponseDto);
    }


}
