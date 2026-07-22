package org.example.domain.resultchecker;

import org.springframework.data.domain.Example;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.repository.query.FluentQuery;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.stream.StreamSupport;

public class PlayerRepositoryTestImpl implements PlayerRepository{

    private final Map<String, LotteryResult> playersList = new ConcurrentHashMap<>();

    @Override
    public List<LotteryResult> save(List<LotteryResult> players) {
        players.forEach(player -> playersList.put(player.hash(), player));
        return players;
    }

    @Override
    public Optional<LotteryResult> findById(String hash) {
        return Optional.ofNullable(playersList.get(hash));
    }

    @Override
    public Optional<LotteryResult> findByHash(String hash) {
        return Optional.ofNullable(playersList.get(hash));
    }

    @Override
    public boolean existsById(String s) {
        return false;
    }

    @Override
    public <S extends LotteryResult> S insert(S entity) {
        return null;
    }

    @Override
    public <S extends LotteryResult> List<S> insert(Iterable<S> entities) {
        return List.of();
    }

    @Override
    public <S extends LotteryResult> Optional<S> findOne(Example<S> example) {
        return Optional.empty();
    }

    @Override
    public <S extends LotteryResult> List<S> findAll(Example<S> example) {
        return List.of();
    }

    @Override
    public <S extends LotteryResult> List<S> findAll(Example<S> example, Sort sort) {
        return List.of();
    }

    @Override
    public <S extends LotteryResult> Page<S> findAll(Example<S> example, Pageable pageable) {
        return null;
    }

    @Override
    public <S extends LotteryResult> long count(Example<S> example) {
        return 0;
    }

    @Override
    public <S extends LotteryResult> boolean exists(Example<S> example) {
        return false;
    }

    @Override
    public <S extends LotteryResult, R> R findBy(Example<S> example, Function<FluentQuery.FetchableFluentQuery<S>, R> queryFunction) {
        return null;
    }

    @Override
    public <S extends LotteryResult> S save(S entity) {
        return null;
    }

    @Override
    public <S extends LotteryResult> List<S> saveAll(Iterable<S> entities) {
        List<S> saved = StreamSupport.stream(entities.spliterator(), false)
                .peek(entity -> playersList.put(entity.hash(), entity))
                .toList();
        return saved;
    }

    @Override
    public List<LotteryResult> findAll() {
        return List.of();
    }

    @Override
    public List<LotteryResult> findAllById(Iterable<String> strings) {
        return List.of();
    }

    @Override
    public long count() {
        return 0;
    }

    @Override
    public void deleteById(String s) {

    }

    @Override
    public void delete(LotteryResult entity) {

    }

    @Override
    public void deleteAllById(Iterable<? extends String> strings) {

    }

    @Override
    public void deleteAll(Iterable<? extends LotteryResult> entities) {

    }

    @Override
    public void deleteAll() {

    }

    @Override
    public List<LotteryResult> findAll(Sort sort) {
        return List.of();
    }

    @Override
    public Page<LotteryResult> findAll(Pageable pageable) {
        return null;
    }

}
