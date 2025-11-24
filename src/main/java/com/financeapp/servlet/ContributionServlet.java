package com.financeapp.servlet;

import com.financeapp.dao.ContributionDAO;
import com.financeapp.dao.GoalDAO;
import com.financeapp.model.Contribution;
import com.financeapp.model.Goal;
import com.financeapp.model.User;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDateTime;

@WebServlet("/contribute")
public class ContributionServlet extends HttpServlet {
    private final ContributionDAO contributionDAO = new ContributionDAO();
    private final GoalDAO goalDAO = new GoalDAO();

    @Override
    protected void doPost(HttpServletRequest req, javax.servlet.http.HttpServletResponse resp) throws ServletException, IOException {
        User user = (User) req.getSession().getAttribute("user");
        if (user == null) {
            resp.sendRedirect(req.getContextPath() + "/login.jsp");
            return;
        }

        String goalIdStr = req.getParameter("goalId");
        String amountStr = req.getParameter("amount");
        String note = req.getParameter("note");

        if (goalIdStr == null || amountStr == null || goalIdStr.isBlank() || amountStr.isBlank()) {
            req.setAttribute("error", "Goal and amount are required.");
            req.getRequestDispatcher("/goals").forward(req, resp);
            return;
        }

        try {
            int goalId = Integer.parseInt(goalIdStr);
            BigDecimal amount = new BigDecimal(amountStr);
            // security check: ensure the goal belongs to the user
            Goal goal = goalDAO.findById(goalId);
            if (goal == null || goal.getUserId() != user.getId()) {
                req.setAttribute("error", "Invalid goal.");
                req.getRequestDispatcher("/goals").forward(req, resp);
                return;
            }

            Contribution c = new Contribution();
            c.setGoalId(goalId);
            c.setAmount(amount);
            c.setNote(note);
            c.setCreatedAt(LocalDateTime.now());
            contributionDAO.create(c);

            resp.sendRedirect(req.getContextPath() + "/goals");
        } catch (Exception e) {
            req.setAttribute("error", "Invalid input: " + e.getMessage());
            req.getRequestDispatcher("/goals").forward(req, resp);
        }
    }
}