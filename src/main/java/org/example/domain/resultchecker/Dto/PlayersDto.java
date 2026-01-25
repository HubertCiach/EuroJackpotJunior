package org.example.domain.resultchecker.Dto;

import lombok.Builder;

import java.util.List;
import java.util.Set;

@Builder
public record PlayersDto(String message,
                         List<ResultDto> results) {
}
