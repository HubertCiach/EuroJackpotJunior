package org.example.domain.numbergenerator;

import org.example.domain.numbergenerator.Dto.WinningNumbersDto;

import java.util.HashSet;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

public class NumberGenerator implements RandomNumberGenerable{

    private final int LOWER_BAND = 1;
    private final int UPPER_BAND = 51;

    public Set<Integer> generateWinningNumbers() {
        Set<Integer> winningNumbers = new HashSet<>();
        while (!isAmountOfNumbersEqualFive(winningNumbers)) {
            winningNumbers.add(generateNumber());
        }
        return winningNumbers;
    }

    private Integer generateNumber() {
        return ThreadLocalRandom.current().nextInt(LOWER_BAND, UPPER_BAND);
    }

    private boolean isAmountOfNumbersEqualFive(Set<Integer> numbers) {
        return numbers.size() == 5;
    }
}
