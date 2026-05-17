package com.codleto.config;

import com.codleto.dao.MatchRepository;
import com.codleto.dao.PlayerRepository;

import com.codleto.service.*;
import com.codleto.util.HibernateUtil;
import lombok.Getter;
import org.hibernate.SessionFactory;

public final class ApplicationContext {

    // Все зависимости создаются и хранятся как конкретные классы (`NewMatchService`, `PlayerRepository`), а не как интерфейсы.
        // Это нарушение Принципа инверсии зависимостей (DIP).
        // Если будет нужно поменять реализацию, придётся изменять код `ApplicationContext`.
        // Если бы использовались интерфейсы, можно было бы просто подставить другую реализацию этого интерфейса в одном месте,
        // не затрагивая зависимые от него классы.

    private ApplicationContext() {}

    private static final SessionFactory sessionFactory = HibernateUtil.getSessionFactory();

    private static final PlayerRepository playerRepository = new PlayerRepository(sessionFactory);

    // Класс `OngoingMatchesService` тоже лучше создавать через `new OngoingMatchesService()`.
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