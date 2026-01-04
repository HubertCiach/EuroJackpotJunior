package org.example.domain.numberreceiver;

import java.time.LocalDateTime;
import java.util.List;

public interface NumberReceiverRepository {
    Ticket save(Ticket ticket);

    Ticket findByHash(String hash);

    List<Ticket> findAllTicketsByDrawDate(LocalDateTime date);
}
