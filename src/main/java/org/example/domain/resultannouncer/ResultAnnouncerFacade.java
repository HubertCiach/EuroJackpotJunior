package org.example.domain.resultannouncer;

import lombok.AllArgsConstructor;
import org.example.domain.resultannouncer.Dto.ResultAnnouncerResponseDto;
import org.example.domain.resultannouncer.Dto.ResponseDto;
import org.example.domain.resultchecker.Dto.ResultDto;
import org.example.domain.resultchecker.PlayerResultNotFoundException;
import org.example.domain.resultchecker.ResultCheckerFacade;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.example.domain.resultannouncer.WinnerMessage.*;

@AllArgsConstructor
@Service
public class ResultAnnouncerFacade {
    private final ResultCheckerFacade resultCheckerFacade;
    private final IsWinnerResultRepository isWinnerResultRepository;
    private final Clock clock;

    @Cacheable(cacheNames = "euroJackpot")
    public ResultAnnouncerResponseDto checkTicket(String hash) {
        Optional<IsWinnerResult> cachedResult = isWinnerResultRepository.findById(hash);

        if (cachedResult.isPresent()) {
            return new ResultAnnouncerResponseDto(
                    Mapper.mapToResponseDto(cachedResult.get()),
                    CHECKED.info
            );
        }

            ResultDto resultDto = resultCheckerFacade.findByTicketId(hash);;

            ResponseDto responseDto = buildResponseDto(resultDto);

            if (!isAfterResultAnnouncementTime(resultDto)) {
                return new ResultAnnouncerResponseDto(responseDto, WAIT.info);
            }
            IsWinnerResult result = buildIsWinnerResult(responseDto);

            isWinnerResultRepository.save(result);

            if (resultDto.winningCombination().isWinningCombination()) {
                return new ResultAnnouncerResponseDto(responseDto, WIN.info);
            }
            return new ResultAnnouncerResponseDto(responseDto, LOSE.info);
    }

    private static ResponseDto buildResponseDto(ResultDto hash) {
        return ResponseDto.builder()
                .hash(hash.hash())
                .drawDate(hash.drawDate())
                .mainHits(hash.mainHits())
                .euroHits(hash.euroHits())
                .winningCombination(hash.winningCombination())
                .build();
    }
    private static IsWinnerResult buildIsWinnerResult(ResponseDto responseDto) {
        return IsWinnerResult.builder()
                .hash(responseDto.hash())
                .drawDate(responseDto.drawDate())
                .mainHits(responseDto.mainHits())
                .euroHits(responseDto.euroHits())
                .winningCombination(responseDto.winningCombination())
                .build();
    }
    private boolean isAfterResultAnnouncementTime(ResultDto resultDto) {
        LocalDateTime announcementDateTime = resultDto.drawDate();
        return LocalDateTime.now(clock).isAfter(announcementDateTime);
    }
}
