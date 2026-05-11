package org.example.domain.resultchecker;

import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

@Document
public interface PlayerRepository extends MongoRepository<LotteryResult, String> {

//    Optional<LotteryResult> findById(String hash);
}
