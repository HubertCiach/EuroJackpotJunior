package org.example.domain.resultchecker;

import org.springframework.data.mongodb.repository.MongoRepository;

public interface PlayerRepository extends MongoRepository<LotteryResult, String> {
}
