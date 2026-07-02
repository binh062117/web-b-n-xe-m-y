package com.motosales.dao;

import com.motosales.util.DatabaseConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class AdminCrudDao {
    public List<Map<String, Object>> findAll(String tableName, List<String> columns) throws SQLException {
        String sql = "SELECT id, " + String.join(", ", columns) + " FROM " + tableName + " ORDER BY id DESC";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {
            return rows(rs);
        }
    }

    public Map<String, Object> findById(String tableName, List<String> columns, int id) throws SQLException {
        String sql = "SELECT id, " + String.join(", ", columns) + " FROM " + tableName + " WHERE id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet rs = statement.executeQuery()) {
                List<Map<String, Object>> rows = rows(rs);
                return rows.isEmpty() ? null : rows.get(0);
            }
        }
    }

    public void insert(String tableName, List<String> columns, Map<String, String> values) throws SQLException {
        String placeholders = String.join(", ", java.util.Collections.nCopies(columns.size(), "?"));
        String sql = "INSERT INTO " + tableName + " (" + String.join(", ", columns) + ") VALUES (" + placeholders + ")";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            bindValues(statement, columns, values);
            statement.executeUpdate();
        }
    }

    public void update(String tableName, List<String> columns, Map<String, String> values, int id) throws SQLException {
        List<String> assignments = new ArrayList<>();
        for (String column : columns) {
            assignments.add(column + " = ?");
        }
        String sql = "UPDATE " + tableName + " SET " + String.join(", ", assignments) + " WHERE id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            bindValues(statement, columns, values);
            statement.setInt(columns.size() + 1, id);
            statement.executeUpdate();
        }
    }

    public void delete(String tableName, int id) throws SQLException {
        String sql = "DELETE FROM " + tableName + " WHERE id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            statement.executeUpdate();
        }
    }

    private void bindValues(PreparedStatement statement, List<String> columns, Map<String, String> values)
            throws SQLException {
        for (int i = 0; i < columns.size(); i++) {
            String value = values.get(columns.get(i));
            if (value == null || value.trim().isEmpty()) {
                statement.setObject(i + 1, null);
            } else {
                statement.setString(i + 1, value.trim());
            }
        }
    }

    private List<Map<String, Object>> rows(ResultSet rs) throws SQLException {
        List<Map<String, Object>> rows = new ArrayList<>();
        ResultSetMetaData meta = rs.getMetaData();
        while (rs.next()) {
            Map<String, Object> row = new LinkedHashMap<>();
            for (int i = 1; i <= meta.getColumnCount(); i++) {
                row.put(meta.getColumnLabel(i), rs.getObject(i));
            }
            rows.add(row);
        }
        return rows;
    }
}
