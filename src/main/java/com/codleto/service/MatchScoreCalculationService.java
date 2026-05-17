package com.codleto.service;

import com.codleto.exсeption.BadRequestException;
import com.codleto.model.MatchScore;

public class MatchScoreCalculationService {

    // TODO: Нет интерфейса для этого класса. (см. файл "service.md" в этом же пакете)

    // Хотя `0` для начального счёта является интуитивно понятным значением, явное использование литералов ("магических чисел") в коде не считается хорошей практикой.
        // Если это значение потребуется изменить, придётся искать все его вхождения. Вынесение в именованную константу улучшает читаемость и упрощает поддержку.

    // Все "магические числа" лучше вынести в именованные константы

    // Составные условия из if лучше выносить во вспомогательный метод с понятным названием.
        // Это улучшит читаемость кода и позволит переиспользовать повторяющиеся условия без дублирования кода.

    // TODO: Класс содержит в себе всю бизнес-логику по подсчёту очков, геймов и сетов.
        // Объект, которым он оперирует (`MatchScore`), является "анемичной" моделью —
        // простым контейнером данных практически без собственного поведения. Сервис напрямую читает и записывает его поля.
        // Это главная архитектурная проблема этой части логики. По этим причинам:
        //
        //  - Нарушение инкапсуляции: Данные (в `MatchScore`) и поведение (в `MatchScoreCalculationService`) полностью разделены.
            //  Любой другой сервис может так же напрямую изменить счёт матча, и объект `MatchScore` не сможет себя защитить.
        //  - Процедурный стиль: Вместо объектно-ориентированного подхода, где объекты сами управляют своим состоянием
            //  (и начисление очков происходит в духе `matchScore.setPlayerOnePoints(...)`), получается процедурный код,
            //  который манипулирует внешними структурами данных.
        //  - Жёсткая связанность (Tight Coupling) и низкая связность (Low Cohesion):
            //  Сервис тесно связан с внутренним устройством `MatchScore`. При этом логика,
            //  относящаяся к одному понятию (счёт), размазана по разным классам (модели и сервису).
        //  - Сложность тестирования: Чтобы протестировать один конкретный сценарий (например, переход от "ровно" к "преимуществу"),
            //  нужно разбираться во множестве `if` и переходов по методам. Это сложно и хрупко.
        //
        // Как исправить: Провести рефакторинг классов моделей с переходом к "богатой" доменной модели.

    // TODO: Класс содержит несколько методов, логика которых полностью дублируется для каждого игрока.
        // Это нарушение принципа DRY и следствие анемичности доменных моделей и признак процедурного стиля программирования.
        //
            // DRY (Don't Repeat Yourself) — принцип «Не повторяйся», это базовый принцип разработки,
            // суть которого сводится к минимизации дублирования информации и фрагментов кода.
        //
        // Эта проблема исчезнет сама после проведения декомпозиции предметной области и реализации богатых доменных моделей.

    public void playerWonPoint(MatchScore matchScore, Long winnerId){

        if (matchScore.getPlayer1().getId().equals(winnerId)) {
            addPointToPlayer1(matchScore);

        } else if (matchScore.getPlayer2().getId().equals(winnerId)) {
            addPointToPlayer2(matchScore);

        } else {

            // Текст сообщения в исключениях принято писать на английском языке.
            throw new BadRequestException("Неверный игрок для начисления очка");
        }
    }

    private void addPointToPlayer1(MatchScore matchScore) {

        // Лучше давать переменным полные и легко читаемые имена.
        int p1 = matchScore.getPlayer1Points();
        int p2 = matchScore.getPlayer2Points();

        if (checkTieBreak(matchScore)) {
            matchScore.setPlayer1TieBreakPoints(matchScore.getPlayer1TieBreakPoints() + 1);
            checkTieBreakWon(matchScore);
            return;
        }

        if (p1 < 3 && p2 <= 3) {
            matchScore.setPlayer1Points(p1 + 1);
            return;
        }

        if (p1 == 4) {
            winGamePlayer1(matchScore);
            return;
        }

        if (p1 == 3 && p2 == 3) {
            matchScore.setPlayer1Points(4);
            return;
        }

        if (p2 == 4) {
            matchScore.setPlayer2Points(3);
            return;
        }

        if (p1 == 3 && p2 < 3) {
            winGamePlayer1(matchScore);
        }
    }

    private void addPointToPlayer2(MatchScore matchScore) {

        // Лучше давать переменным полные и легко читаемые имена.
        int p1 = matchScore.getPlayer1Points();
        int p2 = matchScore.getPlayer2Points();

        if (checkTieBreak(matchScore)) {
            matchScore.setPlayer2TieBreakPoints(matchScore.getPlayer2TieBreakPoints() + 1);
            checkTieBreakWon(matchScore);
            return;
        }

        if (p1 <= 3 && p2 < 3) {
            matchScore.setPlayer2Points(p2 + 1);
            return;
        }

        if (p2 == 4) {
            winGamePlayer2(matchScore);
            return;
        }

        if (p1 == 3 && p2 == 3) {
            matchScore.setPlayer2Points(4);
            return;
        }

        if (p1 == 4) {
            matchScore.setPlayer1Points(3);
            return;
        }

        if (p2 == 3 && p1 < 3) {
            winGamePlayer2(matchScore);
        }
    }

    private void winGamePlayer1(MatchScore matchScore) {

        matchScore.setPlayer1Games(matchScore.getPlayer1Games() + 1);

        matchScore.setPlayer1Points(0);
        matchScore.setPlayer2Points(0);

        checkSetWonPlayer1(matchScore);
    }

    private void winGamePlayer2(MatchScore matchScore) {

        matchScore.setPlayer2Games(matchScore.getPlayer2Games() + 1);

        matchScore.setPlayer1Points(0);
        matchScore.setPlayer2Points(0);

        checkSetWonPlayer2(matchScore);
    }

    private boolean checkTieBreak(MatchScore matchScore) {

        int p1 = matchScore.getPlayer1Games();
        int p2 = matchScore.getPlayer2Games();

        return p1 == 6 && p2 == 6;
    }

    private void checkTieBreakWon(MatchScore matchScore) {

        int p1 = matchScore.getPlayer1TieBreakPoints();
        int p2 = matchScore.getPlayer2TieBreakPoints();

        if (p1 >= 7 && p1 - p2 >= 2 ) {
            winGamePlayer1(matchScore);
            resetTieBreakPoints(matchScore);

        } else if (p2 >= 7 && p2 - p1 >= 2) {
            winGamePlayer2(matchScore);
            resetTieBreakPoints(matchScore);
        }
    }

    private void checkSetWonPlayer1(MatchScore matchScore) {

        int p1 = matchScore.getPlayer1Games();
        int p2 = matchScore.getPlayer2Games();

        if (p1 >= 7 || p1 == 6 && (p1 - p2) >= 2) {
            matchScore.setPlayer1Sets(matchScore.getPlayer1Sets() + 1);

            resetPoints(matchScore);
            resetGames(matchScore);

            checkMatchWonPlayer1(matchScore);
        }
    }

    private void checkSetWonPlayer2(MatchScore matchScore) {

        int p1 = matchScore.getPlayer1Games();
        int p2 = matchScore.getPlayer2Games();

        if (p2 >= 7 || p2 == 6 && (p2 - p1) >= 2) {
            matchScore.setPlayer2Sets(matchScore.getPlayer2Sets() + 1);

            resetPoints(matchScore);
            resetGames(matchScore);

            checkMatchWonPlayer2(matchScore);
        }
    }

    // Этот метод уже четвёртый в цепочке начисления счёта — код с множественными условными переходами
        // сложно читать, тестировать и поддерживать.
    private void checkMatchWonPlayer1(MatchScore matchScore) {

        if (matchScore.getPlayer1Sets() == 2) {
            matchScore.setWinner(matchScore.getPlayer1());
        }
    }

    // Этот метод уже четвёртый в цепочке начисления счёта — код с множественными условными переходами
        // сложно читать, тестировать и поддерживать.
    private void checkMatchWonPlayer2(MatchScore matchScore) {

        if (matchScore.getPlayer2Sets() == 2) {
            matchScore.setWinner(matchScore.getPlayer2());
        }
    }

    private void resetTieBreakPoints(MatchScore matchScore) {
        matchScore.setPlayer1TieBreakPoints(0);
        matchScore.setPlayer2TieBreakPoints(0);
    }

    private void resetPoints(MatchScore matchScore) {
        matchScore.setPlayer1Points(0);
        matchScore.setPlayer2Points(0);
    }

    private void resetGames(MatchScore matchScore) {
        matchScore.setPlayer1Games(0);
        matchScore.setPlayer2Games(0);
    }
}

