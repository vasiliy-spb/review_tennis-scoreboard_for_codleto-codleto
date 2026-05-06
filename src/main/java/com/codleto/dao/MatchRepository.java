package com.codleto.dao;

import com.codleto.entity.Match;
import org.hibernate.SessionFactory;

import java.util.List;

public class MatchRepository extends BaseRepository<Match, Long> {

    public MatchRepository(SessionFactory sessionFactory) {
        super(sessionFactory, Match.class);
    }

    public List<Match> findAll(int page, int pageSize) {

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