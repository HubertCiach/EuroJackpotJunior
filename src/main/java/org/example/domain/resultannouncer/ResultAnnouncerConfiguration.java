package org.example.domain.resultannouncer;

import org.example.domain.resultchecker.ResultCheckerFacade;

import java.time.Clock;

public class ResultAnnouncerConfiguration {
    ResultAnnouncerFacade createFotTest(ResultCheckerFacade resultCheckerFacade, IsWinnerResultRepository isWinnerResultRepository, Clock clock) {
        return new ResultAnnouncerFacade(resultCheckerFacade, isWinnerResultRepository, clock);
    }
}
