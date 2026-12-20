package ru.krrr.data;

import org.apache.commons.dbutils.QueryRunner;
import org.apache.commons.dbutils.handlers.MapHandler;
import org.apache.commons.dbutils.handlers.MapListHandler;
import org.apache.commons.dbutils.handlers.ScalarHandler;
import java.sql.*;
import java.util.List;
import java.util.Map;

public class Db {
    private static Connection conn() throws SQLException {
        return DriverManager.getConnection(
            System.getProperty("db.url"),
            System.getProperty("db.user"),
            System.getProperty("db.pass"));
    }

    public static long count(String table) {
        try (Connection c = conn()) {
            return new QueryRunner().query(c, "select count(*) from " + table, new ScalarHandler<Long>());
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    public static long countByStatus(String table, String status) {
        try (Connection c = conn()) {
            return new QueryRunner().query(c,
                "select count(*) from " + table + " where status = ?", new ScalarHandler<Long>(), status);
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    public static List<Map<String, Object>> all(String table) {
        try (Connection c = conn()) {
            return new QueryRunner().query(c, "select * from " + table, new MapListHandler());
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    public static Map<String, Object> last(String table) {
        try (Connection c = conn()) {
            return new QueryRunner().query(c,
                "select * from " + table + " order by created desc limit 1", new MapHandler());
        } catch (SQLException e) { throw new RuntimeException(e); }
    }
}