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

    // TODO: Сервлет берёт на себя лишнюю ответственность — оркестрирует взаимодействие между несколькими сервисами,
        // хотя его задача — только принимать HTTP-запросы и делегировать их обработку. Это нарушает принцип единственной ответственности (SRP)
        // и делает код сервлета более сложным и трудным для тестирования.
        // Сервлет должен быть "тонким контроллером", делегирующим всю бизнес-логику одному фасадному сервису.
        // (см. файл "Архитектурный анти-паттерн: "Толстый контроллер" (Fat Controller).md" в этом же пакете)

    // Лучше получать зависимости в методе init().
        // Это является более идиоматичным подходом для сервлетов.
        // Метод init() специально предназначен для однократной инициализации ресурсов,
        // которые сервлет будет использовать на протяжении своего жизненного цикла.
        // Размещение этого кода в init() делает ваш код более предсказуемым и понятным для других разработчиков,
        // знакомых со спецификацией сервлетов.

    // TODO: Сервлет работает с доменной моделью `MatchScore`.
        // Это нарушает границы между слоями приложения и Принцип разделения ответственности
        // (см. файл "Принцип разделения ответственности (Separation of Concerns).md" в этом же пакете).
        // Сервлет не должен работать с доменными моделями.

    // Логику обработки исключений можно реализовать в фильтре.
        // Так она будет централизована для всего приложения и её части не будут повторяться в разных местах.

    // Все повторяющиеся или важные строковые литералы лучше выносить в `private static final` константы с понятными именами.
        // Именованная константа делает код более семантически понятным.

    private final OngoingMatchesService ongoingMatchesService = OngoingMatchesService.getInstance();
    private final MatchScoreCalculationService matchScoreCalculationService =
            ApplicationContext.getMatchScoreCalculationService();
    private final FinishedMatchesPersistenceService finishedMatchesPersistenceService =
            ApplicationContext.getFinishedMatchesPersistenceService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {

        try {

            UUID uuid = UUID.fromString(req.getParameter("uuid"));

            // Сервлет не должен работать с доменными моделями
            MatchScore match = ongoingMatchesService.getMatches(uuid);

            if (match == null) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Матч не найден");
                return;
            }

            req.setAttribute("uuid", uuid);
            req.setAttribute("match", match);

            req.getRequestDispatcher("/WEB-INF/views/match-score.jsp")
                    .forward(req, resp);

        // Логику обработки исключений можно реализовать в фильтре.
        } catch (IllegalArgumentException e) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Некорректный uuid матча");
        }
    }

    @Override
    protected void doPost (HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {

        try {

            UUID uuid = UUID.fromString(req.getParameter("uuid"));
            Long winnerId = Long.valueOf(req.getParameter("winner"));

            // Сервлет не должен работать с доменными моделями
            MatchScore match = ongoingMatchesService.getMatches(uuid);

            if (match == null) {
                resp.sendRedirect(req.getContextPath() + "/matches");
                return;
            }

            // TODO: Race condition при обработке выигранного очка.
                // Если пользователь очень быстро нажмёт кнопку выигрыша очка, браузер отправит два POST-запроса почти одновременно.
                // Tomcat обработает эти два запроса в двух разных потоках, но так как оба потока будут работать с одним и тем же общим объектом `MatchScore`,
                // будет возникать ситуация, когда счёт изменится только один раз.
                // Чтобы это исправить, нужно гарантировать, что только один поток может изменять состояние конкретного матча в один момент времени.
            matchScoreCalculationService.playerWonPoint(match, winnerId);

            if (match.isFinished()) {

                finishedMatchesPersistenceService.save(match);
                ongoingMatchesService.remove(uuid);

                resp.sendRedirect(req.getContextPath() + "/matches");
                return;
            }

            resp.sendRedirect(req.getContextPath() + "/match-score?uuid=" + uuid);

        // Логику обработки исключений можно реализовать в фильтре.
        } catch (NumberFormatException e) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Некорректный id игрока");

        // Логику обработки исключений можно реализовать в фильтре.
        } catch (IllegalArgumentException e) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Некорректный uuid матча");
        }
    }
}