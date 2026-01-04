package org.example.domain.numberreceiver;

import org.example.domain.numberreceiver.dto.TicketDto;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

public interface TicketRepository {

    Collection<Ticket> findAllTicketsByDrawDate(LocalDateTime drawDate);

    Ticket save(Ticket savedTicket);

    Ticket findByHash(String hash);
}
