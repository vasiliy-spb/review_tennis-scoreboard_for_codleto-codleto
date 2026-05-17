package com.codleto.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("") // Название `HomeServlet` подразумевает, что он обрабатывает путь `/home`, но текущий маппинг этого не отражает.
        // Можно зарегистрировать сервлет сразу на несколько подходящих путей: @WebServlet(urlPatterns = {"", "/home"})
public class HomeServlet extends HttpServlet {

    // Класс называется `HomeServlet`, а связанная с ним JSP страница `index.jsp`.
        // Можно переименовать сервлет или JSP страницу, чтобы привести их названия в соответствие.

    // Все повторяющиеся или важные строковые литералы лучше выносить в `private static final` константы с понятными именами.
        // Именованная константа делает код более семантически понятным.

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {

        req.getRequestDispatcher("/WEB-INF/views/index.jsp")
                .forward(req, resp);
    }
}
