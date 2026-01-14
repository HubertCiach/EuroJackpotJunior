package org.example.domain.resultchecker.Dto;

import java.time.LocalDateTime;
import java.util.Set;

public record PlayerDto(String message,
                        Set<ResultDto> results) {
}
