package org.jala.university.domain.repository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;
import org.jala.university.domain.entity.Card;
import org.springframework.context.annotation.Profile;
import org.springframework.data.domain.Example;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.repository.query.FluentQuery.FetchableFluentQuery;
import org.springframework.stereotype.Repository;

@Repository
@Profile("test")
public final class InMemoryCardRepository implements CardRepository {

    private final Map<UUID, Card> database = new HashMap<>();

    @Override
    public Card findByUserId(UUID userId) {
        return database.values().stream()
                .filter(card -> userId.equals(card.getUserId()))
                .findFirst()
                .orElse(null);
    }

    @Override
    public <S extends Card> S save(S entity) {
        if (entity.getId() == null) {
            entity.setId(UUID.randomUUID());
        }
        database.put(entity.getId(), entity);
        return entity;
    }

    @Override
    public void flush() {
    }

    @Override
    public <S extends Card> S saveAndFlush(S entity) {
        return save(entity);
    }

    @Override
    public <S extends Card> List<S> saveAllAndFlush(Iterable<S> entities) {
        List<S> result = new ArrayList<>();
        entities.forEach(entity -> result.add(save(entity)));
        return result;
    }

    @Override
    public void deleteAllInBatch(Iterable<Card> entities) {
        entities.forEach(entity -> database.remove(entity.getId()));
    }

    @Override
    public void deleteAllByIdInBatch(Iterable<UUID> ids) {
        ids.forEach(database::remove);
    }

    @Override
    public void deleteAllInBatch() {
        database.clear();
    }

    @Override
    public Card getOne(UUID id) {
        return findById(id).orElse(null);
    }

    @Override
    public Card getById(UUID id) {
        return findById(id).orElseThrow();
    }

    @Override
    public Card getReferenceById(UUID id) {
        return getById(id);
    }

    @Override
    public <S extends Card> List<S> findAll(Example<S> example) {
        return new ArrayList<>();
    }

    @Override
    public <S extends Card> List<S> findAll(Example<S> example, Sort sort) {
        return new ArrayList<>();
    }

    @Override
    public <S extends Card> List<S> saveAll(Iterable<S> entities) {
        List<S> result = new ArrayList<>();
        entities.forEach(entity -> result.add(save(entity)));
        return result;
    }

    @Override
    public Optional<Card> findById(UUID id) {
        return Optional.ofNullable(database.get(id));
    }

    @Override
    public boolean existsById(UUID id) {
        return database.containsKey(id);
    }

    @Override
    public List<Card> findAll() {
        return new ArrayList<>(database.values());
    }

    @Override
    public List<Card> findAllById(Iterable<UUID> ids) {
        List<Card> result = new ArrayList<>();
        ids.forEach(id -> findById(id).ifPresent(result::add));
        return result;
    }

    @Override
    public long count() {
        return database.size();
    }

    @Override
    public void deleteById(UUID id) {
        database.remove(id);
    }

    @Override
    public void delete(Card entity) {
        database.remove(entity.getId());
    }

    @Override
    public void deleteAllById(Iterable<? extends UUID> ids) {
        ids.forEach(database::remove);
    }

    @Override
    public void deleteAll(Iterable<? extends Card> entities) {
        entities.forEach(entity -> database.remove(entity.getId()));
    }

    @Override
    public void deleteAll() {
        database.clear();
    }

    @Override
    public List<Card> findAll(Sort sort) {
        return new ArrayList<>();
    }

    @Override
    public Page<Card> findAll(Pageable pageable) {
        return Page.empty();
    }

    @Override
    public <S extends Card> Optional<S> findOne(Example<S> example) {
        return Optional.empty();
    }

    @Override
    public <S extends Card> Page<S> findAll(Example<S> example, Pageable pageable) {
        return Page.empty();
    }

    @Override
    public <S extends Card> long count(Example<S> example) {
        return 0;
    }

    @Override
    public <S extends Card> boolean exists(Example<S> example) {
        return false;
    }

    @Override
    public <S extends Card, R> R findBy(
            Example<S> example,
            Function<FetchableFluentQuery<S>, R> queryFunction) {
        throw new UnsupportedOperationException(
                "QueryByExample not supported in in-memory repository");
    }
}
