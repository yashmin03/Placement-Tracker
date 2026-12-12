package com.placement;

import java.io.IOException;
import java.sql.*;

public final class Db {
    private static final String URL = "jdbc:h2:mem:placement;DB_CLOSE_DELAY=-1";
    private Db() {}

    public static Connection conn() throws SQLException {
        return DriverManager.getConnection(URL, "sa", "");
    }

    /** Runs schema.sql (DDL + seed data) once at startup. */
    public static void init() throws SQLException, IOException {
        String sql;
        try (var in = Db.class.getResourceAsStream("/schema.sql")) {
            sql = new String(in.readAllBytes());
        }
        try (Connection c = conn(); Statement st = c.createStatement()) {
            for (String part : sql.split(";")) {
                if (!part.isBlank()) st.execute(part);
            }
        }
    }
}
