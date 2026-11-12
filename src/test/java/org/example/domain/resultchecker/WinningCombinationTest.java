package org.example.domain.resultchecker;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class WinningCombinationTest {

    @ParameterizedTest
    @CsvSource({
            "5, 2, FIVE_PLUS_TWO",
            "5, 1, FIVE_PLUS_ONE",
            "5, 0, FIVE_PLUS_ZERO",
            "4, 2, FOUR_PLUS_TWO",
            "4, 1, FOUR_PLUS_ONE",
            "4, 0, FOUR_PLUS_ZERO",
            "3, 2, THREE_PLUS_TWO",
            "3, 1, THREE_PLUS_ONE",
            "3, 0, THREE_PLUS_ZERO",
            "2, 2, TWO_PLUS_TWO",
            "2, 1, TWO_PLUS_ONE",
            "2, 0, TWO_PLUS_ZERO",
            "1, 2, ONE_PLUS_TWO",
            "1, 1, ONE_PLUS_ONE",
            "1, 0, ONE_PLUS_ZERO",
            "0, 2, ZERO_PLUS_TWO",
            "0, 1, ZERO_PLUS_ONE",
            "0, 0, ZERO_PLUS_ZERO"
    })
    void should_create_correct_combination_from_hit_counts(
            int mainHits,
            int euroHits,
            WinningCombination expected) {
        assertThat(WinningCombination.from(mainHits, euroHits)).isEqualTo(expected);
    }

    @Test
    public void should_throw_an_exception_for_invalid_hit_counts() {
        assertThatThrownBy(() -> WinningCombination.from(6, 3))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Invalid hit combination: 6+3");
    }

    @ParameterizedTest
    @CsvSource({
            "FIVE_PLUS_TWO, true",
            "FIVE_PLUS_ONE, true",
            "FIVE_PLUS_ZERO, true",
            "FOUR_PLUS_TWO, true",
            "FOUR_PLUS_ONE, true",
            "FOUR_PLUS_ZERO, true",
            "THREE_PLUS_TWO, true",
            "THREE_PLUS_ONE, true",
            "THREE_PLUS_ZERO, true",
            "TWO_PLUS_TWO, true",
            "TWO_PLUS_ONE, true",
            "TWO_PLUS_ZERO, false",
            "ONE_PLUS_TWO, true",
            "ONE_PLUS_ONE, false",
            "ONE_PLUS_ZERO, false",
            "ZERO_PLUS_TWO, false",
            "ZERO_PLUS_ONE, false",
            "ZERO_PLUS_ZERO, false"
    })
    void should_identify_winning_combinations(
            WinningCombination combination,
            boolean expected) {

        assertThat(combination.isWinningCombination())
                .isEqualTo(expected);
    }

    @ParameterizedTest
    @CsvSource({
            "6, 0",
            "0, 3",
            "-1, 0",
            "0, -1"
    })
    void should_throw_exception_for_invalid_hit_counts(
            int mainHits,
            int euroHits
    ) {
        assertThatThrownBy(
                () -> WinningCombination.from(mainHits, euroHits)
        )
                .isInstanceOf(IllegalArgumentException.class);
    }
}
