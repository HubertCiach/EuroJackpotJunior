package org.example.domain.resultannouncer;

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

public class IsWinnerResultRepositoryTestImpl implements IsWinnerResultRepository{

    private final Map<String, IsWinnerResult> isWinnerList = new ConcurrentHashMap<>();


    @Override
    public boolean existsById(String hash) {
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

    @Override
    public <S extends IsWinnerResult> S insert(S entity) {
        return null;
    }

    @Override
    public <S extends IsWinnerResult> List<S> insert(Iterable<S> entities) {
        return List.of();
    }

    @Override
    public <S extends IsWinnerResult> Optional<S> findOne(Example<S> example) {
        return Optional.empty();
    }

    @Override
    public <S extends IsWinnerResult> List<S> findAll(Example<S> example) {
        return List.of();
    }

    @Override
    public <S extends IsWinnerResult> List<S> findAll(Example<S> example, Sort sort) {
        return List.of();
    }

    @Override
    public <S extends IsWinnerResult> Page<S> findAll(Example<S> example, Pageable pageable) {
        return null;
    }

    @Override
    public <S extends IsWinnerResult> long count(Example<S> example) {
        return 0;
    }

    @Override
    public <S extends IsWinnerResult> boolean exists(Example<S> example) {
        return false;
    }

    @Override
    public <S extends IsWinnerResult, R> R findBy(Example<S> example, Function<FluentQuery.FetchableFluentQuery<S>, R> queryFunction) {
        return null;
    }

    @Override
    public <S extends IsWinnerResult> List<S> saveAll(Iterable<S> entities) {
        return List.of();
    }

    @Override
    public List<IsWinnerResult> findAll() {
        return List.of();
    }

    @Override
    public List<IsWinnerResult> findAllById(Iterable<String> strings) {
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
    public void delete(IsWinnerResult entity) {

    }

    @Override
    public void deleteAllById(Iterable<? extends String> strings) {

    }

    @Override
    public void deleteAll(Iterable<? extends IsWinnerResult> entities) {

    }

    @Override
    public void deleteAll() {

    }

    @Override
    public List<IsWinnerResult> findAll(Sort sort) {
        return List.of();
    }

    @Override
    public Page<IsWinnerResult> findAll(Pageable pageable) {
        return null;
    }
}
