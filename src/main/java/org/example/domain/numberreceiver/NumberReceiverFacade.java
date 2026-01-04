package org.example.domain.numberreceiver;

import lombok.AllArgsConstructor;
import org.example.domain.numberreceiver.dto.InputNumberResultDto;
import org.example.domain.numberreceiver.dto.TicketDto;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import static org.example.domain.numberreceiver.ValidationResult.INPUT_SUCCESS;

/*
* Klient podaje 5 liczb z 50 i 2 z 12
* Nie mogą się powtarzać
* klient dostaje informację o dacie losowania
* klient dostaje numer id swoje kuponu
* */
@AllArgsConstructor
public class NumberReceiverFacade {

    private final NumberValidator validator;
    private final DrawDateGenerator drawDateGenerator;
    private final HashGenerable hashGenerator;
    private final TicketRepository ticketRepository;

    public InputNumberResultDto inputNumbers(Set<Integer> numbersFromUser) {
       List<ValidationResult> validationResultList = validator.validate(numbersFromUser);
        if (!validationResultList.isEmpty()) {
            String resultMessage = validator.createResultMessage();
            return new InputNumberResultDto(resultMessage, null);
        }
        LocalDateTime drawDate = drawDateGenerator.getNextDrawDate();
        String hash = hashGenerator.getHash();

        TicketDto generetedTicket = TicketDto
                .builder()
                .hash(hash)
                .numbersFromUser(numbersFromUser)
                .drawDate(drawDate)
                .build();

        Ticket savedTicket = Ticket
                .builder()
                .hash(generetedTicket.hash())
                .drawDate(generetedTicket.drawDate())
                .numbersFromUser(generetedTicket.numbersFromUser())
                .build();


        ticketRepository.save(savedTicket);
        return new InputNumberResultDto(INPUT_SUCCESS.info, generetedTicket);
    }

    public List<TicketDto> retrieveAllTicketsByNextDrawDate(LocalDateTime date) {
        LocalDateTime drawDate = drawDateGenerator.getNextDrawDate();
        if (date.isAfter(drawDate)) {
            return Collections.emptyList();
        }
        return ticketRepository.findAllTicketsByDrawDate(drawDate)
                .stream()
                .filter(ticket -> ticket.drawDate().isEqual(drawDate))
                .map(ticket -> TicketDto
                        .builder()
                        .hash(ticket.hash())
                        .drawDate(ticket.drawDate())
                        .numbersFromUser(ticket.numbersFromUser())
                        .build())
                .collect(Collectors.toList());
    }
    public LocalDateTime retrieveNextDrawDate() {
        return drawDateGenerator.getNextDrawDate();
    }



//    public List<TicketDto> userNumbers(LocalDateTime date) {
//        List<Ticket> allTicketsByDrawDate = repository.findAllTicketsByDrawDate(date);
//        return allTicketsByDrawDate
//                .stream()
//                .map(TicketMapper::mapFromTicket)
//                .toList();
//    }

    public TicketDto findByHash(String hash) {
        Ticket ticket = ticketRepository.findByHash(hash);
        return TicketDto
                .builder()
                .hash(ticket.hash())
                .numbersFromUser(ticket.numbersFromUser())
                .drawDate(ticket.drawDate())
                .build();
    }

}
