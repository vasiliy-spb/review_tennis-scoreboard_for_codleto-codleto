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

    // Все повторяющиеся или важные строковые литералы лучше выносить в `private static final` константы с понятными именами.
        // Именованная константа делает код более семантически понятным.

    // TODO: Сервлет передаёт в слой представления JPA сущности (`List<Match> matches` через `MatchesPage`).
        // Передача Entity объектов в JSP не является хорошей практикой.
        // Это может привести к проблемам производительности (например, ленивая загрузка)
        // и безопасности (например, случайная передача чувствительных данных).
        // Кроме того, это связывает слой представления с моделью данных.
        // Лучше использовать DTO (Data Transfer Object) для передачи данных в представление.
        // DTO позволяют контролировать, какие именно данные передаются.

    // Логику обработки исключений можно реализовать в фильтре.
        // Так она будет централизована для всего приложения и её части не будут повторяться в разных местах.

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

    // Лучше получать зависимости в методе init().
        // Это является более идиоматичным подходом для сервлетов.
        // Метод init() специально предназначен для однократной инициализации ресурсов,
        // которые сервлет будет использовать на протяжении своего жизненного цикла.
        // Размещение этого кода в init() делает ваш код более предсказуемым и понятным для других разработчиков,
        // знакомых со спецификацией сервлетов.


    private final FinishedMatchesSearchService  searchService =
            ApplicationContext.getFinishedMatchesSearchService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {

        int page = parsePage(req.getParameter("page"));

        // Точнее будет назвать filterByName или filterByPlayerName
        String filterName = req.getParameter("filter_by_player_name");

        try {
            MatchesPage matchesPage = searchService.findMatches(page, filterName);

            req.setAttribute("matchesPage", matchesPage);

            req.getRequestDispatcher("/WEB-INF/views/matches.jsp")
                    .forward(req, resp);

        // Логику обработки исключений можно реализовать в фильтре.
        } catch (BadRequestException e) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);

            // TODO: Не стоит отправлять сообщение из исключения (e.getMessage()) напрямую во View
            req.setAttribute("error", e.getMessage());

            req.getRequestDispatcher("/WEB-INF/views/matches.jsp")
                    .forward(req, resp);

        // Логику обработки исключений можно реализовать в фильтре.
        } catch (InternalServerException e) {

            // TODO: Не стоит отправлять сообщение из исключения (e.getMessage()) напрямую во View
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
