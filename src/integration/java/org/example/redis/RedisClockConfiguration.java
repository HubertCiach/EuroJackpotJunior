package org.example.redis;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;

import java.time.Clock;

@Configuration
@Profile("redis")
public class RedisClockConfiguration {

    @Bean
    @Primary
    Clock clock() {
        return Clock.systemUTC();
    }
}
