package org.example.domain.resultchecker;

import java.util.Set;

public record HitResult(
        Set<Integer> mainHits,
        Set<Integer> euroHits
) {
    public int mainHitCount() {
        return mainHits.size();
    }

    public int euroHitCount() {
        return euroHits.size();
    }
}
