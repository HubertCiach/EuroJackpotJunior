
package org.example.domain.numberreceiver;

import org.example.domain.numberreceiver.dto.NumberReceiverResponseDto;
import org.example.domain.numberreceiver.dto.TicketDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NumberReceiverFacadeTest {

    @Mock
    private TicketRepository ticketRepository;

    @Mock
    private HashGenerable hashGenerator;

    private NumberReceiverFacade facade;

    private final LocalDateTime expectedDrawDate =
            LocalDateTime.of(2026, 1, 3, 12, 0);

    private final String ticketHash = "ticket-hash-123";

    private final List<Integer> mainNumbers =
            List.of(1, 2, 3, 4, 5);

    private final List<Integer> euroNumbers =
            List.of(1, 2);

    @BeforeEach
    void setUp() {
        Clock clock = Clock.fixed(
                Instant.parse("2026-01-02T10:00:00Z"),
                ZoneId.of("UTC")
        );

        NumberValidator validator = new NumberValidator();
        DrawDateGenerator drawDateGenerator = new DrawDateGenerator(clock);

        facade = new NumberReceiverFacade(
                validator,
                drawDateGenerator,
                hashGenerator,
                ticketRepository
        );
    }

    @Test
    void shouldSaveTicketAndReturnSuccessForValidNumbers() {
        // given
        PlayerNumbers playerNumbers =
                new PlayerNumbers(mainNumbers, euroNumbers);

        when(hashGenerator.getHash()).thenReturn(ticketHash);
        when(ticketRepository.save(any(Ticket.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // when
        NumberReceiverResponseDto response =
                facade.inputNumbers(playerNumbers);

        // then
        assertThat(response.message()).isEqualTo(ValidationResult.INPUT_SUCCESS.info);
        assertThat(response.ticketDto()).isNotNull();
        assertThat(response.ticketDto().hash()).isEqualTo(ticketHash);
        assertThat(response.ticketDto().drawDate()).isEqualTo(expectedDrawDate);
        assertThat(response.ticketDto().mainNumbers()).isEqualTo(Set.copyOf(mainNumbers));
        assertThat(response.ticketDto().euroNumbers()).isEqualTo(Set.copyOf(euroNumbers));

        ArgumentCaptor<Ticket> ticketCaptor =
                ArgumentCaptor.forClass(Ticket.class);

        verify(ticketRepository).save(ticketCaptor.capture());

        Ticket savedTicket = ticketCaptor.getValue();

        assertThat(savedTicket.hash()).isEqualTo(ticketHash);
        assertThat(savedTicket.drawDate()).isEqualTo(expectedDrawDate);
        assertThat(savedTicket.mainNumbers()).isEqualTo(Set.copyOf(mainNumbers));
        assertThat(savedTicket.euroNumbers()).isEqualTo(Set.copyOf(euroNumbers));

        verify(hashGenerator).getHash();
    }

    @Test
    void shouldNotSaveTicketWhenMainNumbersCountIsInvalid() {
        // given
        PlayerNumbers playerNumbers =
                new PlayerNumbers(List.of(1, 2, 3, 4), euroNumbers);

        // when
        NumberReceiverResponseDto response =
                facade.inputNumbers(playerNumbers);

        // then
        assertThat(response.message())
                .contains(ValidationResult.NOT_FIVE_NUMBERS_GIVEN.info);
        assertThat(response.ticketDto()).isNull();

        verifyNoInteractions(ticketRepository, hashGenerator);
    }

    @Test
    void shouldNotSaveTicketWhenEuroNumbersCountIsInvalid() {
        // given
        PlayerNumbers playerNumbers =
                new PlayerNumbers(mainNumbers, List.of(1));

        // when
        NumberReceiverResponseDto response =
                facade.inputNumbers(playerNumbers);

        // then
        assertThat(response.message())
                .contains(ValidationResult.NOT_TWO_NUMBERS_GIVEN.info);
        assertThat(response.ticketDto()).isNull();

        verifyNoInteractions(ticketRepository, hashGenerator);
    }

    @Test
    void shouldNotSaveTicketWhenMainNumberIsOutOfRange() {
        // given
        PlayerNumbers playerNumbers =
                new PlayerNumbers(List.of(1, 2, 3, 4, 51), euroNumbers);

        // when
        NumberReceiverResponseDto response =
                facade.inputNumbers(playerNumbers);

        // then
        assertThat(response.message())
                .contains(ValidationResult.MAIN_NUMBERS_NOT_IN_RANGE.info);
        assertThat(response.ticketDto()).isNull();

        verifyNoInteractions(ticketRepository, hashGenerator);
    }

    @Test
    void shouldNotSaveTicketWhenEuroNumberIsOutOfRange() {
        // given
        PlayerNumbers playerNumbers =
                new PlayerNumbers(mainNumbers, List.of(1, 11));

        // when
        NumberReceiverResponseDto response =
                facade.inputNumbers(playerNumbers);

        // then
        assertThat(response.message())
                .contains(ValidationResult.EURO_NUMBERS_NOT_IN_RANGE.info);
        assertThat(response.ticketDto()).isNull();

        verifyNoInteractions(ticketRepository, hashGenerator);
    }

    @Test
    void shouldNotSaveTicketWhenMainNumbersContainDuplicates() {
        // given
        PlayerNumbers playerNumbers =
                new PlayerNumbers(List.of(1, 2, 3, 4, 4), euroNumbers);

        // when
        NumberReceiverResponseDto response =
                facade.inputNumbers(playerNumbers);

        // then
        assertThat(response.message())
                .contains(ValidationResult.MAIN_NUMBERS_HAVE_DUPLICATE.info);
        assertThat(response.ticketDto()).isNull();

        verifyNoInteractions(ticketRepository, hashGenerator);
    }

    @Test
    void shouldNotSaveTicketWhenEuroNumbersContainDuplicates() {
        // given
        PlayerNumbers playerNumbers =
                new PlayerNumbers(mainNumbers, List.of(1, 1));

        // when
        NumberReceiverResponseDto response =
                facade.inputNumbers(playerNumbers);

        // then
        assertThat(response.message())
                .contains(ValidationResult.EURO_NUMBERS_HAVE_DUPLICATE.info);
        assertThat(response.ticketDto()).isNull();

        verifyNoInteractions(ticketRepository, hashGenerator);
    }

    @Test
    void shouldReturnNextDrawDate() {
        // when
        LocalDateTime result = facade.retrieveNextDrawDate();

        // then
        assertThat(result).isEqualTo(expectedDrawDate);
    }

    @Test
    void shouldRetrieveAllTicketsForGivenDrawDate() {
        // given
        LocalDateTime drawDate =
                LocalDateTime.of(2026, 1, 3, 12, 0);

        Ticket ticket = Ticket.builder()
                .hash(ticketHash)
                .drawDate(drawDate)
                .mainNumbers(Set.copyOf(mainNumbers))
                .euroNumbers(Set.copyOf(euroNumbers))
                .build();

        when(ticketRepository.findAllTicketsByDrawDate(drawDate))
                .thenReturn(List.of(ticket));

        // when
        List<TicketDto> result =
                facade.retrieveAllTicketsByDrawDate(drawDate);

        // then
        assertThat(result).hasSize(1);
        assertThat(result.get(0).hash()).isEqualTo(ticketHash);
        assertThat(result.get(0).drawDate()).isEqualTo(drawDate);
        assertThat(result.get(0).mainNumbers()).isEqualTo(Set.copyOf(mainNumbers));
        assertThat(result.get(0).euroNumbers()).isEqualTo(Set.copyOf(euroNumbers));

        verify(ticketRepository).findAllTicketsByDrawDate(drawDate);
    }

    @Test
    void shouldReturnEmptyListWhenNoTicketsExistForGivenDrawDate() {
        // given
        LocalDateTime drawDate =
                LocalDateTime.of(2026, 1, 10, 12, 0);

        when(ticketRepository.findAllTicketsByDrawDate(drawDate))
                .thenReturn(List.of());

        // when
        List<TicketDto> result =
                facade.retrieveAllTicketsByDrawDate(drawDate);

        // then
        assertThat(result).isEmpty();

        verify(ticketRepository).findAllTicketsByDrawDate(drawDate);
    }

    @Test
    void shouldRetrieveTicketsForNextDrawDate() {
        // given
        Ticket ticket = Ticket.builder()
                .hash(ticketHash)
                .drawDate(expectedDrawDate)
                .mainNumbers(Set.copyOf(mainNumbers))
                .euroNumbers(Set.copyOf(euroNumbers))
                .build();

        when(ticketRepository.findAllTicketsByDrawDate(expectedDrawDate))
                .thenReturn(List.of(ticket));

        // when
        List<TicketDto> result =
                facade.retrieveAllTicketsByNextDrawDate();

        // then
        assertThat(result).hasSize(1);
        assertThat(result.get(0).drawDate()).isEqualTo(expectedDrawDate);

        verify(ticketRepository).findAllTicketsByDrawDate(expectedDrawDate);
    }

    @Test
    void shouldFindTicketByHash() {
        // given
        Ticket ticket = Ticket.builder()
                .hash(ticketHash)
                .drawDate(expectedDrawDate)
                .mainNumbers(Set.copyOf(mainNumbers))
                .euroNumbers(Set.copyOf(euroNumbers))
                .build();

        when(ticketRepository.findByHash(ticketHash))
                .thenReturn(Optional.of(ticket));

        // when
        TicketDto result = facade.findByHash(ticketHash);

        // then
        assertThat(result.hash()).isEqualTo(ticketHash);
        assertThat(result.drawDate()).isEqualTo(expectedDrawDate);
        assertThat(result.mainNumbers()).isEqualTo(Set.copyOf(mainNumbers));
        assertThat(result.euroNumbers()).isEqualTo(Set.copyOf(euroNumbers));

        verify(ticketRepository).findByHash(ticketHash);
    }

    @Test
    void shouldThrowExceptionWhenTicketHashDoesNotExist() {
        // given
        when(ticketRepository.findByHash(ticketHash))
                .thenReturn(Optional.empty());

        // when / then
        assertThatThrownBy(() -> facade.findByHash(ticketHash))
                .isInstanceOf(java.util.NoSuchElementException.class);

        verify(ticketRepository).findByHash(ticketHash);
    }
}