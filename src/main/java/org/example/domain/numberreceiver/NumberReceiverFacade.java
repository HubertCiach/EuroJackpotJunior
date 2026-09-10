package org.example.domain.numberreceiver;

import lombok.AllArgsConstructor;
import org.example.domain.numberreceiver.dto.NumberReceiverResponseDto;
import org.example.domain.numberreceiver.dto.TicketDto;
import org.example.infrastructure.numberreceiver.controller.InputNumbersRequestDto;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.example.domain.numberreceiver.ValidationResult.INPUT_SUCCESS;

/*
* Klient podaje 5 liczb z 50 i 2 z 10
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

    public NumberReceiverResponseDto inputNumbers(PlayerNumbers numbersFromUser) {
       List<ValidationResult> validationResultList = validator.validate(numbersFromUser);
        if (!validationResultList.isEmpty()) {
            return new NumberReceiverResponseDto(validator.createResultMessage(validationResultList), null);
        }
        LocalDateTime drawDate = drawDateGenerator.getNextDrawDate();
        String hash = hashGenerator.getHash();

        TicketDto generatedTicket = TicketDto
                .builder()
                .hash(hash)
                .mainNumbers(new HashSet<>(numbersFromUser.mainNumbers()))
                .euroNumbers(new HashSet<>(numbersFromUser.euroNumbers()))
                .drawDate(drawDate)
                .build();

        Ticket savedTicket = TicketMapper.mapFromTicketDto(generatedTicket);

        ticketRepository.save(savedTicket);
        return new NumberReceiverResponseDto(INPUT_SUCCESS.info, generatedTicket);
    }

    public List<TicketDto> retrieveAllTicketsByNextDrawDate() {
        LocalDateTime nextDrawDate = drawDateGenerator.getNextDrawDate();
        return retrieveAllTicketsByDrawDate(nextDrawDate);
    }

    public List<TicketDto> retrieveAllTicketsByDrawDate(LocalDateTime drawDate) {
        return ticketRepository.findAllTicketsByDrawDate(drawDate)
                .stream()
                .map(TicketMapper::mapFromTicket)
                .toList();
    }

    public LocalDateTime retrieveNextDrawDate() {
        return drawDateGenerator.getNextDrawDate();
    }

    public TicketDto findByHash(String hash) {
        return TicketMapper.mapFromTicket(ticketRepository.findByHash(hash));
    }

}
