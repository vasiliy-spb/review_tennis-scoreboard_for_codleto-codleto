package com.codleto.service;

import com.codleto.dao.MatchRepository;
import com.codleto.entity.Match;
import com.codleto.exсeption.InternalServerException;
import com.codleto.model.MatchScore;
import lombok.RequiredArgsConstructor;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

@RequiredArgsConstructor
public class FinishedMatchesPersistenceService {

    private final MatchRepository matchRepository;
    private final SessionFactory sessionFactory;

    public void save(MatchScore matchScore) {

        Transaction tx = null;

        try {

            tx = sessionFactory.getCurrentSession().beginTransaction();

            Match match = new Match();

            match.setPlayer1(matchScore.getPlayer1());
            match.setPlayer2(matchScore.getPlayer2());
            match.setWinner(matchScore.getWinner());

            matchRepository.save(match);

            tx.commit();

        } catch (Exception e) {
            if (tx != null && tx.isActive()) {
                tx.rollback();
            }
            throw new InternalServerException("Ошибка при работе с базой данных", e);
        }
    }
}
