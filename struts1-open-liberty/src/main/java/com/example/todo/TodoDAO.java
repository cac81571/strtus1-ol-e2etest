package com.example.todo;

import net.ttddyy.dsproxy.listener.logging.SystemOutQueryLoggingListener;
import net.ttddyy.dsproxy.support.ProxyDataSourceBuilder;

import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Open Liberty の JNDI データソース (jdbc/TodoDS) を使った TODO の DB アクセス。
 * datasource-proxy で SQL を標準出力にログ出力（パラメータ埋め込みフォーマット）。
 */
public class TodoDAO {

    private static final String JNDI_NAME = "java:comp/env/jdbc/TodoDS";

    private static DataSource proxyDataSource;

    private static DataSource getDataSource() throws SQLException {
        try {
            InitialContext ctx = new InitialContext();
            DataSource real = (DataSource) ctx.lookup(JNDI_NAME);
            if (proxyDataSource == null) {
                SystemOutQueryLoggingListener listener = new SystemOutQueryLoggingListener();
                listener.setQueryLogEntryCreator(new InlinedSqlLogEntryCreator());
                proxyDataSource = ProxyDataSourceBuilder.create(real)
                        .listener(listener)
                        .build();
            }
            return proxyDataSource;
        } catch (NamingException e) {
            throw new SQLException("JNDI lookup failed: " + JNDI_NAME, e);
        }
    }

    public static Connection getConnection() throws SQLException {
        return getDataSource().getConnection();
    }

    /**
     * テーブルが無ければ作成（H2 Oracle モード互換の DDL）。
     */
    public static void initSchema() throws SQLException {
        Connection conn = getConnection();
        try {
            conn.createStatement().execute(
                    "CREATE TABLE IF NOT EXISTS todo (" +
                    " id INT AUTO_INCREMENT PRIMARY KEY," +
                    " title VARCHAR(500) NOT NULL," +
                    " done INT DEFAULT 0)");
        } finally {
            conn.close();
        }
    }

    public static List<Todo> findAll() throws SQLException {
        System.out.println("findAll Start");
        List<Todo> list = new ArrayList<Todo>();
        Connection conn = getConnection();
        try {
            PreparedStatement ps = conn.prepareStatement(
                    "SELECT id, title, done FROM todo ORDER BY id");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Todo t = new Todo();
                t.setId(rs.getInt("id"));
                t.setTitle(rs.getString("title"));
                t.setDone(rs.getInt("done") != 0);
                list.add(t);
            }
            rs.close();
            ps.close();
        } finally {
            conn.close();
        }
        System.out.println("findAll End");
        return list;
    }

    public static void insert(String title) throws SQLException {
        if (title == null || title.trim().isEmpty()) {
            return;
        }
        Connection conn = getConnection();
        try {
            PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO todo (title, done) VALUES (?, 0)");
            ps.setString(1, title.trim());
            ps.executeUpdate();
            ps.close();
        } finally {
            conn.close();
        }
    }

    public static void delete(int id) throws SQLException {
        Connection conn = getConnection();
        try {
            PreparedStatement ps = conn.prepareStatement("DELETE FROM todo WHERE id = ?");
            ps.setInt(1, id);
            ps.executeUpdate();
            ps.close();
        } finally {
            conn.close();
        }
    }
}
