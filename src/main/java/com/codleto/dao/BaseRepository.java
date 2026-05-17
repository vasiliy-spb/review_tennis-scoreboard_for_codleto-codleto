package com.codleto.dao;

import com.codleto.entity.BaseEntity;
import lombok.AllArgsConstructor;
import org.hibernate.Session;
import org.hibernate.SessionFactory;

import java.util.List;
import java.util.Optional;

@AllArgsConstructor
public abstract class BaseRepository<E extends BaseEntity<ID>, ID> implements Repository<E, ID> {

    // Репозиторий матчей и репозиторий игроков используют методы с разными сигнатурами,
        // поэтому создать для них общий базовый класс элегантно невозможно.
        // Удачным решением было бы вместо этого сделать два интерфейса — отдельно для каждого репозитория.

    private final SessionFactory sessionFactory;
    private final Class<E> entityClass;

    protected Session getSession(){
        return sessionFactory.getCurrentSession();
    }

    // TODO: Тело метода стоит обернуть в try-catch и отлавливать HibernateException или PersistenceException.
        // Слой DAO должен перехватывать специфичные для технологии исключения (например, `HibernateException`)
        // и оборачивать их в свои, более общие исключения слоя доступа к данным (например, `DataBaseException`).
        // Это скрывает детали реализации от верхних слоёв и делает их независимыми от деталей реализации DAO.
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
