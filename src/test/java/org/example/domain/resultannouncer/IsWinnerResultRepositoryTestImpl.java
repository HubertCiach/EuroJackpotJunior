package org.example.domain.resultannouncer;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class IsWinnerResultRepositoryTestImpl implements IsWinnerResultRepository{

    private final Map<String, IsWinnerResult> isWinnerList = new ConcurrentHashMap<>();


    @Override
    public boolean existById(String hash) {
        return isWinnerList.containsKey(hash);
    }

    @Override
    public IsWinnerResult save(IsWinnerResult result) {
        return isWinnerList.put(result.hash(), result);
    }

    @Override
    public Optional<IsWinnerResult> findById(String hash) {
        return Optional.ofNullable(isWinnerList.get(hash));
    }
}
