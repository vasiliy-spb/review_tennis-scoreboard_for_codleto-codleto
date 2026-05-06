package com.codleto.dao;

import com.codleto.entity.BaseEntity;
import lombok.AllArgsConstructor;
import org.hibernate.Session;
import org.hibernate.SessionFactory;

import java.util.List;
import java.util.Optional;

@AllArgsConstructor
public abstract class BaseRepository<E extends BaseEntity<ID>, ID> implements Repository<E, ID> {

    private final SessionFactory sessionFactory;
    private final Class<E> entityClass;

    protected Session getSession(){
        return sessionFactory.getCurrentSession();
    }

    @Override
    public E save(E entity) {
        getSession().persist(entity);
        return entity;
    }

    @Override
    public Optional<E> findById(ID id) {
        return Optional.ofNullable(getSession().find(entityClass, id));
    }

    @Override
    public List<E> findAll() {
        return getSession().createQuery("from " + entityClass.getSimpleName(), entityClass).getResultList();
    }

    @Override
    public E update(E entity) {
        return getSession().merge(entity);
    }

    @Override
    public void delete(E entity) {
        getSession().remove(entity);
    }
}
