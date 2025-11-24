package com.financeapp.servlet;

import com.financeapp.dao.YearlySummaryDAO;
import com.financeapp.model.MonthlySummary;
import com.financeapp.model.User;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@WebServlet("/yearly-summary")
public class YearlySummaryServlet extends HttpServlet {
    private final YearlySummaryDAO summaryDAO = new YearlySummaryDAO();

    @Override
    protected void doGet(HttpServletRequest req, javax.servlet.http.HttpServletResponse resp) throws ServletException, IOException {
        User user = (User) req.getSession().getAttribute("user");
        if (user == null) {
            resp.sendRedirect(req.getContextPath() + "/login.jsp");
            return;
        }

        String yearParam = req.getParameter("year");
        int year;
        if (yearParam != null) {
            try {
                year = Integer.parseInt(yearParam);
            } catch (NumberFormatException e) {
                year = LocalDate.now().getYear();
            }
        } else {
            year = LocalDate.now().getYear();
        }

        try {
            List<MonthlySummary> months = summaryDAO.getMonthlySummaries(user.getId(), year);

            BigDecimal totalSavings = BigDecimal.ZERO;
            BigDecimal totalExpenditure = BigDecimal.ZERO;
            for (MonthlySummary m : months) {
                totalSavings = totalSavings.add(m.getTotalSavings());
                totalExpenditure = totalExpenditure.add(m.getTotalExpenditure());
            }
            BigDecimal net = totalSavings.subtract(totalExpenditure);

            req.setAttribute("year", year);
            req.setAttribute("months", months);
            req.setAttribute("totalSavings", totalSavings);
            req.setAttribute("totalExpenditure", totalExpenditure);
            req.setAttribute("net", net);
            req.getRequestDispatcher("/yearly_summary.jsp").forward(req, resp);
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }
}