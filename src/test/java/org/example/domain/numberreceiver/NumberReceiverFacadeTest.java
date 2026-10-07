package org.example.domain.numberreceiver;

/*
 * Klient podaje 5 liczb z 50 i 2 z 12
 * Nie mogą się powtarzać
 * klient dostaje informację o dacie losowania
 * klient dostaje numer id swoje kuponu
 * */



import org.example.domain.numberreceiver.dto.NumberReceiverResponseDto;
import org.example.domain.numberreceiver.dto.TicketDto;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class NumberReceiverFacadeTest {

    private final TicketRepository ticketRepository = new TicketRepositoryTestImpl();
    Clock clock = Clock.systemUTC();

//    AdjustableClock clock = new AdjustableClock(LocalDateTime.of(2025, 12, 20, 12, 0, 0)
//            .toInstant(ZoneOffset.UTC), ZoneOffset.UTC);

    @Test
    public void should_return_success_when_user_give_5_main_numbers_in_range() {
//        given
        HashGenerable hashGenerator = new HashGeneratorTestImpl();
        NumberReceiverFacade numberReceiverFacade = new NumberReceiverConfiguration().numberReceiverFacade(hashGenerator, clock, ticketRepository);
        List<Integer> mainNumbersFromUser = List.of(1, 2, 3, 4, 5);
        List<Integer> euroNumbersFromUser = List.of(1, 2);
        PlayerNumbers playerNumbers = new PlayerNumbers(mainNumbersFromUser, euroNumbersFromUser);
        DrawDateGenerator drawDateGenerator = new DrawDateGenerator(clock);
        TicketDto expectedTicket = TicketDto.builder()
                .drawDate(drawDateGenerator.getNextDrawDate())
                .hash(hashGenerator.getHash())
                .mainNumbers(new HashSet<>(mainNumbersFromUser))
                .euroNumbers(new HashSet<>(euroNumbersFromUser))
                .build();

//        when
        NumberReceiverResponseDto result = numberReceiverFacade.inputNumbers(playerNumbers);
//        then
        NumberReceiverResponseDto expectedResult = new NumberReceiverResponseDto(ValidationResult.INPUT_SUCCESS.info, expectedTicket);
        assertThat(result).isEqualTo(expectedResult);
    }

    @Test
    public void should_return_success_when_user_give_2_euro_numbers_in_range() {
//        given
        HashGenerable hashGenerator = new HashGeneratorTestImpl();
        NumberReceiverFacade numberReceiverFacade = new NumberReceiverConfiguration().numberReceiverFacade(hashGenerator, clock, ticketRepository);
        List<Integer> mainNumbersFromUser = List.of(1, 2, 3, 4, 5);
        List<Integer> euroNumbersFromUser = List.of(1, 2);
        PlayerNumbers playerNumbers = new PlayerNumbers(mainNumbersFromUser, euroNumbersFromUser);
        DrawDateGenerator drawDateGenerator = new DrawDateGenerator(clock);
        TicketDto expectedTicket = TicketDto.builder()
                .drawDate(drawDateGenerator.getNextDrawDate())
                .hash(hashGenerator.getHash())
                .mainNumbers(new HashSet<>(mainNumbersFromUser))
                .euroNumbers(new HashSet<>(euroNumbersFromUser))
                .build();

//        when
        NumberReceiverResponseDto result = numberReceiverFacade.inputNumbers(playerNumbers);
//        then
        NumberReceiverResponseDto expectedResult = new NumberReceiverResponseDto(ValidationResult.INPUT_SUCCESS.info, expectedTicket);
        assertThat(result).isEqualTo(expectedResult);
    }

    @Test
    public void should_return_failed_when_user_give_less_than_5_main_numbers() {
//        given
        HashGenerable hashGenerator = new HashGeneratorTestImpl();
        NumberReceiverFacade numberReceiverFacade = new NumberReceiverConfiguration().numberReceiverFacade(hashGenerator, clock, ticketRepository);
        List<Integer> mainNumbersFromUser = List.of(1, 2, 3, 4);
        List<Integer> euroNumbersFromUser = List.of(1, 2);
        PlayerNumbers playerNumbers = new PlayerNumbers(mainNumbersFromUser, euroNumbersFromUser);
//        when
        NumberReceiverResponseDto result = numberReceiverFacade.inputNumbers(playerNumbers);
//        then
        NumberReceiverResponseDto expectedResult = new NumberReceiverResponseDto(ValidationResult.NOT_FIVE_NUMBERS_GIVEN.info, null);
        assertThat(result).isEqualTo(expectedResult);
    }

    @Test
    public void should_return_failed_when_user_give_less_than_2_euro_numbers() {
//        given
        HashGenerable hashGenerator = new HashGeneratorTestImpl();
        NumberReceiverFacade numberReceiverFacade = new NumberReceiverConfiguration().numberReceiverFacade(hashGenerator, clock, ticketRepository);
        List<Integer> mainNumbersFromUser = List.of(1, 2, 3, 4, 5);
        List<Integer> euroNumbersFromUser = List.of(1);
        PlayerNumbers playerNumbers = new PlayerNumbers(mainNumbersFromUser, euroNumbersFromUser);
//        when
        NumberReceiverResponseDto result = numberReceiverFacade.inputNumbers(playerNumbers);
//        then
        NumberReceiverResponseDto expectedResult = new NumberReceiverResponseDto(ValidationResult.NOT_TWO_NUMBERS_GIVEN.info, null);
        assertThat(result).isEqualTo(expectedResult);
    }

    @Test
    public void should_return_failed_when_user_give_more_than_5_main_numbers() {
//        given
        HashGenerable hashGenerator = new HashGeneratorTestImpl();
        NumberReceiverFacade numberReceiverFacade = new NumberReceiverConfiguration().numberReceiverFacade(hashGenerator, clock, ticketRepository);
        List<Integer> mainNumbersFromUser = List.of(1, 2, 3, 4, 5, 6);
        List<Integer> euroNumbersFromUser = List.of(1, 2);
        PlayerNumbers playerNumbers = new PlayerNumbers(mainNumbersFromUser, euroNumbersFromUser);
//        when
        NumberReceiverResponseDto result = numberReceiverFacade.inputNumbers(playerNumbers);
//        then
        NumberReceiverResponseDto expectedResult = new NumberReceiverResponseDto(ValidationResult.NOT_FIVE_NUMBERS_GIVEN.info, null);
        assertThat(result).isEqualTo(expectedResult);
    }

    @Test
    public void should_return_failed_when_user_give_more_than_2_euro_numbers() {
//        given
        HashGenerable hashGenerator = new HashGeneratorTestImpl();
        NumberReceiverFacade numberReceiverFacade = new NumberReceiverConfiguration().numberReceiverFacade(hashGenerator, clock, ticketRepository);
        List<Integer> mainNumbersFromUser = List.of(1, 2, 3, 4, 5);
        List<Integer> euroNumbersFromUser = List.of(1, 2, 3);
        PlayerNumbers playerNumbers = new PlayerNumbers(mainNumbersFromUser, euroNumbersFromUser);
//        when
        NumberReceiverResponseDto result = numberReceiverFacade.inputNumbers(playerNumbers);
//        then
        NumberReceiverResponseDto expectedResult = new NumberReceiverResponseDto(ValidationResult.NOT_TWO_NUMBERS_GIVEN.info, null);
        assertThat(result).isEqualTo(expectedResult);
    }

    @Test
    public void should_return_failed_when_user_give_main_number_out_of_range_of_1_to_50() {
//        given
        HashGenerable hashGenerator = new HashGeneratorTestImpl();
        NumberReceiverFacade numberReceiverFacade = new NumberReceiverConfiguration().numberReceiverFacade(hashGenerator, clock, ticketRepository);
        List<Integer> mainNumbersFromUser = List.of(1, 2, 3, 4, 60);
        List<Integer> euroNumbersFromUser = List.of(1, 2);
        PlayerNumbers playerNumbers = new PlayerNumbers(mainNumbersFromUser, euroNumbersFromUser);
//        when
        NumberReceiverResponseDto result = numberReceiverFacade.inputNumbers(playerNumbers);
//        then
        NumberReceiverResponseDto expectedResult = new NumberReceiverResponseDto(ValidationResult.MAIN_NUMBERS_NOT_IN_RANGE.info, null);
        assertThat(result).isEqualTo(expectedResult);
    }

    @Test
    public void should_return_failed_when_user_give_euro_number_out_of_range_of_1_to_10() {
//        given
        HashGenerable hashGenerator = new HashGeneratorTestImpl();
        NumberReceiverFacade numberReceiverFacade = new NumberReceiverConfiguration().numberReceiverFacade(hashGenerator, clock, ticketRepository);
        List<Integer> mainNumbersFromUser = List.of(1, 2, 3, 4, 5);
        List<Integer> euroNumbersFromUser = List.of(1, 21);
        PlayerNumbers playerNumbers = new PlayerNumbers(mainNumbersFromUser, euroNumbersFromUser);
//        when
        NumberReceiverResponseDto result = numberReceiverFacade.inputNumbers(playerNumbers);
//        then
        NumberReceiverResponseDto expectedResult = new NumberReceiverResponseDto(ValidationResult.EURO_NUMBERS_NOT_IN_RANGE.info, null);
        assertThat(result).isEqualTo(expectedResult);
    }

    @Test
    public void should_return_failed_when_user_give_main_number_with_duplicate() {
//        given
        HashGenerable hashGenerator = new HashGeneratorTestImpl();
        NumberReceiverFacade numberReceiverFacade = new NumberReceiverConfiguration().numberReceiverFacade(hashGenerator, clock, ticketRepository);
        List<Integer> mainNumbersFromUser = List.of(1, 2, 3, 4, 4);
        List<Integer> euroNumbersFromUser = List.of(1, 2);
        PlayerNumbers playerNumbers = new PlayerNumbers(mainNumbersFromUser, euroNumbersFromUser);
//        when
        NumberReceiverResponseDto result = numberReceiverFacade.inputNumbers(playerNumbers);
//        then
        NumberReceiverResponseDto expectedResult = new NumberReceiverResponseDto(ValidationResult.MAIN_NUMBERS_HAVE_DUPLICATE.info, null);
        assertThat(result).isEqualTo(expectedResult);
    }

    @Test
    public void should_return_failed_when_user_give_euro_number_with_duplicate() {
//        given
        HashGenerable hashGenerator = new HashGeneratorTestImpl();
        NumberReceiverFacade numberReceiverFacade = new NumberReceiverConfiguration().numberReceiverFacade(hashGenerator, clock, ticketRepository);
        List<Integer> mainNumbersFromUser = List.of(1, 2, 3, 4, 5);
        List<Integer> euroNumbersFromUser = List.of(1, 1);
        PlayerNumbers playerNumbers = new PlayerNumbers(mainNumbersFromUser, euroNumbersFromUser);
//        when
        NumberReceiverResponseDto result = numberReceiverFacade.inputNumbers(playerNumbers);
//        then
        NumberReceiverResponseDto expectedResult = new NumberReceiverResponseDto(ValidationResult.EURO_NUMBERS_HAVE_DUPLICATE.info, null);
        assertThat(result).isEqualTo(expectedResult);
    }

    @Test
    public void it_should_return_correct_hash() {
//        given
        HashGenerable hashGenerator = new HashGenerator();
        NumberReceiverFacade numberReceiverFacade = new NumberReceiverConfiguration().numberReceiverFacade(hashGenerator, clock, ticketRepository);
        List<Integer> mainNumbersFromUser = List.of(1, 2, 3, 4, 5);
        List<Integer> euroNumbersFromUser = List.of(1, 2);
        PlayerNumbers playerNumbers = new PlayerNumbers(mainNumbersFromUser, euroNumbersFromUser);
//    when
        String hash = numberReceiverFacade.inputNumbers(playerNumbers).ticketDto().hash();
//    then
        assertThat(hash).hasSize(36);
        assertThat(hash).isNotNull();

    }


    @Test
    public void it_should_return_correct_draw_date() {
//        given
        HashGenerable hashGenerator = new HashGeneratorTestImpl();
        Clock clock = Clock.fixed(LocalDateTime.of(2026, 1, 2, 10, 0, 0).toInstant(ZoneOffset.UTC), ZoneId.of("UTC"));
        NumberReceiverFacade numberReceiverFacade = new NumberReceiverConfiguration().numberReceiverFacade(hashGenerator, clock, ticketRepository);
        List<Integer> mainNumbersFromUser = List.of(1, 2, 3, 4, 5);
        List<Integer> euroNumbersFromUser = List.of(1, 2);
        PlayerNumbers playerNumbers = new PlayerNumbers(mainNumbersFromUser, euroNumbersFromUser);
//        when
        LocalDateTime nextDrawDate = numberReceiverFacade.inputNumbers(playerNumbers).ticketDto().drawDate();
//        then
        LocalDateTime expectedDateTime = LocalDateTime.of(2026, 1, 3, 12, 0, 0);
        assertThat(nextDrawDate).isEqualTo(expectedDateTime);
    }

    @Test
    public void it_should_return_next_Saturday_draw_date_when_date_is_Saturday_noon() {
//    given
        HashGenerable hashGenerator = new HashGeneratorTestImpl();
        Clock clock = Clock.fixed(LocalDateTime.of(2026, 1, 3, 12, 0, 0).toInstant(ZoneOffset.UTC), ZoneId.of("UTC"));
        NumberReceiverFacade numberReceiverFacade = new NumberReceiverConfiguration().numberReceiverFacade(hashGenerator, clock, ticketRepository);
        List<Integer> mainNumbersFromUser = List.of(1, 2, 3, 4, 5);
        List<Integer> euroNumbersFromUser = List.of(1, 2);
        PlayerNumbers playerNumbers = new PlayerNumbers(mainNumbersFromUser, euroNumbersFromUser);
//        when
        LocalDateTime nextDrawDate = numberReceiverFacade.inputNumbers(playerNumbers).ticketDto().drawDate();
//        then
        LocalDateTime expectedDrawDate = LocalDateTime.of(2026, 1, 10, 12, 0, 0);
        assertThat(nextDrawDate).isEqualTo(expectedDrawDate);
    }

    @Test
    public void it_should_return_next_Saturday_draw_date_when_date_is_Saturday_afternoon() {
        //    given
        HashGenerable hashGenerator = new HashGeneratorTestImpl();
        Clock clock = Clock.fixed(LocalDateTime.of(2026, 1, 3, 14, 0, 0).toInstant(ZoneOffset.UTC), ZoneId.of("UTC"));
        NumberReceiverFacade numberReceiverFacade = new NumberReceiverConfiguration().numberReceiverFacade(hashGenerator, clock, ticketRepository);
        List<Integer> mainNumbersFromUser = List.of(1, 2, 3, 4, 5);
        List<Integer> euroNumbersFromUser = List.of(1, 2);
        PlayerNumbers playerNumbers = new PlayerNumbers(mainNumbersFromUser, euroNumbersFromUser);
//        when
        LocalDateTime nextDrawDate = numberReceiverFacade.inputNumbers(playerNumbers).ticketDto().drawDate();
//        then
        LocalDateTime expectedDrawDate = LocalDateTime.of(2026, 1, 10, 12, 0, 0);
        assertThat(nextDrawDate).isEqualTo(expectedDrawDate);
    }

    @Test
    public void it_should_return_tickets_with_correct_draw_date() {
//        given
        HashGenerable hashGenerator = new HashGenerator();
        DrawDateGenerator drawDateGenerator = new DrawDateGenerator(clock);
        NumberReceiverFacade numberReceiverFacade = new NumberReceiverConfiguration().numberReceiverFacade(hashGenerator, clock, ticketRepository);
        List<Integer> mainNumbersFromUser1 = List.of(1, 2, 3, 4, 5);
        List<Integer> euroNumbersFromUser1 = List.of(1, 2);
        PlayerNumbers playerNumbers1 = new PlayerNumbers(mainNumbersFromUser1, euroNumbersFromUser1);
        numberReceiverFacade.inputNumbers(playerNumbers1);
        List<Integer> mainNumbersFromUser2 = List.of(1, 2, 3, 4, 5);
        List<Integer> euroNumbersFromUser2 = List.of(1, 3);
        PlayerNumbers playerNumbers2 = new PlayerNumbers(mainNumbersFromUser2, euroNumbersFromUser2);
        numberReceiverFacade.inputNumbers(playerNumbers2);

        //        when
        List<TicketDto> ticketDtos = numberReceiverFacade.retrieveAllTicketsByNextDrawDate();
//        then
        assertThat(ticketDtos).size().isEqualTo(2);
    }

    @Test
    public void it_should_return_empty_collections_if_there_are_no_tickets() {
//        given
        HashGenerable hashGenerator = new HashGenerator();
        DrawDateGenerator drawDateGenerator = new DrawDateGenerator(clock);
        NumberReceiverFacade numberReceiverFacade = new NumberReceiverConfiguration().numberReceiverFacade(hashGenerator, clock, ticketRepository);
//        when
        List<TicketDto> ticketDtos = numberReceiverFacade.retrieveAllTicketsByNextDrawDate();
//        then
        assertThat(ticketDtos).isEmpty();
    }


    @Test
    public void it_should_return_empty_collections_if_given_date_is_after_next_drawDate() {
//        given
        HashGenerable hashGenerator = new HashGeneratorTestImpl();
        NumberReceiverFacade numberReceiverFacade = new NumberReceiverConfiguration().numberReceiverFacade(hashGenerator, clock, ticketRepository);
        List<Integer> mainNumbersFromUser = List.of(1, 2, 3, 4, 5);
        List<Integer> euroNumbersFromUser = List.of(1, 2);
        PlayerNumbers playerNumbers = new PlayerNumbers(mainNumbersFromUser, euroNumbersFromUser);
//        when
        NumberReceiverResponseDto numberReceiverResponseDto = numberReceiverFacade.inputNumbers(playerNumbers);
        LocalDateTime drawDate = numberReceiverResponseDto.ticketDto().drawDate();
//        then
        List<TicketDto> ticketDtos = numberReceiverFacade.retrieveAllTicketsByDrawDate(drawDate.plusDays(1));
        assertThat(ticketDtos).isEmpty();


    }
}