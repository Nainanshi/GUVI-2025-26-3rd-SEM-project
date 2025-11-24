package com.financeapp.dao;

import com.financeapp.model.MonthlySummary;
import com.financeapp.util.DBUtil;

import javax.sql.DataSource;
import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class YearlySummaryDAO {
    private final DataSource ds = DBUtil.getDataSource();

    /**
     * Returns MonthlySummary entries for months Jan..Dec of the given year for the given user.
     * totalSavings comes from contributions (joined to goals to filter by user).
     * totalExpenditure comes from monthly_needs (only purchased items).
     */
    public List<MonthlySummary> getMonthlySummaries(int userId, int year) throws SQLException {
        // Initialize arrays for 12 months (index 1..12)
        BigDecimal[] savings = new BigDecimal[13];
        BigDecimal[] expenditure = new BigDecimal[13];
        for (int i = 1; i <= 12; i++) {
            savings[i] = BigDecimal.ZERO;
            expenditure[i] = BigDecimal.ZERO;
        }

        // Aggregate savings: contributions joined with goals to ensure user owns the goal
        String sqlSavings = ""
            + "SELECT MONTH(c.created_at) AS m, SUM(c.amount) AS total "
            + "FROM contributions c "
            + "JOIN goals g ON c.goal_id = g.id "
            + "WHERE g.user_id = ? AND YEAR(c.created_at) = ? "
            + "GROUP BY MONTH(c.created_at)";

        try (Connection conn = ds.getConnection();
             PreparedStatement ps = conn.prepareStatement(sqlSavings)) {
            ps.setInt(1, userId);
            ps.setInt(2, year);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int m = rs.getInt("m");
                    BigDecimal t = rs.getBigDecimal("total");
                    if (m >= 1 && m <= 12 && t != null) savings[m] = t;
                }
            }
        }

        // Aggregate expenditures: purchased monthly_needs by month field
        String sqlExp = ""
            + "SELECT MONTH(month) AS m, SUM(price * quantity) AS total "
            + "FROM monthly_needs "
            + "WHERE user_id = ? AND purchased = TRUE AND YEAR(month) = ? "
            + "GROUP BY MONTH(month)";

        try (Connection conn = ds.getConnection();
             PreparedStatement ps = conn.prepareStatement(sqlExp)) {
            ps.setInt(1, userId);
            ps.setInt(2, year);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int m = rs.getInt("m");
                    BigDecimal t = rs.getBigDecimal("total");
                    if (m >= 1 && m <= 12 && t != null) expenditure[m] = t;
                }
            }
        }

        // Build result list for months 1..12 (as LocalDate year-month-01)
        List<MonthlySummary> result = new ArrayList<>(12);
        for (int m = 1; m <= 12; m++) {
            LocalDate monthDate = LocalDate.of(year, m, 1);
            MonthlySummary ms = new MonthlySummary(monthDate, savings[m], expenditure[m]);
            result.add(ms);
        }
        return result;
    }
}