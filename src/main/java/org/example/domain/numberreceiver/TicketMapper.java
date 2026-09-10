package org.example.domain.numberreceiver;

import org.example.domain.numberreceiver.dto.TicketDto;

public class TicketMapper {
     static TicketDto mapFromTicket(Ticket ticket) {
        return TicketDto.builder()
                .mainNumbers(ticket.mainNumbers())
                .euroNumbers(ticket.euroNumbers())
                .hash(ticket.hash())
                .drawDate(ticket.drawDate())
                .build();
    }
    static Ticket mapFromTicketDto(TicketDto ticketDto) {
        return Ticket.builder()
                .hash(ticketDto.hash())
                .drawDate(ticketDto.drawDate())
                .mainNumbers(ticketDto.mainNumbers())
                .euroNumbers(ticketDto.euroNumbers())
                .build();
    }
}
