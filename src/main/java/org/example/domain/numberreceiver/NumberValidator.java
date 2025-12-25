package org.example.domain.numberreceiver;

import lombok.AllArgsConstructor;

import java.util.Set;
@AllArgsConstructor
class NumberValidator {

    private static final int THE_EXACT_NUMBER_OF_NUMBERS_GIVEN = 5;
    private static final int MINIMAL_NUMBER_FROM_USER = 1;
    private static final int MAXIMAL_NUMBER_FROM_USER = 50;

    boolean areAllNumbersInRange(Set<Integer> numbersFromUser) {
        return numbersFromUser.stream()
                .filter(number -> number >= MINIMAL_NUMBER_FROM_USER)
                .filter(number -> number <= MAXIMAL_NUMBER_FROM_USER)
                .count() == THE_EXACT_NUMBER_OF_NUMBERS_GIVEN;
    }
}
