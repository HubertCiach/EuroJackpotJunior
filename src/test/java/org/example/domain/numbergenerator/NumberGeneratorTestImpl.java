package org.example.domain.numbergenerator;

import org.example.domain.numbergenerator.Dto.FiveRandomNumbersDto;

import java.util.Set;

public class NumberGeneratorTestImpl implements RandomNumberGenerable{

    private final Set<Integer> generatedNumbers;


    NumberGeneratorTestImpl() {
        generatedNumbers = Set.of(1, 2, 3, 4, 5);
    }

    public NumberGeneratorTestImpl(Set<Integer> generatedNumbers) {
        this.generatedNumbers = generatedNumbers;
    }


    @Override
    public FiveRandomNumbersDto generateFiveRandomNumbers(int count, int lowerBand, int upperBand) {
        return FiveRandomNumbersDto.builder()
                .numbers(generatedNumbers)
                .build();
    }
}
