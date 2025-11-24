package com.financeapp.dao;

import com.financeapp.model.Contribution;
import com.financeapp.util.DBUtil;

import javax.sql.DataSource;
import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ContributionDAO {
    private final DataSource ds = DBUtil.getDataSource();
    private final GoalDAO goalDAO = new GoalDAO();

    /**
     * Creates a contribution and atomically increments the saved_amount on the associated goal.
     * Uses a single DB transaction.
     */
    public Contribution create(Contribution cmt) throws SQLException {
        String insert = "INSERT INTO contributions (goal_id, amount, note, created_at) VALUES (?, ?, ?, ?)";
        try (Connection c = ds.getConnection()) {
            boolean previousAuto = c.getAutoCommit();
            c.setAutoCommit(false);
            try (PreparedStatement ps = c.prepareStatement(insert, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, cmt.getGoalId());
                ps.setBigDecimal(2, cmt.getAmount());
                ps.setString(3, cmt.getNote());
                ps.setTimestamp(4, Timestamp.valueOf(cmt.getCreatedAt() != null ? cmt.getCreatedAt() : LocalDateTime.now()));
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) cmt.setId(keys.getInt(1));
                }
                // update goal saved_amount
                goalDAO.incrementSavedAmount(c, cmt.getGoalId(), cmt.getAmount());
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw e;
            } finally {
                c.setAutoCommit(previousAuto);
            }
        }
        return cmt;
    }

    public List<Contribution> findByGoalId(int goalId) throws SQLException {
        String sql = "SELECT id, goal_id, amount, note, created_at FROM contributions WHERE goal_id = ? ORDER BY created_at DESC";
        List<Contribution> list = new ArrayList<>();
        try (Connection c = ds.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, goalId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Contribution ct = new Contribution();
                    ct.setId(rs.getInt("id"));
                    ct.setGoalId(rs.getInt("goal_id"));
                    ct.setAmount(rs.getBigDecimal("amount"));
                    ct.setNote(rs.getString("note"));
                    Timestamp ts = rs.getTimestamp("created_at");
                    if (ts != null) ct.setCreatedAt(ts.toLocalDateTime());
                    list.add(ct);
                }
            }
        }
        return list;
    }
}