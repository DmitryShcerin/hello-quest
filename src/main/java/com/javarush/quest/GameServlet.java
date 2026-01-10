package com.javarush.quest;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;

@WebServlet("/game")
public class GameServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        HttpSession session = req.getSession();

        // перезапуск игры
        if ("true".equals(req.getParameter("restart"))) {
            session.removeAttribute("step");
        }

        GameStep step = (GameStep) session.getAttribute("step");
        Integer attempts = (Integer) session.getAttribute("attempts");

        if (attempts == null) {
            attempts = 0;
        }

        // новая попытка
        if (step == null) {
            step = GameStep.START;
            attempts++;
        }

        session.setAttribute("step", step);
        session.setAttribute("attempts", attempts);

        req.setAttribute("step", step);
        req.setAttribute("attempts", attempts);

        req.getRequestDispatcher("/game.jsp").forward(req, resp);
    }


    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        HttpSession session = req.getSession();
        GameStep step = (GameStep) session.getAttribute("step");
        String answer = req.getParameter("answer");

        if (step == null) {
            step = GameStep.START;
        }

        if (answer == null || answer.isBlank()) {
            session.setAttribute("step", step);
            resp.sendRedirect(req.getContextPath() + "/game");
            return;
        }

        switch (step) {

            case START:
                if ("accept".equals(answer)) {
                    step = GameStep.BRIDGE;
                } else {
                    step = GameStep.LOSE_DECLINE;
                }
                break;

            case BRIDGE:
                if ("bridge".equals(answer)) {
                    step = GameStep.IDENTITY;
                } else {
                    step = GameStep.LOSE_BRIDGE;
                }
                break;

            case IDENTITY:
                if ("truth".equals(answer)) {
                    step = GameStep.WIN;
                } else {
                    step = GameStep.LOSE_LIE;
                }
                break;
        }

        session.setAttribute("step", step);
        resp.sendRedirect(req.getContextPath() + "/game");
    }
}

