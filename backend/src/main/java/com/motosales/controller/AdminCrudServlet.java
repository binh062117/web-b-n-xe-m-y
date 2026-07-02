package com.motosales.controller;

import com.motosales.dao.AdminCrudDao;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet(name = "AdminCrudServlet", urlPatterns = "/admin/crud")
public class AdminCrudServlet extends HttpServlet {
    private static final Map<String, EntityConfig> ENTITIES = entities();
    private final AdminCrudDao dao = new AdminCrudDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        EntityConfig entity = entity(request, response);
        if (entity == null) {
            return;
        }
        try {
            int id = parseInt(request.getParameter("id"), 0);
            request.setAttribute("entities", ENTITIES);
            request.setAttribute("entityKey", entityKey(request));
            request.setAttribute("entity", entity);
            request.setAttribute("rows", dao.findAll(entity.tableName, entity.columns));
            request.setAttribute("editing", id > 0 ? dao.findById(entity.tableName, entity.columns, id) : null);
            request.getRequestDispatcher("/admin/generic-crud.jsp").forward(request, response);
        } catch (SQLException ex) {
            throw new ServletException("Cannot load admin CRUD", ex);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        EntityConfig entity = entity(request, response);
        if (entity == null) {
            return;
        }
        String key = entityKey(request);
        int id = parseInt(request.getParameter("id"), 0);
        try {
            if ("delete".equals(request.getParameter("action"))) {
                dao.delete(entity.tableName, id);
            } else if (id > 0) {
                dao.update(entity.tableName, entity.columns, values(request, entity.columns), id);
            } else {
                dao.insert(entity.tableName, entity.columns, values(request, entity.columns));
            }
            response.sendRedirect(request.getContextPath() + "/admin/crud?entity=" + key);
        } catch (SQLException ex) {
            throw new ServletException("Cannot save admin CRUD", ex);
        }
    }

    private EntityConfig entity(HttpServletRequest request, HttpServletResponse response) throws IOException {
        EntityConfig entity = ENTITIES.get(entityKey(request));
        if (entity == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
        return entity;
    }

    private String entityKey(HttpServletRequest request) {
        String key = request.getParameter("entity");
        return key == null || key.trim().isEmpty() ? "users" : key;
    }

    private Map<String, String> values(HttpServletRequest request, List<String> columns) {
        Map<String, String> values = new LinkedHashMap<>();
        for (String column : columns) {
            values.put(column, request.getParameter(column));
        }
        return values;
    }

    private int parseInt(String value, int fallback) {
        try {
            return value == null || value.trim().isEmpty() ? fallback : Integer.parseInt(value);
        } catch (NumberFormatException ex) {
            return fallback;
        }
    }

    private static Map<String, EntityConfig> entities() {
        Map<String, EntityConfig> map = new LinkedHashMap<>();
        map.put("users", new EntityConfig("User", "users", "full_name", "email", "password_hash", "role", "is_active"));
        map.put("roles", new EntityConfig("Role", "roles", "name", "description"));
        map.put("brands", new EntityConfig("Brand/Category", "brands", "name", "country", "is_active"));
        map.put("motorcycles", new EntityConfig("Product", "motorcycles", "brand_id", "model_name", "engine_capacity", "color", "price", "stock_quantity", "description", "image_url", "is_active"));
        map.put("orders", new EntityConfig("Order", "orders", "user_id", "total_amount", "status", "payment_status", "payment_provider", "appointment_date", "showroom_address", "note"));
        map.put("order_items", new EntityConfig("Order Detail", "order_items", "order_id", "motorcycle_id", "quantity", "unit_price"));
        map.put("vouchers", new EntityConfig("Voucher", "vouchers", "code", "discount_percent", "is_active", "expires_at"));
        map.put("reviews", new EntityConfig("Review", "reviews", "user_id", "motorcycle_id", "rating", "comment"));
        map.put("payments", new EntityConfig("Payment", "payments", "order_id", "provider", "amount", "status", "transaction_ref", "bank_code", "response_code"));
        map.put("shipments", new EntityConfig("Shipment", "shipments", "order_id", "showroom_id", "status", "scheduled_at", "delivered_at", "receiver_name", "receiver_phone"));
        map.put("notifications", new EntityConfig("Notification", "notifications", "user_id", "title", "content", "is_read"));
        map.put("blog_posts", new EntityConfig("Blog Post", "blog_posts", "title", "slug", "content", "author_id", "is_published"));
        return Collections.unmodifiableMap(map);
    }

    public static class EntityConfig {
        private final String label;
        private final String tableName;
        private final List<String> columns;

        EntityConfig(String label, String tableName, String... columns) {
            this.label = label;
            this.tableName = tableName;
            this.columns = Collections.unmodifiableList(Arrays.asList(columns));
        }

        public String getLabel() {
            return label;
        }

        public List<String> getColumns() {
            return columns;
        }
    }
}
