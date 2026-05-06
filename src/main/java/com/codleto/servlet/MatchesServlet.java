package com.codleto.servlet;

import com.codleto.config.ApplicationContext;
import com.codleto.exсeption.BadRequestException;
import com.codleto.exсeption.InternalServerException;
import com.codleto.model.MatchesPage;
import com.codleto.service.FinishedMatchesSearchService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/matches")
public class MatchesServlet extends HttpServlet {

    private final FinishedMatchesSearchService  searchService =
            ApplicationContext.getFinishedMatchesSearchService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {

        int page = parsePage(req.getParameter("page"));
        String filterName = req.getParameter("filter_by_player_name");

        try {
            MatchesPage matchesPage = searchService.findMatches(page, filterName);

            req.setAttribute("matchesPage", matchesPage);

            req.getRequestDispatcher("/WEB-INF/views/matches.jsp")
                    .forward(req, resp);

        } catch (BadRequestException e) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            req.setAttribute("error", e.getMessage());

            req.getRequestDispatcher("/WEB-INF/views/matches.jsp")
                    .forward(req, resp);

        } catch (InternalServerException e) {
            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, e.getMessage());
        }
    }

    private int parsePage(String pageParam) {
        if (pageParam == null || pageParam.isBlank()) {
            return 1;
        }

        try {
            int page = Integer.parseInt(pageParam);
            return Math.max(page, 1);
        } catch (NumberFormatException e) {
            return 1;
        }
    }
}
