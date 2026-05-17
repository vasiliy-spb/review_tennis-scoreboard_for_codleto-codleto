package com.codleto;

import com.codleto.entity.Player;
import com.codleto.exсeption.BadRequestException;
import com.codleto.model.MatchScore;
import com.codleto.service.MatchScoreCalculationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class MatchScoreCalculationServiceTest {

    // Логику начисления очков должно быть возможным тестировать без участия JPA Entity.
        // Это исправится после рефакторинга классов моделей.

    // После проведения декомпозиции и рефакторинга доменных моделей, также следует изменить тесты для этой части логики.

    private MatchScoreCalculationService service;
    private Player player1;
    private Player player2;
    private  MatchScore matchScore;

    @BeforeEach
    void init() {
        service = new MatchScoreCalculationService();

        player1 = new Player("Nadal");
        player1.setId(1L);

        player2 = new Player("Federer");
        player2.setId(2L);

        matchScore = new MatchScore(player1, player2);
    }

   @Test
    void player1WinsPoint_whenScoreIs0_0_scoreShouldBe15_0() {

        service.playerWonPoint(matchScore, player1.getId());

        assertEquals(1, matchScore.getPlayer1Points());
        assertEquals(0, matchScore.getPlayer2Points());

        assertEquals("15", matchScore.getPlayer1PointsView());
        assertEquals("0", matchScore.getPlayer2PointsView());
    }

    @Test
    void player1WinsPoint_whenScoreIs40_40_player1ShouldHaveAdvantage() {

        matchScore.setPlayer1Points(3);
        matchScore.setPlayer2Points(3);

        service.playerWonPoint(matchScore, player1.getId());

        assertEquals(4, matchScore.getPlayer1Points());
        assertEquals(3, matchScore.getPlayer2Points());

        assertEquals("A", matchScore.getPlayer1PointsView());
        assertEquals("40", matchScore.getPlayer2PointsView());
    }

    @Test
    void player2WinsPoint_whenPlayer1HasAdvantage_scoreShouldReturnTo40_40() {

        matchScore.setPlayer1Points(4);
        matchScore.setPlayer2Points(3);

        service.playerWonPoint(matchScore, player2.getId());

        assertEquals(3, matchScore.getPlayer1Points());
        assertEquals(3, matchScore.getPlayer2Points());

        assertEquals("40", matchScore.getPlayer1PointsView());
        assertEquals("40", matchScore.getPlayer2PointsView());
    }

    @Test
    void player1WinsPoint_whenScoreIs40_0_player1WinsGame() {

        matchScore.setPlayer1Points(3);

        service.playerWonPoint(matchScore, player1.getId());

        assertEquals(1, matchScore.getPlayer1Games());
    }

    @Test
    void player1WinsGame_whenScoreGamesIs5_4_player1WinsSet() {

        matchScore.setPlayer1Games(5);
        matchScore.setPlayer2Games(4);

        matchScore.setPlayer1Points(3);
        matchScore.setPlayer2Points(0);

        service.playerWonPoint(matchScore, player1.getId());

        assertEquals(1, matchScore.getPlayer1Sets());
    }

    @Test
    void player1WinsPoint_whenGamesAre6_6_shouldStartTieBreak() {

        matchScore.setPlayer1Games(6);
        matchScore.setPlayer2Games(6);

        matchScore.setPlayer1Points(3);
        matchScore.setPlayer2Points(0);

        service.playerWonPoint(matchScore, player1.getId());

        assertTrue(matchScore.isTieBreak());

        assertEquals(1, matchScore.getPlayer1TieBreakPoints());
        assertEquals(0, matchScore.getPlayer2TieBreakPoints());

        assertEquals("1", matchScore.getPlayer1PointsView());
        assertEquals("0", matchScore.getPlayer2PointsView());

        assertEquals(6, matchScore.getPlayer1Games());
        assertEquals(6, matchScore.getPlayer2Games());
    }

    @Test
    void player1WinsTieBreakPoint_whenScoreIs6_6_tieBreakShouldContinue() {

        matchScore.setPlayer1Games(6);
        matchScore.setPlayer2Games(6);

        matchScore.setPlayer1TieBreakPoints(6);
        matchScore.setPlayer2TieBreakPoints(6);

        service.playerWonPoint(matchScore, player1.getId());

        assertTrue(matchScore.isTieBreak());

        assertEquals(7, matchScore.getPlayer1TieBreakPoints());
        assertEquals(6, matchScore.getPlayer2TieBreakPoints());

        assertEquals("7", matchScore.getPlayer1PointsView());
        assertEquals("6", matchScore.getPlayer2PointsView());

        assertEquals(6, matchScore.getPlayer1Games());
        assertEquals(6, matchScore.getPlayer2Games());
    }

    @Test
    void player1WinsTieBreakPoint_whenScoreIs6_5_shouldWinSet() {

        matchScore.setPlayer1Games(6);
        matchScore.setPlayer2Games(6);

        matchScore.setPlayer1TieBreakPoints(6);
        matchScore.setPlayer2TieBreakPoints(5);

        service.playerWonPoint(matchScore, player1.getId());

        assertFalse(matchScore.isTieBreak());

        assertEquals(0, matchScore.getPlayer1TieBreakPoints());
        assertEquals(0, matchScore.getPlayer2TieBreakPoints());

        assertEquals("0", matchScore.getPlayer1PointsView());
        assertEquals("0", matchScore.getPlayer2PointsView());

        assertEquals(1, matchScore.getPlayer1Sets());
    }

    @Test
    void player1WinsSecondSet_shouldFinishMatch() {

        matchScore.setPlayer1Sets(1);
        matchScore.setPlayer2Sets(1);

        matchScore.setPlayer1Games(6);
        matchScore.setPlayer2Games(5);

        matchScore.setPlayer1Points(3);
        matchScore.setPlayer2Points(2);

        service.playerWonPoint(matchScore, player1.getId());

        assertTrue(matchScore.isFinished());
        assertEquals(player1, matchScore.getWinner());
    }

    @Test
    void playerWonPoint_whenWinnerIdIsInvalid_shouldThrowBadRequestException() {
        assertThrows(
                BadRequestException.class,
                () -> service.playerWonPoint(matchScore, 999L)
        );
    }
}
