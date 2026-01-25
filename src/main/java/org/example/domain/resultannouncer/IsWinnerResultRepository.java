package org.example.domain.resultannouncer;

import java.util.Optional;

public interface IsWinnerResultRepository {
    boolean existById(String hash);

    IsWinnerResult save(IsWinnerResult result);

    Optional<IsWinnerResult> findById(String hash);
}
