package org.example.domain.resultchecker;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

public class WinnerRetrieverTest {

    private final WinnerRetriever winnerRetriever = new WinnerRetriever();

    @Test
    void should_return_main_and_euro_hit_numbers() {

        HitResult hitResult = winnerRetriever.retrieveHits(
                Set.of(1, 2, 3, 4, 5),
                Set.of(1, 2),
                Set.of(1, 2, 6, 7, 8),
                Set.of(2, 3)
        );

        assertThat(hitResult.mainHits())
                .containsExactlyInAnyOrder(1, 2);

        assertThat(hitResult.euroHits())
                .containsExactlyInAnyOrder(2);

        assertThat(hitResult.mainHitCount())
                .isEqualTo(2);

        assertThat(hitResult.euroHitCount())
                .isEqualTo(1);
    }

    @Test
    void should_return_empty_hits_when_ticket_has_no_matching_numbers() {

        HitResult result = winnerRetriever.retrieveHits(
                Set.of(1, 2, 3, 4, 5),
                Set.of(1, 2),
                Set.of(6, 7, 8, 9, 10),
                Set.of(3, 4)
        );

        assertThat(result.mainHits()).isEmpty();
        assertThat(result.euroHits()).isEmpty();

        assertThat(result.mainHitCount()).isZero();
        assertThat(result.euroHitCount()).isZero();
    }

    @Test
    void should_return_result_for_every_ticket() {

        LocalDateTime drawDate =
                LocalDateTime.of(2026, 1, 17, 12, 0);

        Ticket firstTicket = Ticket.builder()
                .hash("first")
                .drawDate(drawDate)
                .mainNumbers(Set.of(1, 2, 3, 4, 5))
                .euroNumbers(Set.of(1, 2))
                .build();

        Ticket secondTicket = Ticket.builder()
                .hash("second")
                .drawDate(drawDate)
                .mainNumbers(Set.of(1, 2, 10, 20, 30))
                .euroNumbers(Set.of(5, 6))
                .build();

        List<LotteryResult> results =
                winnerRetriever.retrieveAllResults(
                        List.of(firstTicket, secondTicket),
                        Set.of(1, 2, 3, 4, 5),
                        Set.of(1, 2)
                );

        assertThat(results)
                .hasSize(2);

        LotteryResult firstResult = results.get(0);

        assertThat(firstResult.hash())
                .isEqualTo("first");

        assertThat(firstResult.mainHits())
                .containsExactlyInAnyOrder(1, 2, 3, 4, 5);

        assertThat(firstResult.euroHits())
                .containsExactlyInAnyOrder(1, 2);

        assertThat(firstResult.winningCombination())
                .isEqualTo(WinningCombination.FIVE_PLUS_TWO);

        LotteryResult secondResult = results.get(1);

        assertThat(secondResult.hash())
                .isEqualTo("second");

        assertThat(secondResult.mainHits())
                .containsExactlyInAnyOrder(1, 2);

        assertThat(secondResult.euroHits())
                .isEmpty();

        assertThat(secondResult.winningCombination())
                .isEqualTo(WinningCombination.TWO_PLUS_ZERO);
    }

    @Test
    void should_return_empty_list_when_there_are_no_tickets() {
        List<LotteryResult> results = winnerRetriever.retrieveAllResults(
                List.of(),
                Set.of(1, 2, 3, 4, 5),
                Set.of(1, 2)
        );

        assertThat(results).isEmpty();
    }
}
