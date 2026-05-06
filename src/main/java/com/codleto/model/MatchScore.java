package com.codleto.model;

import com.codleto.entity.Player;
import lombok.Getter;
import lombok.Setter;

@Getter
public class MatchScore {

    private final Player player1;
    private final Player player2;

    @Setter
    private Player winner;

    @Setter
    private int player1Points = 0;

    @Setter
    private int player2Points = 0;

    @Setter
    private int player1Games = 0;

    @Setter
    private int player2Games = 0;

    @Setter
    private int player1Sets = 0;

    @Setter
    private int player2Sets = 0;

    @Setter
    private int player1TieBreakPoints = 0;

    @Setter
    private int player2TieBreakPoints = 0;

    public MatchScore(Player player1, Player player2) {
        this.player1 = player1;
        this.player2 = player2;
    }

    public boolean isTieBreak() {
        return player1Games == 6 && player2Games == 6;
    }

    public boolean isFinished() {
        return winner != null;
    }

    public String getPlayer1PointsView() {
        if (isTieBreak()) {
            return String.valueOf(player1TieBreakPoints);
        }
        return pointsToTennis(player1Points);
    }

    public String getPlayer2PointsView() {
        if (isTieBreak()) {
            return String.valueOf(player2TieBreakPoints);
        }
        return pointsToTennis(player2Points);
    }

    private String pointsToTennis(int points) {
        return switch (points) {
            case 0 -> "0";
            case 1 -> "15";
            case 2 -> "30";
            case 3 -> "40";
            case 4 -> "A";
            default -> "";
        };
    }
}
