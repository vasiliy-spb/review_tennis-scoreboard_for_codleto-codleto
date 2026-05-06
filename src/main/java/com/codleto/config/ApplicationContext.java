package com.codleto.config;

import com.codleto.dao.MatchRepository;
import com.codleto.dao.PlayerRepository;
import codleto.service.*;

import com.codleto.service.*;
import com.codleto.util.HibernateUtil;
import lombok.Getter;
import org.hibernate.SessionFactory;

public final class ApplicationContext {

    private ApplicationContext() {}

    private static final SessionFactory sessionFactory = HibernateUtil.getSessionFactory();

    private static final PlayerRepository playerRepository = new PlayerRepository(sessionFactory);

    private static final OngoingMatchesService ongoingMatchesService = OngoingMatchesService.getInstance();

    private static final MatchRepository matchRepository = new MatchRepository(sessionFactory);

    @Getter
    private static final NewMatchService newMatchService = new NewMatchService(playerRepository,
            ongoingMatchesService, sessionFactory);

    @Getter
    private static final MatchScoreCalculationService matchScoreCalculationService =
            new MatchScoreCalculationService();

    @Getter
    private static final FinishedMatchesPersistenceService finishedMatchesPersistenceService =
            new FinishedMatchesPersistenceService(matchRepository, sessionFactory);

    @Getter
    private static final FinishedMatchesSearchService finishedMatchesSearchService =
            new FinishedMatchesSearchService(matchRepository, sessionFactory);
}