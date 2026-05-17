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

    // Лучше получать зависимости в методе init().
        // Это является более идиоматичным подходом для сервлетов.
        // Метод init() специально предназначен для однократной инициализации ресурсов,
        // которые сервлет будет использовать на протяжении своего жизненного цикла.
        // Размещение этого кода в init() делает ваш код более предсказуемым и понятным для других разработчиков,
        // знакомых со спецификацией сервлетов.

    // Все повторяющиеся или важные строковые литералы лучше выносить в `private static final` константы с понятными именами.
        // Именованная константа делает код более семантически понятным.

    // TODO: Сервлет отправляет сообщение из исключения (`e.getMessage()`) напрямую пользователю.
        // Сообщения об ошибках из исключений могут содержать технические детали, которые не предназначены
        // для конечного пользователя и могут представлять угрозу безопасности. Например, сообщение может быть
        // `"No entity found for query 'SELECT ...'"` или `"Validation failed for field 'internalFieldName'"`,
        // что раскрывает структуру БД или внутренние имена полей.
        //
        // Лучше никогда не отправлять необработанное сообщение из исключения на клиент.
        // Вместо этого можно использовать заранее определённые, безопасные сообщения или коды ошибок.
        // Само исключение при этом нужно логировать для разработчиков.
        //
        // Это повысит безопасность приложения и улучшит пользовательский опыт при возникновении ошибок.

    // Логику обработки исключений можно реализовать в фильтре.
        // Так она будет централизована для всего приложения и её части не будут повторяться в разных местах.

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

      // Логику обработки исключений можно реализовать в фильтре.
      } catch (BadRequestException e) {

          resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);

          // TODO: Не стоит отправлять сообщение из исключения (e.getMessage()) напрямую во View
          req.setAttribute("error", e.getMessage());

          req.getRequestDispatcher("/WEB-INF/views/new-match.jsp")
                      .forward(req, resp);

      // Логику обработки исключений можно реализовать в фильтре.
      } catch (InternalServerException e) {

          resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);

          // TODO: Не стоит отправлять сообщение из исключения (e.getMessage()) напрямую во View
          req.setAttribute("error", e.getMessage());

          req.getRequestDispatcher("/WEB-INF/views/new-match.jsp")
                      .forward(req, resp);
      }
    }
}
