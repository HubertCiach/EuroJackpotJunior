package org.example.domain.numbergenerator;

import org.example.domain.numbergenerator.dto.GeneratedNumbers;

import java.util.HashSet;
import java.util.Set;

public class NumberGeneratorTestImpl implements RandomNumberGenerable{

    private final GeneratedNumbers generatedNumbers;

    public NumberGeneratorTestImpl(GeneratedNumbers generatedNumbers) {
        this.generatedNumbers = generatedNumbers;
    }

    public NumberGeneratorTestImpl() {
        this.generatedNumbers = new GeneratedNumbers(
                new HashSet<>(Set.of(1,2,3,4,5)),
                new HashSet<>(Set.of(1,2))
        );
    }

    @Override
    public GeneratedNumbers generate() {
        return generatedNumbers;
    }
}
