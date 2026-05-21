package org.example.domain.resultchecker;

import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

@Document
public interface PlayerRepository extends MongoRepository<LotteryResult, String> {

    List<LotteryResult> save(List<LotteryResult> players);

    Optional<LotteryResult> findByHash(String hash);
}
