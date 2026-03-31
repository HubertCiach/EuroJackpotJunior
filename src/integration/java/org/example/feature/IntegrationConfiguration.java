package org.example.feature;

import org.example.domain.AdjustableClock;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;

@Configuration
public class IntegrationConfiguration {

    @Bean
    @Primary
    @Profile("integration")
    AdjustableClock clock() {
        return AdjustableClock.ofLocalDateAndLocalTime(LocalDate.of(2022, 11, 19), LocalTime.of(10, 0), ZoneId.of("UTC"));
    }
}
