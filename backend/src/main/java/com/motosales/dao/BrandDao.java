package com.motosales.dao;

import com.motosales.model.Brand;
import com.motosales.util.DatabaseConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class BrandDao extends DaoSupport {
    public List<Brand> findAll(boolean includeInactive) throws SQLException {
        String sql = "SELECT id, name, country, is_active FROM brands"
                + (includeInactive ? "" : " WHERE is_active = 1")
                + " ORDER BY name";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {
            List<Brand> brands = new ArrayList<>();
            while (rs.next()) {
                brands.add(map(rs));
            }
            return brands;
        }
    }

    public Brand findById(int id) throws SQLException {
        String sql = "SELECT id, name, country, is_active FROM brands WHERE id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    public void save(Brand brand) throws SQLException {
        boolean update = brand.getId() > 0;
        String sql = update
                ? "UPDATE brands SET name = ?, country = ?, is_active = ? WHERE id = ?"
                : "INSERT INTO brands (name, country, is_active) VALUES (?, ?, ?)";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            if (update) {
                bind(statement, brand.getName(), brand.getCountry(), brand.isActive(), brand.getId());
            } else {
                bind(statement, brand.getName(), brand.getCountry(), brand.isActive());
            }
            statement.executeUpdate();
        }
    }

    public void softDelete(int id) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement("UPDATE brands SET is_active = 0 WHERE id = ?")) {
            statement.setInt(1, id);
            statement.executeUpdate();
        }
    }

    private Brand map(ResultSet rs) throws SQLException {
        Brand brand = new Brand();
        brand.setId(rs.getInt("id"));
        brand.setName(rs.getString("name"));
        brand.setCountry(rs.getString("country"));
        brand.setActive(rs.getBoolean("is_active"));
        return brand;
    }
}
