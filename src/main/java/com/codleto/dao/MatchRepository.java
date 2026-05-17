package com.codleto.dao;

import com.codleto.entity.Match;
import org.hibernate.SessionFactory;

import java.util.List;

public class MatchRepository extends BaseRepository<Match, Long> {

    // TODO: Тела методов стоит обернуть в try-catch и отлавливать HibernateException или PersistenceException.
        // Слой DAO должен перехватывать специфичные для технологии исключения (например, `HibernateException`)
        // и оборачивать их в свои, более общие исключения слоя доступа к данным (например, `DataBaseException`).
        // Это скрывает детали реализации от верхних слоёв и делает их независимыми от деталей реализации DAO.

    // Ключевые слова в тексте HQL-запросов (`from`, `where` и др.) написаны в нижнем регистре.
        // Хотя это и не влияет на работоспособность, написание ключевых слов SQL/HQL в верхнем регистре (`UPPERCASE`) является общепринятым стандартом.
        // Это значительно улучшает читаемость запросов, так как визуально отделяет синтаксические конструкции языка от имён сущностей и полей.

    // Текст HQL запроса удобнее читать, когда он логично разбит на строки, даже если он короткий.
        // Для визуального разделения запросов на строки лучше использовать текстовые блоки

    // Лучше вынести тексты HQL запросов в `private static final` константы и дать им понятные имена.

    // Название параметра "name" тоже лучше вынести в именованную константу

    // TODO: Проблема N+1 запросов в методе выборки матчей.
        //  Методы `findAll` и `findByName` выполняют HQL-запросы вида `"select m from Match ..."`.
        // Сущность `Match` имеет связи `@ManyToOne` с `Player`, поэтому при выполнении такого запроса
        // Hibernate сначала получит список матчей (1 запрос), а затем он будет выполнять по 2 дополнительных `SELECT` запроса
        // для каждого матча, чтобы получить связанных с ним игроков. Если на странице 10 матчей,
        // это приведёт к 21 запросу (если все игроки будут разные) вместо одного.

    // Для выполнения регистронезависимого поиска по имени можно использовать возможности базы данных — в H2 есть ключевое слово `ILIKE`.

    public MatchRepository(SessionFactory sessionFactory) {
        super(sessionFactory, Match.class);
    }

    public List<Match> findAll(int page, int pageSize) {

        // Репозиторий должен заниматься доступом к данным, а не бизнес-логикой или расчётами.
            // Вычисление `offset` — это задача сервисного слоя. Репозиторий должен принимать на вход готовые `offset` и `limit`.
        int offset = (page - 1) * pageSize;

        return getSession()
                .createQuery("select m from Match m order by m.id desc", Match.class)
                .setFirstResult(offset)
                .setMaxResults(pageSize)
                .getResultList();
    }

    public Long countAll() {
        return getSession()
                .createQuery("select count(m) from Match m", Long.class)
                .getSingleResult();
    }

    public List<Match> findByName(String name, int page, int pageSize) {

        // Репозиторий должен заниматься доступом к данным, а не бизнес-логикой или расчётами.
            // Вычисление `offset` — это задача сервисного слоя. Репозиторий должен принимать на вход готовые `offset` и `limit`.
        int offset = (page - 1) * pageSize;

        return getSession()
                .createQuery("""
                        select m from Match m
                        where lower(m.player1.name) like lower(:name)
                           or lower(m.player2.name) like lower(:name)
                           order by m.id desc
                        """, Match.class)
                .setParameter("name", "%" + name + "%")
                .setFirstResult(offset)
                .setMaxResults(pageSize)
                .getResultList();
    }

    public long countByPlayerName(String name) {
        return getSession()
                .createQuery("""
                        select count(m) from Match m
                        where lower(m.player1.name) like lower(:name)
                           or lower(m.player2.name) like lower(:name)
                        """, Long.class)
                .setParameter("name", "%" + name + "%")
                .getSingleResult();
    }

 }