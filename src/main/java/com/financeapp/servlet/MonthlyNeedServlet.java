package com.financeapp.servlet;

import com.financeapp.dao.MonthlyNeedDAO;
import com.financeapp.model.MonthlyNeed;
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

@WebServlet("/monthly-needs")
public class MonthlyNeedServlet extends HttpServlet {
    private final MonthlyNeedDAO needDao = new MonthlyNeedDAO();

    @Override
    protected void doGet(HttpServletRequest req, javax.servlet.http.HttpServletResponse resp) throws ServletException, IOException {
        User user = (User) req.getSession().getAttribute("user");
        if (user == null) {
            resp.sendRedirect(req.getContextPath() + "/login.jsp");
            return;
        }

        // month param as yyyy-MM, default to current month
        String monthParam = req.getParameter("month");
        LocalDate monthFirstDay = parseMonthParamOrDefault(monthParam);

        try {
            List<MonthlyNeed> list = needDao.findByUserAndMonth(user.getId(), monthFirstDay);
            // compute totals
            BigDecimal totalRequired = BigDecimal.ZERO;
            BigDecimal totalPurchased = BigDecimal.ZERO;
            for (MonthlyNeed m : list) {
                BigDecimal itemTotal = m.getTotalCost();
                totalRequired = totalRequired.add(itemTotal);
                if (m.isPurchased()) totalPurchased = totalPurchased.add(itemTotal);
            }
            BigDecimal remaining = totalRequired.subtract(totalPurchased);

            req.setAttribute("needs", list);
            req.setAttribute("month", monthFirstDay);
            req.setAttribute("totalRequired", totalRequired);
            req.setAttribute("totalPurchased", totalPurchased);
            req.setAttribute("remaining", remaining);
            req.getRequestDispatcher("/monthly_needs.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    private LocalDate parseMonthParamOrDefault(String monthParam) {
        if (monthParam != null && monthParam.matches("\\d{4}-\\d{2}")) {
            return LocalDate.parse(monthParam + "-01");
        } else {
            LocalDate now = LocalDate.now();
            return LocalDate.of(now.getYear(), now.getMonth(), 1);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, javax.servlet.http.HttpServletResponse resp) throws ServletException, IOException {
        // actions: create, mark, update, delete
        User user = (User) req.getSession().getAttribute("user");
        if (user == null) {
            resp.sendRedirect(req.getContextPath() + "/login.jsp");
            return;
        }
        String action = req.getParameter("action");
        try {
            if ("create".equals(action)) {
                handleCreate(req, resp, user.getId());
            } else if ("mark".equals(action)) {
                int id = Integer.parseInt(req.getParameter("id"));
                boolean purchased = "true".equals(req.getParameter("purchased"));
                needDao.updatePurchased(id, purchased);
                resp.sendRedirect(req.getContextPath() + "/monthly-needs?month=" + req.getParameter("month"));
            } else if ("delete".equals(action)) {
                int id = Integer.parseInt(req.getParameter("id"));
                needDao.delete(id);
                resp.sendRedirect(req.getContextPath() + "/monthly-needs?month=" + req.getParameter("month"));
            } else if ("update".equals(action)) {
                handleUpdate(req, resp, user.getId());
            } else {
                resp.sendError(400);
            }
        } catch (Exception e) {
            req.setAttribute("error", "Invalid input: " + e.getMessage());
            doGet(req, resp);
        }
    }

    private void handleCreate(HttpServletRequest req, HttpServletResponse resp, int userId) throws Exception {
        String product = req.getParameter("product");
        String priceStr = req.getParameter("price");
        String qtyStr = req.getParameter("quantity");
        String monthStr = req.getParameter("month"); // yyyy-MM
        String note = req.getParameter("note");

        if (product == null || product.isBlank() || priceStr == null || priceStr.isBlank() || monthStr == null || monthStr.isBlank()) {
            throw new IllegalArgumentException("Product, price and month are required.");
        }
        BigDecimal price = new BigDecimal(priceStr);
        int qty = qtyStr != null && !qtyStr.isBlank() ? Integer.parseInt(qtyStr) : 1;
        LocalDate month = LocalDate.parse(monthStr + "-01");

        MonthlyNeed m = new MonthlyNeed();
        m.setUserId(userId);
        m.setProduct(product);
        m.setPrice(price);
        m.setQuantity(qty);
        m.setMonth(month);
        m.setPurchased(false);
        m.setNote(note);
        m.setCreatedAt(LocalDateTime.now());
        needDao.create(m);

        resp.sendRedirect(req.getContextPath() + "/monthly-needs?month=" + monthStr);
    }

    private void handleUpdate(HttpServletRequest req, HttpServletResponse resp, int userId) throws Exception {
        String idStr = req.getParameter("id");
        String product = req.getParameter("product");
        String priceStr = req.getParameter("price");
        String qtyStr = req.getParameter("quantity");
        String monthStr = req.getParameter("month");
        String purchasedStr = req.getParameter("purchased");
        String note = req.getParameter("note");

        if (idStr == null) throw new IllegalArgumentException("Missing id for update");
        int id = Integer.parseInt(idStr);

        MonthlyNeed m = new MonthlyNeed();
        m.setId(id);
        m.setUserId(userId);
        m.setProduct(product);
        m.setPrice(new BigDecimal(priceStr));
        m.setQuantity(qtyStr != null && !qtyStr.isBlank() ? Integer.parseInt(qtyStr) : 1);
        m.setMonth(LocalDate.parse(monthStr + "-01"));
        m.setPurchased("true".equals(purchasedStr));
        m.setNote(note);
        needDao.update(m);

        resp.sendRedirect(req.getContextPath() + "/monthly-needs?month=" + monthStr);
    }
}