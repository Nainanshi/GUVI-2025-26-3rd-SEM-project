package main.java.com.financeapp.DAO;

import com.financeapp.model.MonthlyNeed;
import com.financeapp.util.DBUtil;

import javax.sql.DataSource;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class MonthlyNeedDAO {
    private final DataSource ds = DBUtil.getDataSource();

    public MonthlyNeed create(MonthlyNeed m) throws SQLException {
        String sql = "INSERT INTO monthly_needs (user_id, product, price, quantity, month, purchased, note, created_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection c = ds.getConnection(); PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, m.getUserId());
            ps.setString(2, m.getProduct());
            ps.setBigDecimal(3, m.getPrice());
            ps.setInt(4, m.getQuantity());
            ps.setDate(5, Date.valueOf(m.getMonth()));
            ps.setBoolean(6, m.isPurchased());
            ps.setString(7, m.getNote());
            ps.setTimestamp(8, Timestamp.valueOf(m.getCreatedAt() != null ? m.getCreatedAt() : LocalDateTime.now()));
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) m.setId(keys.getInt(1));
            }
        }
        return m;
    }

    public List<MonthlyNeed> findByUserAndMonth(int userId, LocalDate monthFirstDay) throws SQLException {
        String sql = "SELECT id, user_id, product, price, quantity, month, purchased, note, created_at FROM monthly_needs WHERE user_id = ? AND month = ? ORDER BY purchased ASC, created_at DESC";
        List<MonthlyNeed> list = new ArrayList<>();
        try (Connection c = ds.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setDate(2, Date.valueOf(monthFirstDay));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    MonthlyNeed m = new MonthlyNeed();
                    m.setId(rs.getInt("id"));
                    m.setUserId(rs.getInt("user_id"));
                    m.setProduct(rs.getString("product"));
                    m.setPrice(rs.getBigDecimal("price"));
                    m.setQuantity(rs.getInt("quantity"));
                    Date d = rs.getDate("month");
                    if (d != null) m.setMonth(d.toLocalDate());
                    m.setPurchased(rs.getBoolean("purchased"));
                    m.setNote(rs.getString("note"));
                    Timestamp ts = rs.getTimestamp("created_at");
                    if (ts != null) m.setCreatedAt(ts.toLocalDateTime());
                    list.add(m);
                }
            }
        }
        return list;
    }

    public void updatePurchased(int id, boolean purchased) throws SQLException {
        String sql = "UPDATE monthly_needs SET purchased = ? WHERE id = ?";
        try (Connection c = ds.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setBoolean(1, purchased);
            ps.setInt(2, id);
            ps.executeUpdate();
        }
    }

    public void update(MonthlyNeed m) throws SQLException {
        String sql = "UPDATE monthly_needs SET product = ?, price = ?, quantity = ?, month = ?, purchased = ?, note = ? WHERE id = ?";
        try (Connection c = ds.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, m.getProduct());
            ps.setBigDecimal(2, m.getPrice());
            ps.setInt(3, m.getQuantity());
            ps.setDate(4, Date.valueOf(m.getMonth()));
            ps.setBoolean(5, m.isPurchased());
            ps.setString(6, m.getNote());
            ps.setInt(7, m.getId());
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM monthly_needs WHERE id = ?";
        try (Connection c = ds.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}