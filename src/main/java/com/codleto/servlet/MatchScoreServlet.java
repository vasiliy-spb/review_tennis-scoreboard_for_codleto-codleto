package com.codleto.servlet;

import com.codleto.config.ApplicationContext;
import com.codleto.model.MatchScore;
import com.codleto.service.FinishedMatchesPersistenceService;
import com.codleto.service.MatchScoreCalculationService;
import com.codleto.service.OngoingMatchesService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.UUID;

@WebServlet("/match-score")
public class MatchScoreServlet extends HttpServlet {

    private final OngoingMatchesService ongoingMatchesService = OngoingMatchesService.getInstance();
    private final MatchScoreCalculationService matchScoreCalculationService =
            ApplicationContext.getMatchScoreCalculationService();
    private final FinishedMatchesPersistenceService finishedMatchesPersistenceService =
            ApplicationContext.getFinishedMatchesPersistenceService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {

        try {

            UUID uuid = UUID.fromString(req.getParameter("uuid"));

            MatchScore match = ongoingMatchesService.getMatches(uuid);

            if (match == null) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Матч не найден");
                return;
            }

            req.setAttribute("uuid", uuid);
            req.setAttribute("match", match);

            req.getRequestDispatcher("/WEB-INF/views/match-score.jsp")
                    .forward(req, resp);
        } catch (IllegalArgumentException e) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Некорректный uuid матча");
        }
    }

    @Override
    protected void doPost (HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {

        try {

            UUID uuid = UUID.fromString(req.getParameter("uuid"));
            Long winnerId = Long.valueOf(req.getParameter("winner"));

            MatchScore match = ongoingMatchesService.getMatches(uuid);

            if (match == null) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Матч не найден");
                return;
            }

            matchScoreCalculationService.playerWonPoint(match, winnerId);

            if (match.isFinished()) {

                finishedMatchesPersistenceService.save(match);
                ongoingMatchesService.remove(uuid);

                resp.sendRedirect(req.getContextPath() + "/matches");
                return;
            }

            resp.sendRedirect(req.getContextPath() + "/match-score?uuid=" + uuid);

        } catch (NumberFormatException e) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Некорректный id игрока");

        } catch (IllegalArgumentException e) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Некорректный uuid матча");
        }
    }
}