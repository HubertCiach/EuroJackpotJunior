package org.example.domain.resultchecker;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

 class WinnerRetriever {

    public HitResult retrieveHits( Set<Integer> playerMainNumbers, Set<Integer> playerEuroNumbers, Set<Integer> winningMainNumbers, Set<Integer> winningEuroNumbers) {
        Set<Integer> mainHits = playerMainNumbers.stream()
                .filter(winningMainNumbers::contains)
                .collect(Collectors.toSet());

        Set<Integer> euroHits = playerEuroNumbers.stream()
                .filter(winningEuroNumbers::contains)
                .collect(Collectors.toSet());

        return new HitResult(mainHits, euroHits);
    }

    List<LotteryResult> retrieveAllResults(List<Ticket> allTicketsByDate, Set<Integer> winningMainNumbers, Set<Integer> winningEuroNumbers) {
        return allTicketsByDate.stream()
                .map(ticket -> {
                    HitResult hits = retrieveHits(ticket.mainNumbers(), ticket.euroNumbers(), winningMainNumbers, winningEuroNumbers);
                    return LotteryResult.builder()
                            .hash(ticket.hash())
                            .drawDate(ticket.drawDate())
                            .mainHits(hits.mainHits())
                            .euroHits(hits.euroHits())
                            .winningCombination(WinningCombination.from(hits.mainHitCount(), hits.euroHitCount()))
                            .build();
                })
                .toList();
    }
}
