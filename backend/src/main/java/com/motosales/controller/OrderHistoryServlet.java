package com.motosales.controller;

import com.motosales.dao.OrderDao;
import java.io.IOException;
import java.sql.SQLException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet(name = "OrderHistoryServlet", urlPatterns = "/order-history")
public class OrderHistoryServlet extends HttpServlet {
    private final OrderDao orderDao = new OrderDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            int userId = (Integer) request.getSession().getAttribute("userId");
            request.setAttribute("orders", orderDao.findByUser(userId));
            request.getRequestDispatcher("/order-history.jsp").forward(request, response);
        } catch (SQLException ex) {
            throw new ServletException("Cannot load orders", ex);
        }
    }
}
