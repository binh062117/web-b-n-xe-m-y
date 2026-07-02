package com.motosales.dao;

import com.motosales.model.CartItem;
import com.motosales.model.Order;
import com.motosales.model.OrderItem;
import com.motosales.util.DatabaseConnection;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class OrderDao extends DaoSupport {
    public int createOrder(int userId, List<CartItem> cartItems, Timestamp appointmentDate,
            String showroomAddress, String note, String paymentProvider) throws SQLException {
        String orderSql = "INSERT INTO orders (user_id, total_amount, status, payment_status, payment_provider, "
                + "appointment_date, showroom_address, note) VALUES (?, ?, 'PENDING', 'PENDING', ?, ?, ?, ?)";
        String itemSql = "INSERT INTO order_items (order_id, motorcycle_id, quantity, unit_price) VALUES (?, ?, ?, ?)";
        String stockSql = "UPDATE motorcycles SET stock_quantity = stock_quantity - ? "
                + "WHERE id = ? AND stock_quantity >= ?";

        try (Connection connection = DatabaseConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                BigDecimal total = cartItems.stream()
                        .map(CartItem::getLineTotal)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
                int orderId;
                try (PreparedStatement orderStatement = connection.prepareStatement(orderSql, Statement.RETURN_GENERATED_KEYS)) {
                    bind(orderStatement, userId, total, paymentProvider, appointmentDate, showroomAddress, note);
                    orderStatement.executeUpdate();
                    try (ResultSet keys = orderStatement.getGeneratedKeys()) {
                        if (!keys.next()) {
                            throw new SQLException("Cannot read generated order id");
                        }
                        orderId = keys.getInt(1);
                    }
                }

                try (PreparedStatement itemStatement = connection.prepareStatement(itemSql);
                     PreparedStatement stockStatement = connection.prepareStatement(stockSql)) {
                    for (CartItem item : cartItems) {
                        bind(stockStatement, item.getQuantity(), item.getMotorcycle().getId(), item.getQuantity());
                        if (stockStatement.executeUpdate() == 0) {
                            throw new SQLException("Sản phẩm không đủ tồn kho: " + item.getMotorcycle().getModelName());
                        }
                        bind(itemStatement, orderId, item.getMotorcycle().getId(), item.getQuantity(), item.getMotorcycle().getPrice());
                        itemStatement.addBatch();
                    }
                    itemStatement.executeBatch();
                }

                createPayment(connection, orderId, paymentProvider, total, "PENDING", null, null, null);
                connection.commit();
                return orderId;
            } catch (SQLException ex) {
                connection.rollback();
                throw ex;
            } finally {
                connection.setAutoCommit(true);
            }
        }
    }

    public Order findById(int orderId) throws SQLException {
        String sql = "SELECT o.id, o.user_id, u.full_name, u.email, o.total_amount, o.status, "
                + "o.payment_status, o.payment_provider, o.appointment_date, o.showroom_address, o.note, o.created_at "
                + "FROM orders o INNER JOIN users u ON u.id = o.user_id WHERE o.id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, orderId);
            try (ResultSet rs = statement.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                Order order = mapOrder(rs);
                order.setItems(findItems(connection, orderId));
                return order;
            }
        }
    }

    public List<Order> findByUser(int userId) throws SQLException {
        String sql = "SELECT o.id, o.user_id, u.full_name, u.email, o.total_amount, o.status, "
                + "o.payment_status, o.payment_provider, o.appointment_date, o.showroom_address, o.note, o.created_at "
                + "FROM orders o INNER JOIN users u ON u.id = o.user_id WHERE o.user_id = ? ORDER BY o.created_at DESC";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            try (ResultSet rs = statement.executeQuery()) {
                List<Order> orders = new ArrayList<>();
                while (rs.next()) {
                    orders.add(mapOrder(rs));
                }
                return orders;
            }
        }
    }

    public void markPaymentResult(int orderId, String paymentStatus, String orderStatus,
            String transactionRef, String bankCode, String responseCode) throws SQLException {
        String orderSql = "UPDATE orders SET payment_status = ?, status = ? WHERE id = ?";
        try (Connection connection = DatabaseConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                try (PreparedStatement orderStatement = connection.prepareStatement(orderSql)) {
                    bind(orderStatement, paymentStatus, orderStatus, orderId);
                    orderStatement.executeUpdate();
                }
                String paymentSql = "UPDATE payments SET status = ?, transaction_ref = ?, bank_code = ?, response_code = ? "
                        + "WHERE order_id = ?";
                try (PreparedStatement paymentStatement = connection.prepareStatement(paymentSql)) {
                    bind(paymentStatement, paymentStatus, transactionRef, bankCode, responseCode, orderId);
                    paymentStatement.executeUpdate();
                }
                connection.commit();
            } catch (SQLException ex) {
                connection.rollback();
                throw ex;
            } finally {
                connection.setAutoCommit(true);
            }
        }
    }

    private void createPayment(Connection connection, int orderId, String provider, BigDecimal amount, String status,
            String transactionRef, String bankCode, String responseCode) throws SQLException {
        String sql = "INSERT INTO payments (order_id, provider, amount, status, transaction_ref, bank_code, response_code) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            bind(statement, orderId, provider, amount, status, transactionRef, bankCode, responseCode);
            statement.executeUpdate();
        }
    }

    private List<OrderItem> findItems(Connection connection, int orderId) throws SQLException {
        String sql = "SELECT oi.id, oi.order_id, oi.motorcycle_id, b.name + ' ' + m.model_name AS product_name, "
                + "oi.quantity, oi.unit_price FROM order_items oi "
                + "INNER JOIN motorcycles m ON m.id = oi.motorcycle_id "
                + "INNER JOIN brands b ON b.id = m.brand_id WHERE oi.order_id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, orderId);
            try (ResultSet rs = statement.executeQuery()) {
                List<OrderItem> items = new ArrayList<>();
                while (rs.next()) {
                    OrderItem item = new OrderItem();
                    item.setId(rs.getInt("id"));
                    item.setOrderId(rs.getInt("order_id"));
                    item.setMotorcycleId(rs.getInt("motorcycle_id"));
                    item.setProductName(rs.getString("product_name"));
                    item.setQuantity(rs.getInt("quantity"));
                    item.setUnitPrice(rs.getBigDecimal("unit_price"));
                    items.add(item);
                }
                return items;
            }
        }
    }

    private Order mapOrder(ResultSet rs) throws SQLException {
        Order order = new Order();
        order.setId(rs.getInt("id"));
        order.setUserId(rs.getInt("user_id"));
        order.setCustomerName(rs.getString("full_name"));
        order.setCustomerEmail(rs.getString("email"));
        order.setTotalAmount(rs.getBigDecimal("total_amount"));
        order.setStatus(rs.getString("status"));
        order.setPaymentStatus(rs.getString("payment_status"));
        order.setPaymentProvider(rs.getString("payment_provider"));
        order.setAppointmentDate(rs.getTimestamp("appointment_date"));
        order.setShowroomAddress(rs.getString("showroom_address"));
        order.setNote(rs.getString("note"));
        order.setCreatedAt(rs.getTimestamp("created_at"));
        return order;
    }
}
