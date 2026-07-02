package com.motosales.dao;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.SQLException;

abstract class DaoSupport {
    protected void bind(PreparedStatement statement, Object... values) throws SQLException {
        for (int i = 0; i < values.length; i++) {
            Object value = values[i];
            int index = i + 1;
            if (value instanceof Integer) {
                statement.setInt(index, (Integer) value);
            } else if (value instanceof Long) {
                statement.setLong(index, (Long) value);
            } else if (value instanceof BigDecimal) {
                statement.setBigDecimal(index, (BigDecimal) value);
            } else if (value instanceof Boolean) {
                statement.setBoolean(index, (Boolean) value);
            } else {
                statement.setString(index, value == null ? null : value.toString());
            }
        }
    }
}
