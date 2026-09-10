package org.example.domain.numberreceiver;

import lombok.AllArgsConstructor;

import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@AllArgsConstructor
class NumberValidator {

    private static final int THE_EXACT_MAIN_NUMBER_OF_NUMBERS_GIVEN = 5;
    private static final int THE_EXACT_EURO_NUMBER_OF_NUMBERS_GIVEN = 2;
    private static final int MINIMAL_MAIN_NUMBER_FROM_USER = 1;
    private static final int MINIMAL_EURO_NUMBER_FROM_USER = 1;
    private static final int MAXIMAL_MAIN_NUMBER_FROM_USER = 50;
    private static final int MAXIMAL_EURO_NUMBER_FROM_USER = 10;

    List<ValidationResult> validate(PlayerNumbers numbers) {
        List<ValidationResult> errors = new LinkedList<>();
        if (!isMainNumbersSizeEqualFive(numbers.mainNumbers())) {
            errors.add(ValidationResult.NOT_FIVE_NUMBERS_GIVEN);
        }

        if (!areAllMainNumbersInRange(numbers.mainNumbers())) {
            errors.add(ValidationResult.MAIN_NUMBERS_NOT_IN_RANGE);
        }

        if (!isEuroNumbersSizeEqualTwo(numbers.euroNumbers())) {
            errors.add(ValidationResult.NOT_TWO_NUMBERS_GIVEN);
        }

        if (!areAllEuroNumbersInRange(numbers.euroNumbers())) {
            errors.add(ValidationResult.EURO_NUMBERS_NOT_IN_RANGE);
        }

        if (hasDuplicates(numbers.mainNumbers())) {
            errors.add(ValidationResult.MAIN_NUMBERS_HAVE_DUPLICATE);
        }

        if (hasDuplicates(numbers.euroNumbers())) {
            errors.add(ValidationResult.EURO_NUMBERS_HAVE_DUPLICATE);
        }
        return errors;
    }

    String createResultMessage(List<ValidationResult> errors) {
        return errors.stream()
                .map(validationResult -> validationResult.info)
                .collect(Collectors.joining(","));
    }

    private boolean isMainNumbersSizeEqualFive(List<Integer> mainNumbersFromUser) {
        return mainNumbersFromUser.size() == THE_EXACT_MAIN_NUMBER_OF_NUMBERS_GIVEN;
    }
    private boolean isEuroNumbersSizeEqualTwo(List<Integer> euroNumbersFromUser) {
        return euroNumbersFromUser.size() == THE_EXACT_EURO_NUMBER_OF_NUMBERS_GIVEN;
    }

    boolean areAllMainNumbersInRange(List<Integer> mainNumbersFromUser) {
        return mainNumbersFromUser.stream()
                .allMatch(number -> number >= MINIMAL_MAIN_NUMBER_FROM_USER && number <= MAXIMAL_MAIN_NUMBER_FROM_USER);
    }
    boolean areAllEuroNumbersInRange(List<Integer> mainNumbersFromUser) {
        return mainNumbersFromUser.stream()
                .allMatch(number -> number >= MINIMAL_EURO_NUMBER_FROM_USER && number <= MAXIMAL_EURO_NUMBER_FROM_USER);
    }

    boolean hasDuplicates(List<Integer> numbers) {
        return new HashSet<>(numbers).size() != numbers.size();
    }
}
