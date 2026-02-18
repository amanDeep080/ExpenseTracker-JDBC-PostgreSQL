package com.example.demo.dao;

import com.example.demo.db.DB;
import com.example.demo.model.Expense;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ExpenseDao {

    public boolean addExpense(Expense e) {
        String sql = "INSERT INTO expenses(user_id, expense_date, category, amount, note) VALUES(?,?,?,?,?)";
        try (Connection con = DB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, e.getUserId());
            ps.setDate(2, Date.valueOf(e.getDate()));
            ps.setString(3, e.getCategory());
            ps.setBigDecimal(4, java.math.BigDecimal.valueOf(e.getAmount()));

            // handle null note safely
            if (e.getNote() == null || e.getNote().isBlank()) {
                ps.setNull(5, Types.VARCHAR);
            } else {
                ps.setString(5, e.getNote());
            }

            ps.executeUpdate();
            return true;

        } catch (SQLException ex) {
            System.out.println("DB error: " + ex.getMessage());
            return false;
        }
    }

    public boolean updateExpense(int expenseId, int userId, String category, double amount, String note) {
        String sql = "UPDATE expenses SET category=?, amount=?, note=? WHERE id=? AND user_id=?";
        try (Connection con = DB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, category);
            ps.setBigDecimal(2, java.math.BigDecimal.valueOf(amount));

            // handle null note safely
            if (note == null || note.isBlank()) {
                ps.setNull(3, Types.VARCHAR);
            } else {
                ps.setString(3, note);
            }

            ps.setInt(4, expenseId);
            ps.setInt(5, userId);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("DB error: " + e.getMessage());
            return false;
        }
    }

    public boolean deleteExpense(int expenseId, int userId) {
        String sql = "DELETE FROM expenses WHERE id=? AND user_id=?";
        try (Connection con = DB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, expenseId);
            ps.setInt(2, userId);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("DB error: " + e.getMessage());
            return false;
        }
    }

    // Keeping your same behavior (prints)
    public void categoryTotals(int userId) {
        String sql = """
            SELECT category, COALESCE(SUM(amount), 0) AS total
            FROM expenses
            WHERE user_id=?
            GROUP BY category
            ORDER BY total DESC
        """;

        try (Connection con = DB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    System.out.println(
                            rs.getString("category") + " → ₹" +
                            rs.getBigDecimal("total")
                    );
                }
            }

        } catch (SQLException e) {
            System.out.println("DB error: " + e.getMessage());
        }
    }

    public List<Expense> getAllExpenses(int userId) {
        String sql = """
            SELECT id, expense_date, category, amount, note
            FROM expenses
            WHERE user_id=?
            ORDER BY expense_date DESC, id DESC
        """;

        List<Expense> list = new ArrayList<>();

        try (Connection con = DB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Expense(
                            rs.getInt("id"),
                            userId,
                            rs.getDate("expense_date").toLocalDate(),
                            rs.getString("category"),
                            rs.getBigDecimal("amount").doubleValue(),
                            rs.getString("note")
                    ));
                }
            }
        } catch (SQLException e) {
            System.out.println("DB error: " + e.getMessage());
        }
        return list;
    }

    public List<Expense> filterByCategory(int userId, String category) {
        String sql = """
            SELECT id, expense_date, category, amount, note
            FROM expenses
            WHERE user_id=? AND LOWER(category)=LOWER(?)
            ORDER BY expense_date DESC, id DESC
        """;

        List<Expense> list = new ArrayList<>();

        try (Connection con = DB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.setString(2, category);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Expense(
                            rs.getInt("id"),
                            userId,
                            rs.getDate("expense_date").toLocalDate(),
                            rs.getString("category"),
                            rs.getBigDecimal("amount").doubleValue(),
                            rs.getString("note")
                    ));
                }
            }
        } catch (SQLException e) {
            System.out.println("DB error: " + e.getMessage());
        }
        return list;
    }

    public double monthlyTotal(int userId, int year, int month) {
        String sql = """
            SELECT COALESCE(SUM(amount), 0) AS total
            FROM expenses
            WHERE user_id = ?
              AND EXTRACT(YEAR FROM expense_date) = ?
              AND EXTRACT(MONTH FROM expense_date) = ?
        """;

        try (Connection con = DB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.setInt(2, year);
            ps.setInt(3, month);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getBigDecimal("total").doubleValue();
                }
            }
        } catch (SQLException e) {
            System.out.println("DB error: " + e.getMessage());
        }
        return 0;
    }
}
