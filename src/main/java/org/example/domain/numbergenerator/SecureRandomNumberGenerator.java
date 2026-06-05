package org.example.domain.numbergenerator;

import org.example.domain.numbergenerator.Dto.FiveRandomNumbersDto;

import java.security.SecureRandom;
import java.util.HashSet;
import java.util.Random;
import java.util.Set;

public class SecureRandomNumberGenerator {

    private final int LOWER_BAND = 1;
    private final int UPPER_BAND = 50;

    public FiveRandomNumbersDto generateSixRandomNumbers() {
        Set<Integer> winningNumbers = new HashSet<>();
        while (!isAmountOfNumbersEqualFive(winningNumbers)) {
            Random random = new SecureRandom();
            int number = random.nextInt((UPPER_BAND - LOWER_BAND) + 1);
            winningNumbers.add(number);
        }
        return FiveRandomNumbersDto.builder()
                .numbers(winningNumbers)
                .build();
    }

    private boolean isAmountOfNumbersEqualFive(Set<Integer> numbers) {
        return numbers.size() == 5;
    }
}
