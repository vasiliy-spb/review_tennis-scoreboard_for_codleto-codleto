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

    // TODO: Нет интерфейса для этого класса. (см. файл "service.md" в этом же пакете)

    // FinishedMatchesPersistenceService делит ответственность по работе с завершёнными матчами с FinishedMatchesSearchService.
        // Будет уместно реализовать полную логику в одном сервисе.

    // Размер страницы по умолчанию более уместно хранить в сервлете, так как в идеале он должен приходить с фронтенда.
        // А сервис должен принимать это значение в качестве аргумента в методы.
    public static final int PAGE_SIZE = 5;

    private final MatchRepository matchRepository;
    private final SessionFactory sessionFactory;


    // Значение offset было бы уместно вычислять в этом сервисе и передавать в метод репозитория.
    public MatchesPage findMatches(int page, String filterByName) {

        Transaction tx = null;

        try {
            tx = sessionFactory.getCurrentSession().beginTransaction();

            List<Match> matches;

            // Можно использовать примитивный тип — long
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

                // Если во время отката транзакции произойдёт ещё одно исключение (например, из-за проблем с сетевым соединением с БД),
                    // это новое исключение "замаскирует" исходную ошибку, которая инициировала откат.
                    // В логах останется только ошибка отката, и разработчик не сможет узнать,
                    // что послужило первопричиной сбоя. Это сильно усложняет отладку.
                    //
                    // Стоит обернуть `transaction.rollback()` в собственный блок `try-catch` и, в случае ошибки,
                    // добавить новое исключение к исходному с помощью `originalException.addSuppressed(rollbackException)`.
                    // Пример безопасного отката показан в методе 'safeRollback'.
                tx.rollback();
            }

            // Текст сообщения в исключениях принято писать на английском языке.
            throw new InternalServerException("Ошибка при работе с базой данных", e);
        }
    }

    private void safeRollback(Transaction transaction, Exception originalException) {
        if (transaction != null && transaction.isActive()) {
            try {
                transaction.rollback();
            } catch (Exception rollbackException) {
                originalException.addSuppressed(rollbackException);
            }
        }
    }
}
