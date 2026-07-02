package com.motosales.controller;

import com.motosales.dao.BrandDao;
import com.motosales.dao.MotorcycleDao;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet(name = "ProductServlet", urlPatterns = {"/products", "/product-detail"})
public class ProductServlet extends HttpServlet {
    private final MotorcycleDao motorcycleDao = new MotorcycleDao();
    private final BrandDao brandDao = new BrandDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            if ("/product-detail".equals(request.getServletPath())) {
                int id = parseInt(request.getParameter("id"), 0);
                request.setAttribute("motorcycle", motorcycleDao.findById(id));
                request.getRequestDispatcher("/product-detail.jsp").forward(request, response);
                return;
            }
            request.setAttribute("brands", brandDao.findAll(false));
            request.setAttribute("motorcycles", motorcycleDao.search(
                    request.getParameter("keyword"),
                    nullableInt(request.getParameter("brandId")),
                    nullableDecimal(request.getParameter("minPrice")),
                    nullableDecimal(request.getParameter("maxPrice"))
            ));
            request.getRequestDispatcher("/products.jsp").forward(request, response);
        } catch (SQLException ex) {
            throw new ServletException("Cannot load products", ex);
        }
    }

    private Integer nullableInt(String value) {
        int parsed = parseInt(value, 0);
        return parsed > 0 ? parsed : null;
    }

    private int parseInt(String value, int fallback) {
        try {
            return value == null || value.trim().isEmpty() ? fallback : Integer.parseInt(value);
        } catch (NumberFormatException ex) {
            return fallback;
        }
    }

    private BigDecimal nullableDecimal(String value) {
        try {
            return value == null || value.trim().isEmpty() ? null : new BigDecimal(value);
        } catch (NumberFormatException ex) {
            return null;
        }
    }
}
