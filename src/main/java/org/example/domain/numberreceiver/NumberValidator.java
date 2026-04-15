package org.example.domain.numberreceiver;

import lombok.AllArgsConstructor;

import java.util.LinkedList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@AllArgsConstructor
class NumberValidator {

    private static final int THE_EXACT_NUMBER_OF_NUMBERS_GIVEN = 5;
    private static final int MINIMAL_NUMBER_FROM_USER = 1;
    private static final int MAXIMAL_NUMBER_FROM_USER = 50;

    List<ValidationResult> errors;

    public NumberValidator() {

    }

    List<ValidationResult> validate(Set<Integer> numbersFromUser) {
        errors = new LinkedList<>();
        if (!isNumbersSizeEqualFive(numbersFromUser)) {
            errors.add(ValidationResult.NOT_FIVE_NUMBERS_GIVEN);
        }

        if (!areAllNumbersInRange(numbersFromUser)) {
            errors.add(ValidationResult.NOT_IN_RANGE);
        }
        return errors;
    }

    String createResultMessage() {
        return this.errors.stream()
                .map(validationResult -> validationResult.info)
                .collect(Collectors.joining(","));
    }

    private boolean isNumbersSizeEqualFive(Set<Integer> numbersFromUser) {
        return numbersFromUser.size() == THE_EXACT_NUMBER_OF_NUMBERS_GIVEN;
    }

    boolean areAllNumbersInRange(Set<Integer> numbersFromUser) {
        return numbersFromUser.stream()
                .allMatch(number -> number >= MINIMAL_NUMBER_FROM_USER && number <= MAXIMAL_NUMBER_FROM_USER);
    }
}
