package org.example.domain.resultchecker;

import lombok.AllArgsConstructor;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@AllArgsConstructor
 class WinnerRetriever {
    private final static int CORRECT_NUMBERS_WHEN_PLAYER_WON = 3;

    List<LotteryResult> retrieveAllWinners(List<Ticket> allTicketsByDate, Set<Integer> winningNumbers) {
        return allTicketsByDate.stream().map(ticket -> {
            Set<Integer> correctNumbers = checkCorrectNumbers(winningNumbers, ticket);
            return LotteryResult.builder()
                    .hash(ticket.hash())
                    .numbers(ticket.numbersFromUser())
                    .correctNumbers(correctNumbers)
                    .drawDate(ticket.drawDate())
                    .isWinner(isWinner(correctNumbers))
                    .build();
        })
                .toList();
    }

    private Set<Integer> checkCorrectNumbers(Set<Integer> winningNumbers, Ticket ticket) {
        return ticket.numbersFromUser().stream()
                .filter(number -> winningNumbers.contains(number))
                .collect(Collectors.toSet());
    }
    private boolean isWinner (Set<Integer> correctNumbers) {
        return correctNumbers.size() >= CORRECT_NUMBERS_WHEN_PLAYER_WON;
    }


}
