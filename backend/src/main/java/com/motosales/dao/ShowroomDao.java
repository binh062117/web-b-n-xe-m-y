package com.motosales.dao;

import com.motosales.model.Showroom;
import com.motosales.util.DatabaseConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ShowroomDao extends DaoSupport {
    public List<Showroom> findActive() throws SQLException {
        String sql = "SELECT id, name, address, phone FROM showrooms WHERE is_active = 1 ORDER BY name";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {
            List<Showroom> showrooms = new ArrayList<>();
            while (rs.next()) {
                showrooms.add(map(rs));
            }
            return showrooms;
        }
    }

    public Showroom findById(int id) throws SQLException {
        String sql = "SELECT id, name, address, phone FROM showrooms WHERE id = ? AND is_active = 1";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    private Showroom map(ResultSet rs) throws SQLException {
        Showroom showroom = new Showroom();
        showroom.setId(rs.getInt("id"));
        showroom.setName(rs.getString("name"));
        showroom.setAddress(rs.getString("address"));
        showroom.setPhone(rs.getString("phone"));
        return showroom;
    }
}
