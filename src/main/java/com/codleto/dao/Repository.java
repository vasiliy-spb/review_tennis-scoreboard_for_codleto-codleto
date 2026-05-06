package com.codleto.dao;

import java.util.List;
import java.util.Optional;

public interface Repository <E, ID> {

    E save(E entity);

    Optional<E> findById(ID id);

    List<E> findAll();

    E update(E entity);

    void delete(E entity);
}
