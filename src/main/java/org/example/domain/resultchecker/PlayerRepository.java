package org.example.domain.resultchecker;

import org.springframework.data.mongodb.repository.MongoRepository;

import java.time.LocalDateTime;

public interface PlayerRepository extends MongoRepository<LotteryResult, String> {
    boolean existsByDrawDate(LocalDateTime drawDate);
}
