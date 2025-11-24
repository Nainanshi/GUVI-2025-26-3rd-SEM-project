package com.financeapp.servlet;

import com.financeapp.dao.GoalDAO;
import com.financeapp.model.Goal;
import com.financeapp.model.User;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@WebServlet("/goals")
public class GoalServlet extends HttpServlet {
    private final GoalDAO goalDao = new GoalDAO();

    @Override
    protected void doGet(HttpServletRequest req, javax.servlet.http.HttpServletResponse resp) throws ServletException, IOException {
        User user = (User) req.getSession().getAttribute("user");
        if (user == null) {
            resp.sendRedirect(req.getContextPath() + "/login.jsp");
            return;
        }
        try {
            List<Goal> goals = goalDao.findByUserId(user.getId());
            req.setAttribute("goals", goals);
            req.getRequestDispatcher("/goals.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, javax.servlet.http.HttpServletResponse resp) throws ServletException, IOException {
        // create new goal
        User user = (User) req.getSession().getAttribute("user");
        if (user == null) {
            resp.sendRedirect(req.getContextPath() + "/login.jsp");
            return;
        }
        String name = req.getParameter("name");
        String description = req.getParameter("description");
        String targetAmountStr = req.getParameter("targetAmount");
        String targetDateStr = req.getParameter("targetDate");
        String type = req.getParameter("type"); // SHORT_TERM or LONG_TERM

        if (name == null || name.isBlank() || targetAmountStr == null || targetAmountStr.isBlank()) {
            req.setAttribute("error", "Name and target amount are required.");
            doGet(req, resp);
            return;
        }

        try {
            BigDecimal targetAmount = new BigDecimal(targetAmountStr);
            Goal g = new Goal();
            g.setUserId(user.getId());
            g.setName(name);
            g.setDescription(description);
            g.setTargetAmount(targetAmount);
            g.setSavedAmount(BigDecimal.ZERO);
            if (targetDateStr != null && !targetDateStr.isBlank()) g.setTargetDate(LocalDate.parse(targetDateStr));
            g.setType(type != null ? type : "SHORT_TERM");
            g.setCreatedAt(LocalDateTime.now());
            goalDao.create(g);
            resp.sendRedirect(req.getContextPath() + "/goals");
        } catch (Exception e) {
            req.setAttribute("error", "Invalid input: " + e.getMessage());
            doGet(req, resp);
        }
    }
}