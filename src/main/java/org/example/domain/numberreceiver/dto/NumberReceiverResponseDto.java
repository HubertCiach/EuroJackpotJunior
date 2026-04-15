package org.example.domain.numberreceiver.dto;

import lombok.Builder;

@Builder
public record NumberReceiverResponseDto(
        String message,
        TicketDto ticketDto) {
}
