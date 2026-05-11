package org.example.domain.resultannouncer;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface IsWinnerResultRepository extends MongoRepository<IsWinnerResult, String> {
}
