package org.example.domain.resultannouncer;

import lombok.AllArgsConstructor;
import org.example.domain.resultannouncer.Dto.ResultAnnouncerResponseDto;
import org.example.domain.resultannouncer.Dto.ResponseDto;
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

    public ResultAnnouncerResponseDto checkTicket(String hash) {
        if (isWinnerResultRepository.existsById(hash)){
            Optional<IsWinnerResult> isWinnerResultCashed = isWinnerResultRepository.findById(hash);
            if (isWinnerResultCashed.isPresent()) {
                return new ResultAnnouncerResponseDto(Mapper.mapToIsWinnerResultDto(isWinnerResultCashed.get()), CHECKED.info);
            }
        }
        ResultDto resultDto = resultCheckerFacade.findByHash(hash);
        if (resultDto == null) {
            return new ResultAnnouncerResponseDto(null, HASH_DOES_NOT_EXIST.info);
        }
        ResponseDto isWinnerResultDto = buildIsWinnerResultDto(resultDto);
        IsWinnerResult result = buildIsWinnerResult(isWinnerResultDto);
        isWinnerResultRepository.save(result);
        if (isWinnerResultRepository.existsById(hash) && !isAfterResultAnnouncementTime(resultDto)) {
            return new ResultAnnouncerResponseDto(isWinnerResultDto, WAIT.info);
        }

        if (resultCheckerFacade.findByHash(hash).isWinner()) {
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
        LocalDateTime announcementDateTime = LocalDateTime.of(resultDto.drawDate().toLocalDate(), RESULTS_ANNOUNCEMENT_TIME);
        return LocalDateTime.now(clock).isAfter(announcementDateTime);
    }
}
