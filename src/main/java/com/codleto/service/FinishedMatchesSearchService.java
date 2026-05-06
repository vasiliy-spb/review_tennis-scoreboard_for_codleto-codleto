package com.codleto.service;

import com.codleto.dao.MatchRepository;
import com.codleto.entity.Match;
import com.codleto.exсeption.InternalServerException;
import com.codleto.model.MatchesPage;
import lombok.RequiredArgsConstructor;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

import java.util.List;

@RequiredArgsConstructor
public class FinishedMatchesSearchService {

    public static final int PAGE_SIZE = 5;

    private final MatchRepository matchRepository;
    private final SessionFactory sessionFactory;


    public MatchesPage findMatches(int page, String filterByName) {

        Transaction tx = null;

        try {
            tx = sessionFactory.getCurrentSession().beginTransaction();

            List<Match> matches;
            Long totalMatches;

            if (filterByName == null || filterByName.isBlank()) {
                matches = matchRepository.findAll(page, PAGE_SIZE);
                totalMatches = matchRepository.countAll();
            } else {
                String filter = filterByName.trim();
                matches = matchRepository.findByName(filter, page, PAGE_SIZE);
                totalMatches = matchRepository.countByPlayerName(filter);
            }

            int totalPages = (int) Math.ceil((double) totalMatches / PAGE_SIZE);

            tx.commit();

            return new MatchesPage(matches, page, totalPages, filterByName);

        } catch (Exception e) {
            if (tx != null && tx.isActive()) {
                tx.rollback();
            }
            throw new InternalServerException("Ошибка при работе с базой данных", e);
        }
    }
}
