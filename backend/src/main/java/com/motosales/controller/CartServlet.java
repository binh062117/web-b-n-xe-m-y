package com.motosales.controller;

import com.motosales.dao.MotorcycleDao;
import com.motosales.model.CartItem;
import com.motosales.model.Motorcycle;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet(name = "CartServlet", urlPatterns = "/cart")
public class CartServlet extends HttpServlet {
    private final MotorcycleDao motorcycleDao = new MotorcycleDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        exposeCart(request);
        request.getRequestDispatcher("/cart.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");
        int motorcycleId = parseInt(request.getParameter("motorcycleId"), 0);
        Map<Integer, CartItem> cart = cart(request);
        try {
            if ("remove".equals(action)) {
                cart.remove(motorcycleId);
            } else if ("update".equals(action)) {
                int quantity = Math.max(1, parseInt(request.getParameter("quantity"), 1));
                CartItem item = cart.get(motorcycleId);
                if (item != null) {
                    item.setQuantity(quantity);
                }
            } else {
                Motorcycle motorcycle = motorcycleDao.findById(motorcycleId);
                if (motorcycle != null && motorcycle.isActive()) {
                    int quantity = Math.max(1, parseInt(request.getParameter("quantity"), 1));
                    CartItem item = cart.get(motorcycleId);
                    if (item == null) {
                        cart.put(motorcycleId, new CartItem(motorcycle, quantity));
                    } else {
                        item.setQuantity(item.getQuantity() + quantity);
                    }
                }
            }
        } catch (SQLException ex) {
            throw new ServletException("Cannot update cart", ex);
        }
        response.sendRedirect(request.getContextPath() + "/cart");
    }

    @SuppressWarnings("unchecked")
    public static Map<Integer, CartItem> cart(HttpServletRequest request) {
        Object existing = request.getSession().getAttribute("cart");
        if (existing instanceof Map) {
            return (Map<Integer, CartItem>) existing;
        }
        Map<Integer, CartItem> cart = new LinkedHashMap<>();
        request.getSession().setAttribute("cart", cart);
        return cart;
    }

    public static BigDecimal total(Collection<CartItem> items) {
        return items.stream().map(CartItem::getLineTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private void exposeCart(HttpServletRequest request) {
        Collection<CartItem> items = cart(request).values();
        request.setAttribute("cartItems", items);
        request.setAttribute("cartTotal", total(items));
    }

    private int parseInt(String value, int fallback) {
        try {
            return value == null || value.trim().isEmpty() ? fallback : Integer.parseInt(value);
        } catch (NumberFormatException ex) {
            return fallback;
        }
    }
}
