package org.example.domain.numbergenerator;

import org.example.domain.numbergenerator.Dto.WinningNumbersDto;

import java.time.LocalDateTime;
import java.util.Optional;

public interface WinningNumbersRepository {
    Optional<WinningNumbers> findByDate(LocalDateTime date);

    void save(WinningNumbers winningNumbers);

    boolean existsByDate(LocalDateTime nextDrawDate);
}
