package com.codleto.service;

import com.codleto.exсeption.BadRequestException;
import com.codleto.model.MatchScore;

public class MatchScoreCalculationService {

    public void playerWonPoint(MatchScore matchScore, Long winnerId){

        if (matchScore.getPlayer1().getId().equals(winnerId)) {
            addPointToPlayer1(matchScore);

        } else if (matchScore.getPlayer2().getId().equals(winnerId)) {
            addPointToPlayer2(matchScore);

        } else {
            throw new BadRequestException("Неверный игрок для начисления очка");
        }
    }

    private void addPointToPlayer1(MatchScore matchScore) {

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

    private void checkMatchWonPlayer1(MatchScore matchScore) {

        if (matchScore.getPlayer1Sets() == 2) {
            matchScore.setWinner(matchScore.getPlayer1());
        }
    }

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

