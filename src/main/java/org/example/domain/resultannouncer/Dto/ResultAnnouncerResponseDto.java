package org.example.domain.resultannouncer.Dto;

import java.io.Serializable;

public record ResultAnnouncerResponseDto(ResponseDto responseDto,
                                         String message) implements Serializable {
}
