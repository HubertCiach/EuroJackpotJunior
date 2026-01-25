package org.example.domain.resultannouncer;

import lombok.AllArgsConstructor;
import org.example.domain.resultannouncer.Dto.IsWinnerResultAnnouncerDto;
import org.example.domain.resultannouncer.Dto.IsWinnerResultDto;
import org.example.domain.resultchecker.Dto.ResultDto;
import org.example.domain.resultchecker.ResultCheckerFacade;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Optional;

import static org.example.domain.resultannouncer.isWinnerMessage.*;

@AllArgsConstructor
public class ResultAnnouncerFacade {
    private final ResultCheckerFacade resultCheckerFacade;
    private final IsWinnerResultRepository isWinnerResultRepository;
    public static final LocalTime RESULTS_ANNOUNCEMENT_TIME = LocalTime.of(12, 0).plusMinutes(5);
    private final Clock clock;

    public IsWinnerResultAnnouncerDto checkTicket(String hash) {
        if (isWinnerResultRepository.existById(hash)){
            Optional<IsWinnerResult> isWinnerResultCashed = isWinnerResultRepository.findById(hash);
            if (isWinnerResultCashed.isPresent()) {
                return new IsWinnerResultAnnouncerDto(Mapper.mapToIsWinnerResultDto(isWinnerResultCashed.get()), CHECKED.info);
            }
        }
        ResultDto resultDto = resultCheckerFacade.findByHash(hash);
        if (resultDto == null) {
            return new IsWinnerResultAnnouncerDto(null, HASH_DOES_NOT_EXIST.info);
        }
        IsWinnerResultDto isWinnerResultDto = buildIsWinnerResultDto(resultDto);
        IsWinnerResult result = buildIsWinnerResult(isWinnerResultDto);
        isWinnerResultRepository.save(result);
        if (isWinnerResultRepository.existById(hash) && !isAfterResultAnnouncementTime(resultDto)) {
            return new IsWinnerResultAnnouncerDto(isWinnerResultDto, WAIT.info);
        }

        if (resultCheckerFacade.findByHash(hash).isWinner()) {
            return new IsWinnerResultAnnouncerDto(isWinnerResultDto, WIN.info);
        }
        return new IsWinnerResultAnnouncerDto(isWinnerResultDto, LOSE.info);
    }



    private static IsWinnerResultDto buildIsWinnerResultDto(ResultDto byHash) {
        return IsWinnerResultDto.builder()
                .hash(byHash.hash())
                .numbersFromUser(byHash.numbers())
                .correctNumbers(byHash.correctNumbers())
                .drawDate(byHash.drawDate())
                .isWinner(byHash.isWinner())
                .build();
    }
    private static IsWinnerResult buildIsWinnerResult(IsWinnerResultDto isWinnerResultDto) {
        return IsWinnerResult.builder()
                .hash(isWinnerResultDto.hash())
                .numbersFromUser(isWinnerResultDto.numbersFromUser())
                .correctNumbers(isWinnerResultDto.correctNumbers())
                .drawDate(isWinnerResultDto.drawDate())
                .isWinner(isWinnerResultDto.isWinner())
                .build();
    }
    private boolean isAfterResultAnnouncementTime(ResultDto resultDto) {
        LocalDateTime announcementDateTime = LocalDateTime.of(resultDto.drawDate().toLocalDate(), RESULTS_ANNOUNCEMENT_TIME);
        return LocalDateTime.now(clock).isAfter(announcementDateTime);
    }
}
