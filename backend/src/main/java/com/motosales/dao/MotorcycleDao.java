package com.motosales.dao;

import com.motosales.model.Motorcycle;
import com.motosales.util.DatabaseConnection;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MotorcycleDao extends DaoSupport {
    public List<Motorcycle> findFeatured() throws SQLException {
        String sql = "SELECT TOP 8 m.id, m.brand_id, b.name AS brand_name, m.model_name, m.engine_capacity, "
                + "m.color, m.price, m.stock_quantity, m.description, m.image_url, m.image_base64, m.image_content_type, m.is_active "
                + "FROM motorcycles m "
                + "INNER JOIN brands b ON b.id = m.brand_id "
                + "WHERE m.is_active = 1 "
                + "ORDER BY m.created_at DESC";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            List<Motorcycle> motorcycles = new ArrayList<>();
            while (resultSet.next()) {
                motorcycles.add(map(resultSet));
            }
            return motorcycles;
        }
    }

    public List<Motorcycle> search(String keyword, Integer brandId, BigDecimal minPrice, BigDecimal maxPrice)
            throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT m.id, m.brand_id, b.name AS brand_name, m.model_name, m.engine_capacity, "
                        + "m.color, m.price, m.stock_quantity, m.description, m.image_url, m.image_base64, m.image_content_type, m.is_active "
                        + "FROM motorcycles m "
                        + "INNER JOIN brands b ON b.id = m.brand_id "
                        + "WHERE m.is_active = 1");
        List<Object> params = new ArrayList<>();
        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append(" AND (m.model_name LIKE ? OR b.name LIKE ? OR m.engine_capacity LIKE ?)");
            String term = "%" + keyword.trim() + "%";
            params.add(term);
            params.add(term);
            params.add(term);
        }
        if (brandId != null && brandId > 0) {
            sql.append(" AND m.brand_id = ?");
            params.add(brandId);
        }
        if (minPrice != null) {
            sql.append(" AND m.price >= ?");
            params.add(minPrice);
        }
        if (maxPrice != null) {
            sql.append(" AND m.price <= ?");
            params.add(maxPrice);
        }
        sql.append(" ORDER BY m.created_at DESC");

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql.toString())) {
            bind(statement, params.toArray());
            try (ResultSet rs = statement.executeQuery()) {
                List<Motorcycle> motorcycles = new ArrayList<>();
                while (rs.next()) {
                    motorcycles.add(map(rs));
                }
                return motorcycles;
            }
        }
    }

    public List<Motorcycle> findAllForAdmin() throws SQLException {
        String sql = "SELECT m.id, m.brand_id, b.name AS brand_name, m.model_name, m.engine_capacity, "
                + "m.color, m.price, m.stock_quantity, m.description, m.image_url, m.image_base64, m.image_content_type, m.is_active "
                + "FROM motorcycles m "
                + "INNER JOIN brands b ON b.id = m.brand_id "
                + "ORDER BY m.created_at DESC";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {
            List<Motorcycle> motorcycles = new ArrayList<>();
            while (rs.next()) {
                motorcycles.add(map(rs));
            }
            return motorcycles;
        }
    }

    public Motorcycle findById(int id) throws SQLException {
        String sql = "SELECT m.id, m.brand_id, b.name AS brand_name, m.model_name, m.engine_capacity, "
                + "m.color, m.price, m.stock_quantity, m.description, m.image_url, m.image_base64, m.image_content_type, m.is_active "
                + "FROM motorcycles m "
                + "INNER JOIN brands b ON b.id = m.brand_id "
                + "WHERE m.id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    public void save(Motorcycle motorcycle) throws SQLException {
        boolean update = motorcycle.getId() > 0;
        String sql = update
                ? "UPDATE motorcycles "
                        + "SET brand_id = ?, model_name = ?, engine_capacity = ?, color = ?, price = ?, "
                        + "stock_quantity = ?, description = ?, image_url = ?, image_base64 = ?, image_content_type = ?, is_active = ? "
                        + "WHERE id = ?"
                : "INSERT INTO motorcycles "
                        + "(brand_id, model_name, engine_capacity, color, price, stock_quantity, description, image_url, image_base64, image_content_type, is_active) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            Object[] values = {
                    motorcycle.getBrandId(),
                    motorcycle.getModelName(),
                    motorcycle.getEngineCapacity(),
                    motorcycle.getColor(),
                    motorcycle.getPrice(),
                    motorcycle.getStockQuantity(),
                    motorcycle.getDescription(),
                    motorcycle.getImageUrl(),
                    motorcycle.getImageBase64(),
                    motorcycle.getImageContentType(),
                    motorcycle.isActive()
            };
            if (update) {
                bind(statement, values[0], values[1], values[2], values[3], values[4], values[5],
                        values[6], values[7], values[8], values[9], values[10], motorcycle.getId());
            } else {
                bind(statement, values);
            }
            statement.executeUpdate();
        }
    }

    public void softDelete(int id) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement("UPDATE motorcycles SET is_active = 0 WHERE id = ?")) {
            statement.setInt(1, id);
            statement.executeUpdate();
        }
    }

    private Motorcycle map(ResultSet resultSet) throws SQLException {
        Motorcycle motorcycle = new Motorcycle();
        motorcycle.setId(resultSet.getInt("id"));
        motorcycle.setBrandId(resultSet.getInt("brand_id"));
        motorcycle.setBrandName(resultSet.getString("brand_name"));
        motorcycle.setModelName(resultSet.getString("model_name"));
        motorcycle.setEngineCapacity(resultSet.getString("engine_capacity"));
        motorcycle.setColor(resultSet.getString("color"));
        motorcycle.setPrice(resultSet.getBigDecimal("price"));
        motorcycle.setStockQuantity(resultSet.getInt("stock_quantity"));
        motorcycle.setDescription(resultSet.getString("description"));
        motorcycle.setImageUrl(resultSet.getString("image_url"));
        motorcycle.setImageBase64(resultSet.getString("image_base64"));
        motorcycle.setImageContentType(resultSet.getString("image_content_type"));
        motorcycle.setActive(resultSet.getBoolean("is_active"));
        return motorcycle;
    }
}
