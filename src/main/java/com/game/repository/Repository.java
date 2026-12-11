package com.game.repository;

import java.util.List;
import java.util.Optional;

public interface Repository<T> {

    List<T> findAll(int pageNumber, int pageSize);

    long getCount();

    T save(T entity);

    Optional<T> findById(long id);

    void delete(T entity);
}
