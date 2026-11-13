package org.example.domain.resultchecker.Dto;

import lombok.Builder;

import java.util.List;

@Builder
public record PlayersDto(String message,
                         List<ResultDto> results) {
}
