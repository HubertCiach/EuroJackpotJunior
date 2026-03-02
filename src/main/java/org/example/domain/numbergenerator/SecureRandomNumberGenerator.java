package org.example.domain.numbergenerator;

import org.example.domain.numbergenerator.Dto.SixRandomNumbersDto;

import java.security.SecureRandom;
import java.util.HashSet;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

public class SecureRandomNumberGenerator implements RandomNumberGenerable{

    private final int LOWER_BAND = 1;
    private final int UPPER_BAND = 50;

    public SixRandomNumbersDto generateSixRandomNumbers() {
        Set<Integer> winningNumbers = new HashSet<>();
        while (!isAmountOfNumbersEqualFive(winningNumbers)) {
            Random random = new SecureRandom();
            int number = random.nextInt((UPPER_BAND - LOWER_BAND) + 1);
            winningNumbers.add(number);
        }
        return SixRandomNumbersDto.builder()
                .numbers(winningNumbers)
                .build();
    }

    private boolean isAmountOfNumbersEqualFive(Set<Integer> numbers) {
        return numbers.size() == 5;
    }
}
