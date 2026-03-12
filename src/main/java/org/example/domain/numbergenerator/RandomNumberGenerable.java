package org.example.domain.numbergenerator;

import org.example.domain.numbergenerator.Dto.SixRandomNumbersDto;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
public interface RandomNumberGenerable {
    SixRandomNumbersDto generateSixRandomNumbers(int count, int lowerBand, int upperBand);
}
