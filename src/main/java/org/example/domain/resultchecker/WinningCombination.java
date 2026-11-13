package org.example.domain.resultchecker;

import java.util.Arrays;

public enum WinningCombination {

    FIVE_PLUS_TWO(5, 2),
    FIVE_PLUS_ONE(5, 1),
    FIVE_PLUS_ZERO(5, 0),

    FOUR_PLUS_TWO(4, 2),
    FOUR_PLUS_ONE(4, 1),
    FOUR_PLUS_ZERO(4, 0),

    THREE_PLUS_TWO(3, 2),
    THREE_PLUS_ONE(3, 1),
    THREE_PLUS_ZERO(3, 0),

    TWO_PLUS_TWO(2, 2),
    TWO_PLUS_ONE(2, 1),
    TWO_PLUS_ZERO(2, 0),

    ONE_PLUS_TWO(1, 2),
    ONE_PLUS_ONE(1, 1),
    ONE_PLUS_ZERO(1, 0),

    ZERO_PLUS_TWO(0, 2),
    ZERO_PLUS_ONE(0, 1),
    ZERO_PLUS_ZERO(0, 0);

    private final int mainHits;
    private final int euroHits;

    WinningCombination(int mainHits, int euroHits) {
        this.mainHits = mainHits;
        this.euroHits = euroHits;
    }

    public boolean isWinningCombination() {
        return switch (this) {
            case FIVE_PLUS_TWO,
                 FIVE_PLUS_ONE,
                 FIVE_PLUS_ZERO,
                 FOUR_PLUS_TWO,
                 FOUR_PLUS_ONE,
                 FOUR_PLUS_ZERO,
                 THREE_PLUS_TWO,
                 THREE_PLUS_ONE,
                 THREE_PLUS_ZERO,
                 TWO_PLUS_TWO,
                 TWO_PLUS_ONE,
                 ONE_PLUS_TWO -> true;

            default -> false;
        };
    }

    public static WinningCombination from(int mainHits, int euroHits) {
        return Arrays.stream(values())
                .filter(combination -> combination.mainHits == mainHits && combination.euroHits == euroHits)
                .findFirst()
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Invalid hit combination: " + mainHits + "+" + euroHits
                        ));
    }
}
