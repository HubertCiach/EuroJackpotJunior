package org.example.domain.numberreceiver;

import org.springframework.stereotype.Component;

import java.time.*;
import java.time.temporal.TemporalAdjuster;
import java.time.temporal.TemporalAdjusters;

@Component
public class DrawDateGenerator {

    private static final LocalTime DRAW_TIME = LocalTime.of(12,0,0);
    private static final TemporalAdjuster NEXT_DRAW_DATE = TemporalAdjusters.next(DayOfWeek.SATURDAY);
    private final Clock clock;

    public DrawDateGenerator(Clock clock) {
        this.clock = clock;
    }

    public LocalDateTime getNextDrawDate() {
        LocalDateTime now = LocalDateTime.now(clock);
        LocalDateTime todayAtDrawTime = LocalDateTime.of(now.toLocalDate(), DRAW_TIME);
        if (now.getDayOfWeek() == DayOfWeek.SATURDAY && now.isBefore(todayAtDrawTime)) {
            return todayAtDrawTime;
        }
        LocalDate nextSaturday = now.toLocalDate().with(TemporalAdjusters.next(DayOfWeek.SATURDAY));
        return LocalDateTime.of(nextSaturday, DRAW_TIME);
    }

    public LocalDateTime getPreviousDrawDate() {
        LocalDateTime now = LocalDateTime.now(clock);
        LocalDate todayAtDrawDate = now.toLocalDate();

        if (now.getDayOfWeek() == DayOfWeek.SATURDAY && !now.toLocalTime().isBefore(DRAW_TIME)) {
            return LocalDateTime.of(todayAtDrawDate, DRAW_TIME);
        }
        LocalDate previousSaturday = todayAtDrawDate.with(TemporalAdjusters.previous(DayOfWeek.SATURDAY));
        return LocalDateTime.of(previousSaturday, DRAW_TIME);
    }

}
