package org.example.domain.numbergenerator;

import java.util.Set;

public class WinningsNumberValidator {
    private static final int LOWER_BOUND = 0;
    private static final int UPPER_BOUND = 50;

    public void validate(Set<Integer> winningNumbers) {
        if (!areNumbersInRange(winningNumbers)) {
            throw new IllegalStateException("Number out of range!");
        }
    }

    private boolean areNumbersInRange(Set<Integer> winningNumbers) {
        return winningNumbers.stream()
                .allMatch(number -> number > LOWER_BOUND && number <= UPPER_BOUND);
    }

}
