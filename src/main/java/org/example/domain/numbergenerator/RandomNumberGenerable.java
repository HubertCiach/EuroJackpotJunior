package org.example.domain.numbergenerator;

import org.example.domain.numbergenerator.Dto.FiveRandomNumbersDto;
import org.springframework.stereotype.Component;

@Component
public interface RandomNumberGenerable {
    FiveRandomNumbersDto generateFiveRandomNumbers(int count, int lowerBand, int upperBand);
}
