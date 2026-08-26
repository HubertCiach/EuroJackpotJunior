package org.example.domain.resultannouncer;

import lombok.AllArgsConstructor;
import org.example.domain.resultannouncer.Dto.ResultAnnouncerResponseDto;
import org.example.domain.resultannouncer.Dto.ResponseDto;
import org.example.domain.resultchecker.Dto.ResultDto;
import org.example.domain.resultchecker.ResultCheckerFacade;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.example.domain.resultannouncer.isWinnerMessage.*;

@AllArgsConstructor
@Service
public class ResultAnnouncerFacade {
    private final ResultCheckerFacade resultCheckerFacade;
    private final IsWinnerResultRepository isWinnerResultRepository;
    private final Clock clock;

    @Cacheable(cacheNames = "euroJackpot")
    public ResultAnnouncerResponseDto checkTicket(String hash) {
        if (isWinnerResultRepository.existsById(hash)){
            Optional<IsWinnerResult> isWinnerResultCashed = isWinnerResultRepository.findById(hash);
            if (isWinnerResultCashed.isPresent()) {
                return new ResultAnnouncerResponseDto(Mapper.mapToIsWinnerResultDto(isWinnerResultCashed.get()), CHECKED.info);
            }
        }
        ResultDto resultDto = resultCheckerFacade.findByTicketId(hash);
        if (resultDto == null) {
            return new ResultAnnouncerResponseDto(null, HASH_DOES_NOT_EXIST.info);
        }
        ResponseDto isWinnerResultDto = buildIsWinnerResultDto(resultDto);
        IsWinnerResult result = buildIsWinnerResult(isWinnerResultDto);
        isWinnerResultRepository.save(result);
        if (isWinnerResultRepository.existsById(hash) && !isAfterResultAnnouncementTime(resultDto)) {
            return new ResultAnnouncerResponseDto(isWinnerResultDto, WAIT.info);
        }

        if (resultDto.isWinner()) {
            return new ResultAnnouncerResponseDto(isWinnerResultDto, WIN.info);
        }
        return new ResultAnnouncerResponseDto(isWinnerResultDto, LOSE.info);
    }



    private static ResponseDto buildIsWinnerResultDto(ResultDto byHash) {
        return ResponseDto.builder()
                .hash(byHash.hash())
                .numbersFromUser(byHash.numbers())
                .correctNumbers(byHash.correctNumbers())
                .drawDate(byHash.drawDate())
                .isWinner(byHash.isWinner())
                .build();
    }
    private static IsWinnerResult buildIsWinnerResult(ResponseDto isWinnerResultDto) {
        return IsWinnerResult.builder()
                .hash(isWinnerResultDto.hash())
                .numbersFromUser(isWinnerResultDto.numbersFromUser())
                .correctNumbers(isWinnerResultDto.correctNumbers())
                .drawDate(isWinnerResultDto.drawDate())
                .isWinner(isWinnerResultDto.isWinner())
                .build();
    }
    private boolean isAfterResultAnnouncementTime(ResultDto resultDto) {
        LocalDateTime announcementDateTime = resultDto.drawDate();
        return LocalDateTime.now(clock).isAfter(announcementDateTime);
    }
}
