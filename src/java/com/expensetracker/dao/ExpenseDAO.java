package com.expensetracker.dao;

import com.expensetracker.model.Expense;
import com.expensetracker.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * ExpenseDAO - Data Access Object for the expenses table.
 * Handles all MySQL CRUD operations using JDBC.
 */
public class ExpenseDAO {

    private static final String SELECT_COLS =
        "SELECT id, title, amount, category, expense_date, payment_method, notes, created_at, updated_at FROM expenses";

    /**
     * Get all expenses, ordered by date descending.
     */
    public List<Expense> getAllExpenses() {
        List<Expense> expenses = new ArrayList<>();
        String sql = SELECT_COLS + " ORDER BY expense_date DESC, id DESC";
        Connection conn = null;

        try {
            conn = DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                expenses.add(mapRow(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DatabaseConnection.closeConnection(conn);
        }
        return expenses;
    }

    /**
     * Get expenses with search, category filter, and pagination.
     */
    public List<Expense> getExpenses(String search, String category,
                                     String dateFrom, String dateTo,
                                     int page, int pageSize) {
        List<Expense> expenses = new ArrayList<>();
        StringBuilder sql = new StringBuilder(SELECT_COLS + " WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (search != null && !search.trim().isEmpty()) {
            sql.append(" AND (title LIKE ? OR notes LIKE ?)");
            params.add("%" + search.trim() + "%");
            params.add("%" + search.trim() + "%");
        }
        if (category != null && !category.trim().isEmpty()) {
            sql.append(" AND category = ?");
            params.add(category.trim());
        }
        if (dateFrom != null && !dateFrom.trim().isEmpty()) {
            sql.append(" AND expense_date >= ?");
            params.add(Date.valueOf(dateFrom.trim()));
        }
        if (dateTo != null && !dateTo.trim().isEmpty()) {
            sql.append(" AND expense_date <= ?");
            params.add(Date.valueOf(dateTo.trim()));
        }

        sql.append(" ORDER BY expense_date DESC, id DESC LIMIT ? OFFSET ?");
        params.add(pageSize);
        params.add((page - 1) * pageSize);

        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql.toString());
            for (int i = 0; i < params.size(); i++) {
                stmt.setObject(i + 1, params.get(i));
            }
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                expenses.add(mapRow(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DatabaseConnection.closeConnection(conn);
        }
        return expenses;
    }

    /**
     * Count expenses with filters (for pagination).
     */
    public int countExpenses(String search, String category,
                             String dateFrom, String dateTo) {
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM expenses WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (search != null && !search.trim().isEmpty()) {
            sql.append(" AND (title LIKE ? OR notes LIKE ?)");
            params.add("%" + search.trim() + "%");
            params.add("%" + search.trim() + "%");
        }
        if (category != null && !category.trim().isEmpty()) {
            sql.append(" AND category = ?");
            params.add(category.trim());
        }
        if (dateFrom != null && !dateFrom.trim().isEmpty()) {
            sql.append(" AND expense_date >= ?");
            params.add(Date.valueOf(dateFrom.trim()));
        }
        if (dateTo != null && !dateTo.trim().isEmpty()) {
            sql.append(" AND expense_date <= ?");
            params.add(Date.valueOf(dateTo.trim()));
        }

        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql.toString());
            for (int i = 0; i < params.size(); i++) {
                stmt.setObject(i + 1, params.get(i));
            }
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DatabaseConnection.closeConnection(conn);
        }
        return 0;
    }

    /**
     * Get a single expense by ID.
     */
    public Expense getExpenseById(int id) {
        String sql = SELECT_COLS + " WHERE id = ?";
        Connection conn = null;

        try {
            conn = DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return mapRow(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DatabaseConnection.closeConnection(conn);
        }
        return null;
    }

    /**
     * Create a new expense. Returns the generated ID.
     */
    public int createExpense(Expense expense) {
        String sql = "INSERT INTO expenses (title, amount, category, expense_date, payment_method, notes) VALUES (?, ?, ?, ?, ?, ?)";
        Connection conn = null;

        try {
            conn = DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            stmt.setString(1, expense.getTitle());
            stmt.setDouble(2, expense.getAmount());
            stmt.setString(3, expense.getCategory());
            stmt.setDate(4, expense.getExpenseDate());
            stmt.setString(5, expense.getPaymentMethod());
            stmt.setString(6, expense.getNotes());

            int rows = stmt.executeUpdate();
            if (rows > 0) {
                ResultSet keys = stmt.getGeneratedKeys();
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DatabaseConnection.closeConnection(conn);
        }
        return -1;
    }

    /**
     * Update an existing expense.
     */
    public boolean updateExpense(int id, Expense expense) {
        String sql = "UPDATE expenses SET title=?, amount=?, category=?, expense_date=?, payment_method=?, notes=? WHERE id=?";
        Connection conn = null;

        try {
            conn = DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, expense.getTitle());
            stmt.setDouble(2, expense.getAmount());
            stmt.setString(3, expense.getCategory());
            stmt.setDate(4, expense.getExpenseDate());
            stmt.setString(5, expense.getPaymentMethod());
            stmt.setString(6, expense.getNotes());
            stmt.setInt(7, id);

            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DatabaseConnection.closeConnection(conn);
        }
        return false;
    }

    /**
     * Delete an expense by ID.
     */
    public boolean deleteExpense(int id) {
        String sql = "DELETE FROM expenses WHERE id = ?";
        Connection conn = null;

        try {
            conn = DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DatabaseConnection.closeConnection(conn);
        }
        return false;
    }

    // ============ Dashboard & Reports Queries ============

    /**
     * Get total spending for the current month.
     */
    public double getMonthlyTotal() {
        String sql = "SELECT COALESCE(SUM(amount), 0) FROM expenses WHERE MONTH(expense_date) = MONTH(CURDATE()) AND YEAR(expense_date) = YEAR(CURDATE())";
        return executeDoubleQuery(sql);
    }

    /**
     * Get total spending for the previous month.
     */
    public double getPreviousMonthTotal() {
        String sql = "SELECT COALESCE(SUM(amount), 0) FROM expenses WHERE MONTH(expense_date) = MONTH(CURDATE() - INTERVAL 1 MONTH) AND YEAR(expense_date) = YEAR(CURDATE() - INTERVAL 1 MONTH)";
        return executeDoubleQuery(sql);
    }

    /**
     * Get count of expenses for the current month.
     */
    public int getMonthlyCount() {
        String sql = "SELECT COUNT(*) FROM expenses WHERE MONTH(expense_date) = MONTH(CURDATE()) AND YEAR(expense_date) = YEAR(CURDATE())";
        return executeIntQuery(sql);
    }

    /**
     * Get recent expenses (last 5).
     */
    public List<Expense> getRecentExpenses(int limit) {
        List<Expense> expenses = new ArrayList<>();
        String sql = SELECT_COLS + " ORDER BY expense_date DESC, id DESC LIMIT ?";
        Connection conn = null;

        try {
            conn = DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, limit);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                expenses.add(mapRow(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DatabaseConnection.closeConnection(conn);
        }
        return expenses;
    }

    /**
     * Get category-wise spending for the current month.
     */
    public List<Map<String, Object>> getCategoryBreakdown() {
        List<Map<String, Object>> result = new ArrayList<>();
        String sql = "SELECT category, SUM(amount) as total, COUNT(*) as count FROM expenses WHERE MONTH(expense_date) = MONTH(CURDATE()) AND YEAR(expense_date) = YEAR(CURDATE()) GROUP BY category ORDER BY total DESC";
        Connection conn = null;

        try {
            conn = DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Map<String, Object> map = new HashMap<>();
                map.put("category", rs.getString("category"));
                map.put("total", rs.getDouble("total"));
                map.put("count", rs.getInt("count"));
                result.add(map);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DatabaseConnection.closeConnection(conn);
        }
        return result;
    }

    /**
     * Get monthly spending trend (last 6 months).
     */
    public List<Map<String, Object>> getMonthlyTrend() {
        List<Map<String, Object>> result = new ArrayList<>();
        String sql = "SELECT DATE_FORMAT(expense_date, '%Y-%m') as month, SUM(amount) as total, COUNT(*) as count FROM expenses GROUP BY DATE_FORMAT(expense_date, '%Y-%m') ORDER BY month DESC LIMIT 6";
        Connection conn = null;

        try {
            conn = DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Map<String, Object> map = new HashMap<>();
                map.put("month", rs.getString("month"));
                map.put("total", rs.getDouble("total"));
                map.put("count", rs.getInt("count"));
                result.add(0, map); // reverse order for chronological
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DatabaseConnection.closeConnection(conn);
        }
        return result;
    }

    /**
     * Get payment method breakdown.
     */
    public List<Map<String, Object>> getPaymentMethodBreakdown() {
        List<Map<String, Object>> result = new ArrayList<>();
        String sql = "SELECT payment_method, SUM(amount) as total, COUNT(*) as count FROM expenses WHERE MONTH(expense_date) = MONTH(CURDATE()) AND YEAR(expense_date) = YEAR(CURDATE()) GROUP BY payment_method ORDER BY total DESC";
        Connection conn = null;

        try {
            conn = DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Map<String, Object> map = new HashMap<>();
                map.put("paymentMethod", rs.getString("payment_method"));
                map.put("total", rs.getDouble("total"));
                map.put("count", rs.getInt("count"));
                result.add(map);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DatabaseConnection.closeConnection(conn);
        }
        return result;
    }

    /**
     * Get daily spending for current month.
     */
    public List<Map<String, Object>> getDailySpending() {
        List<Map<String, Object>> result = new ArrayList<>();
        String sql = "SELECT expense_date, SUM(amount) as total FROM expenses WHERE MONTH(expense_date) = MONTH(CURDATE()) AND YEAR(expense_date) = YEAR(CURDATE()) GROUP BY expense_date ORDER BY expense_date";
        Connection conn = null;

        try {
            conn = DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Map<String, Object> map = new HashMap<>();
                map.put("date", rs.getDate("expense_date").toString());
                map.put("total", rs.getDouble("total"));
                result.add(map);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DatabaseConnection.closeConnection(conn);
        }
        return result;
    }

    // ============ Helper Methods ============

    private Expense mapRow(ResultSet rs) throws SQLException {
        Expense e = new Expense();
        e.setId(rs.getInt("id"));
        e.setTitle(rs.getString("title"));
        e.setAmount(rs.getDouble("amount"));
        e.setCategory(rs.getString("category"));
        e.setExpenseDate(rs.getDate("expense_date"));
        e.setPaymentMethod(rs.getString("payment_method"));
        e.setNotes(rs.getString("notes"));
        e.setCreatedAt(rs.getTimestamp("created_at"));
        e.setUpdatedAt(rs.getTimestamp("updated_at"));
        return e;
    }

    private double executeDoubleQuery(String sql) {
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getDouble(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DatabaseConnection.closeConnection(conn);
        }
        return 0;
    }

    private int executeIntQuery(String sql) {
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DatabaseConnection.closeConnection(conn);
        }
        return 0;
    }
}
