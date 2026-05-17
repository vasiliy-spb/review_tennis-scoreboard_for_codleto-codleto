package com.codleto.service;

import com.codleto.dao.PlayerRepository;
import com.codleto.entity.Player;
import com.codleto.exсeption.BadRequestException;
import com.codleto.exсeption.InternalServerException;
import com.codleto.model.MatchScore;
import lombok.RequiredArgsConstructor;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

import java.util.Optional;
import java.util.UUID;

@RequiredArgsConstructor
public class NewMatchService {

    // TODO: Нет интерфейса для этого класса. (см. файл "service.md" в этом же пакете)

    // Валидация имён игроков происходит внутри метода сервисного слоя, а не на "входе" в приложение.
        // Это не соответствует принципу быстрого отказа ("Fail Fast"):
        // Проверку корректности данных, пришедших от пользователя, следует проводить как можно раньше.
        // Валидация на уровне сервлета позволяет немедленно прервать обработку некорректного запроса и вернуть клиенту ошибку `400 Bad Request`.
        // Текущий подход заставляет приложение выполнять лишнюю работу, передавая заведомо невалидные данные дальше в сервисный слой.
        // Стоит перенести логику валидации в специальный класс-валидатор и запускать её из сервлета.

    private final PlayerRepository playerRepository;
    private final OngoingMatchesService ongoingMatchesService;
    private final SessionFactory sessionFactory;

    public UUID createMatch(String player1Name, String player2Name) {

        Transaction tx = null;

        checkName(player1Name);
        checkName(player2Name);

        String correctionNamePlayer1 = normalizeName(player1Name);
        String correctionNamePlayer2 = normalizeName(player2Name);

        if (correctionNamePlayer1.equals(correctionNamePlayer2)) {

            // Текст сообщения в исключениях принято писать на английском языке.
            throw new BadRequestException("Игрок не может играть сам с собой");
        }

        try {
            tx = sessionFactory.getCurrentSession().beginTransaction();

            // Для создания матча нет (не должно быть) необходимости обращаться к БД.
                // Доменная модель матча должна содержать тоже доменные модели игроков, а не Entity.
                // (см. файл ""Типы моделей" в веб-приложении.md" в этом же пакете)
            Player player1 = getOrCreate(correctionNamePlayer1);
            Player player2 = getOrCreate(correctionNamePlayer2);

            MatchScore match = new MatchScore(player1, player2);

            tx.commit();

            return ongoingMatchesService.add(match);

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

    private void checkName(String name){

        if(name == null || name.trim().isEmpty()){

            // Текст сообщения в исключениях принято писать на английском языке.
            throw new BadRequestException("Имя не должно быть пустым");
        }

        if(!name.matches("[a-zA-Zа-яА-Я\\- ]+")){

            // Текст сообщения в исключениях принято писать на английском языке.
            throw new BadRequestException("Имя должно содержать только буквы");
        }
    }

    private String normalizeName(String name) {

        if (name == null || name.isBlank()){
            return name;
        }

        name = name.trim().toLowerCase();

        return Character.toUpperCase(name.charAt(0)) + name.substring(1);
    }

    private Player getOrCreate (String name){

        // Лучше подобрать более подходящее имя, например playerOptional
        Optional<Player> byName = playerRepository.findByName(name);

        // Можно записать так: return byName.orElseGet(() -> playerRepository.save(new Player(name)));
        if (byName.isPresent()) {
            return byName.get();
        }

        return playerRepository.save(new Player(name));
    }
}
