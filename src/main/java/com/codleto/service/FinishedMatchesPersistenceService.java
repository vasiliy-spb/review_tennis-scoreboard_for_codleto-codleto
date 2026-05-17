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

    // TODO: Нет интерфейса для этого класса. (см. файл "service.md" в этом же пакете)

    // FinishedMatchesPersistenceService делит ответственность по работе с завершёнными матчами с FinishedMatchesSearchService.
        // Будет уместно реализовать полную логику в одном сервисе.

    private final MatchRepository matchRepository;
    private final SessionFactory sessionFactory;

    public void save(MatchScore matchScore) {

        Transaction tx = null;

        try {

            tx = sessionFactory.getCurrentSession().beginTransaction();

            // Лучше создавать через конструктор с необходимыми параметрами, а конструктор без аргументов оставить только для фреймворка.
            Match match = new Match();

            match.setPlayer1(matchScore.getPlayer1());
            match.setPlayer2(matchScore.getPlayer2());
            match.setWinner(matchScore.getWinner());

            matchRepository.save(match);

            tx.commit();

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
