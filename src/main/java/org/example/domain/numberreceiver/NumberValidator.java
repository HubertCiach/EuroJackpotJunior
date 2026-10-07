package org.example.domain.numberreceiver;

import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.stream.Collectors;

class NumberValidator {

    private static final int MAIN_NUMBERS_COUNT = 5;
    private static final int EURO_NUMBERS_COUNT = 2;
    private static final int MAIN_NUMBER_MIN = 1;
    private static final int EURO_NUMBER_MIN = 1;
    private static final int MAIN_NUMBER_MAX = 50;
    private static final int EURO_NUMBER_MAX = 10;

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
                .collect(Collectors.joining(", "));
    }

    private boolean isMainNumbersSizeEqualFive(List<Integer> mainNumbersFromUser) {
        return mainNumbersFromUser.size() == MAIN_NUMBERS_COUNT;
    }
    private boolean isEuroNumbersSizeEqualTwo(List<Integer> euroNumbersFromUser) {
        return euroNumbersFromUser.size() == EURO_NUMBERS_COUNT;
    }

    boolean areAllMainNumbersInRange(List<Integer> mainNumbersFromUser) {
        return mainNumbersFromUser.stream()
                .allMatch(number -> number >= MAIN_NUMBER_MIN && number <= MAIN_NUMBER_MAX);
    }
    boolean areAllEuroNumbersInRange(List<Integer> euroNumbersFromUser) {
        return euroNumbersFromUser.stream()
                .allMatch(number -> number >= EURO_NUMBER_MIN && number <= EURO_NUMBER_MAX);
    }

    boolean hasDuplicates(List<Integer> numbers) {
        return new HashSet<>(numbers).size() != numbers.size();
    }
}
