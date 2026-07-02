package com.motosales.controller;

import com.motosales.dao.BrandDao;
import com.motosales.model.Brand;
import java.io.IOException;
import java.sql.SQLException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet(name = "AdminBrandServlet", urlPatterns = "/admin/brands")
public class AdminBrandServlet extends HttpServlet {
    private final BrandDao brandDao = new BrandDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            request.setAttribute("brands", brandDao.findAll(true));
            request.getRequestDispatcher("/admin/manage-brand.jsp").forward(request, response);
        } catch (SQLException ex) {
            throw new ServletException("Cannot load brands", ex);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            String action = request.getParameter("action");
            if ("delete".equals(action)) {
                brandDao.softDelete(Integer.parseInt(request.getParameter("id")));
            } else {
                Brand brand = new Brand();
                brand.setId(parseInt(request.getParameter("id")));
                brand.setName(request.getParameter("name"));
                brand.setCountry(request.getParameter("country"));
                brand.setActive(request.getParameter("active") != null);
                brandDao.save(brand);
            }
            response.sendRedirect(request.getContextPath() + "/admin/brands");
        } catch (SQLException ex) {
            throw new ServletException("Cannot save brand", ex);
        }
    }

    private int parseInt(String value) {
        return value == null || value.trim().isEmpty() ? 0 : Integer.parseInt(value);
    }
}
