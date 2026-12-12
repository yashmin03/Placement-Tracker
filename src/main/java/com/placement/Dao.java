package com.placement;

import java.math.BigDecimal;
import java.sql.*;
import java.util.*;

/** Data access layer using JDBC PreparedStatements (prevents SQL injection). */
public final class Dao {
    private Dao() {}

    public static List<Map<String, Object>> query(String sql, Object... args) throws SQLException {
        List<Map<String, Object>> rows = new ArrayList<>();
        try (Connection c = Db.conn(); PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < args.length; i++) ps.setObject(i + 1, args[i]);
            try (ResultSet rs = ps.executeQuery()) {
                ResultSetMetaData md = rs.getMetaData();
                while (rs.next()) {
                    Map<String, Object> row = new LinkedHashMap<>();
                    for (int i = 1; i <= md.getColumnCount(); i++) {
                        row.put(md.getColumnLabel(i).toLowerCase(), rs.getObject(i));
                    }
                    rows.add(row);
                }
            }
        }
        return rows;
    }

    public static List<Map<String, Object>> applications() throws SQLException {
        return query("SELECT a.id, s.name AS student, c.name AS company, a.status, a.applied_on "
            + "FROM applications a JOIN students s ON s.id = a.student_id "
            + "JOIN companies c ON c.id = a.company_id ORDER BY a.id");
    }

    /** Company-wise stats: GROUP BY, CASE, LEFT JOIN and a RANK() window function. */
    public static List<Map<String, Object>> stats() throws SQLException {
        return query("SELECT c.name AS company, COUNT(a.id) AS applicants, "
            + "SUM(CASE WHEN a.status = 'SHORTLISTED' THEN 1 ELSE 0 END) AS shortlisted, "
            + "RANK() OVER (ORDER BY COUNT(a.id) DESC) AS popularity "
            + "FROM companies c LEFT JOIN applications a ON a.company_id = c.id "
            + "GROUP BY c.name ORDER BY popularity");
    }

    /** Applies for a company after validating the CGPA eligibility rule. */
    public static void apply(int studentId, int companyId) throws SQLException, EligibilityException {
        try (Connection c = Db.conn()) {
            BigDecimal cgpa, min;
            try (PreparedStatement ps = c.prepareStatement(
                    "SELECT s.cgpa, c.min_cgpa FROM students s, companies c WHERE s.id = ? AND c.id = ?")) {
                ps.setInt(1, studentId);
                ps.setInt(2, companyId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) throw new NoSuchElementException("Unknown student or company");
                    cgpa = rs.getBigDecimal(1);
                    min = rs.getBigDecimal(2);
                }
            }
            if (cgpa.compareTo(min) < 0) {
                throw new EligibilityException("CGPA " + cgpa + " is below the required " + min);
            }
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO applications (student_id, company_id) VALUES (?, ?)")) {
                ps.setInt(1, studentId);
                ps.setInt(2, companyId);
                ps.executeUpdate();
            } catch (SQLException e) {
                if ("23505".equals(e.getSQLState())) throw new EligibilityException("Already applied");
                throw e;
            }
        }
    }

    public static void updateStatus(int applicationId, String status) throws SQLException {
        try (Connection c = Db.conn();
             PreparedStatement ps = c.prepareStatement("UPDATE applications SET status = ? WHERE id = ?")) {
            ps.setString(1, status);
            ps.setInt(2, applicationId);
            ps.executeUpdate();
        }
    }
}
