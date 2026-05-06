package com.codleto.servlet;

import com.codleto.config.ApplicationContext;
import com.codleto.exсeption.BadRequestException;
import com.codleto.exсeption.InternalServerException;
import com.codleto.service.NewMatchService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.UUID;

@WebServlet("/new-match")
public class NewMatchServlet extends HttpServlet {

    private final NewMatchService newMatchService = ApplicationContext.getNewMatchService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {

        req.getRequestDispatcher("/WEB-INF/views/new-match.jsp")
                .forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {

      String player1 = req.getParameter("player1");
      String player2 = req.getParameter("player2");

      try {
          UUID uuid = newMatchService.createMatch(player1, player2);

          resp.sendRedirect(req.getContextPath() + "/match-score?uuid=" + uuid);

      } catch (BadRequestException e) {

          resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
          req.setAttribute("error", e.getMessage());

          req.getRequestDispatcher("/WEB-INF/views/new-match.jsp")
                      .forward(req, resp);

      } catch (InternalServerException e) {

          resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
          req.setAttribute("error", e.getMessage());

          req.getRequestDispatcher("/WEB-INF/views/new-match.jsp")
                      .forward(req, resp);
      }
    }
}
