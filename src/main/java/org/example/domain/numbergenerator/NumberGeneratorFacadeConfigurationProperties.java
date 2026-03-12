package org.example.domain.numbergenerator;

import lombok.Builder;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "eurojackpot.number-generator.facade")
@Builder
public record NumberGeneratorFacadeConfigurationProperties(int count, int lowerBand, int upperBand) {
}
