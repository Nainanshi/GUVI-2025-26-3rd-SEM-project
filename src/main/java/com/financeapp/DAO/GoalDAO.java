package com.financeapp.dao;

import com.financeapp.model.Goal;
import com.financeapp.util.DBUtil;

import javax.sql.DataSource;
import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class GoalDAO {
    private final DataSource ds = DBUtil.getDataSource();

    public Goal create(Goal g) throws SQLException {
        String sql = "INSERT INTO goals (user_id, name, description, target_amount, saved_amount, target_date, type, created_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection c = ds.getConnection(); PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, g.getUserId());
            ps.setString(2, g.getName());
            ps.setString(3, g.getDescription());
            ps.setBigDecimal(4, g.getTargetAmount());
            ps.setBigDecimal(5, g.getSavedAmount() != null ? g.getSavedAmount() : BigDecimal.ZERO);
            if (g.getTargetDate() != null) ps.setDate(6, Date.valueOf(g.getTargetDate())); else ps.setNull(6, Types.DATE);
            ps.setString(7, g.getType());
            ps.setTimestamp(8, Timestamp.valueOf(g.getCreatedAt() != null ? g.getCreatedAt() : LocalDateTime.now()));
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) g.setId(keys.getInt(1));
            }
        }
        return g;
    }

    public List<Goal> findByUserId(int userId) throws SQLException {
        String sql = "SELECT id, user_id, name, description, target_amount, saved_amount, target_date, type, created_at FROM goals WHERE user_id = ? ORDER BY created_at DESC";
        List<Goal> list = new ArrayList<>();
        try (Connection c = ds.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Goal g = new Goal();
                    g.setId(rs.getInt("id"));
                    g.setUserId(rs.getInt("user_id"));
                    g.setName(rs.getString("name"));
                    g.setDescription(rs.getString("description"));
                    g.setTargetAmount(rs.getBigDecimal("target_amount"));
                    g.setSavedAmount(rs.getBigDecimal("saved_amount"));
                    Date td = rs.getDate("target_date");
                    if (td != null) g.setTargetDate(td.toLocalDate());
                    g.setType(rs.getString("type"));
                    Timestamp ts = rs.getTimestamp("created_at");
                    if (ts != null) g.setCreatedAt(ts.toLocalDateTime());
                    list.add(g);
                }
            }
        }
        return list;
    }

    public Goal findById(int id) throws SQLException {
        String sql = "SELECT id, user_id, name, description, target_amount, saved_amount, target_date, type, created_at FROM goals WHERE id = ?";
        try (Connection c = ds.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Goal g = new Goal();
                    g.setId(rs.getInt("id"));
                    g.setUserId(rs.getInt("user_id"));
                    g.setName(rs.getString("name"));
                    g.setDescription(rs.getString("description"));
                    g.setTargetAmount(rs.getBigDecimal("target_amount"));
                    g.setSavedAmount(rs.getBigDecimal("saved_amount"));
                    Date td = rs.getDate("target_date");
                    if (td != null) g.setTargetDate(td.toLocalDate());
                    g.setType(rs.getString("type"));
                    Timestamp ts = rs.getTimestamp("created_at");
                    if (ts != null) g.setCreatedAt(ts.toLocalDateTime());
                    return g;
                }
            }
        }
        return null;
    }

    public void incrementSavedAmount(Connection c, int goalId, BigDecimal amount) throws SQLException {
        String sql = "UPDATE goals SET saved_amount = saved_amount + ? WHERE id = ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setBigDecimal(1, amount);
            ps.setInt(2, goalId);
            ps.executeUpdate();
        }
    }
}