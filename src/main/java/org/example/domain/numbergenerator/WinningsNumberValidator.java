package org.example.domain.numbergenerator;

import org.example.domain.numbergenerator.dto.GeneratedNumbers;

import java.util.Set;

public class WinningsNumberValidator {
    private static final int MAIN_NUMBERS_MIN = 1;
    private static final int MAIN_NUMBERS_MAX = 50;
    private static final int EURO_NUMBERS_MIN = 1;
    private static final int EURO_NUMBERS_MAX = 10;

    public void validate(GeneratedNumbers generatedNumbers) {

        validateMainNumbers(generatedNumbers.mainNumbers());
        validateEuroNumbers(generatedNumbers.euroNumbers());
    }

    private void validateMainNumbers(Set<Integer> numbers) {
        if (numbers.size() != 5) {
            throw new IllegalStateException("There must be exactly 5 main numbers");
        }

        if (numbers.stream().anyMatch(number -> number < 1 || number > 50)) {
            throw new IllegalStateException("Main number out of range!");
        }
    }

    private void validateEuroNumbers(Set<Integer> numbers) {
        if (numbers.size() != 2) {
            throw new IllegalStateException("There must be exactly 2 euro numbers");
        }

        if (numbers.stream().anyMatch(number -> number < 1 || number > 10)) {
            throw new IllegalStateException("Euro number out of range!");
        }
    }
}
