package com.motosales.controller;

import com.motosales.config.AppConfig;
import com.motosales.dao.OrderDao;
import com.motosales.dao.ShowroomDao;
import com.motosales.model.CartItem;
import com.motosales.model.Order;
import com.motosales.model.Showroom;
import com.motosales.service.MailService;
import com.motosales.service.VnpayService;
import java.io.IOException;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet(name = "CheckoutServlet", urlPatterns = "/checkout")
public class CheckoutServlet extends HttpServlet {
    private final ShowroomDao showroomDao = new ShowroomDao();
    private final OrderDao orderDao = new OrderDao();
    private final VnpayService vnpayService = new VnpayService();
    private final MailService mailService = new MailService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            request.setAttribute("showrooms", showroomDao.findActive());
            request.setAttribute("cartItems", CartServlet.cart(request).values());
            request.setAttribute("cartTotal", CartServlet.total(CartServlet.cart(request).values()));
            request.getRequestDispatcher("/checkout.jsp").forward(request, response);
        } catch (SQLException ex) {
            throw new ServletException("Cannot load checkout", ex);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Map<Integer, CartItem> sessionCart = CartServlet.cart(request);
        if (sessionCart.isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/cart");
            return;
        }
        try {
            int userId = (Integer) request.getSession().getAttribute("userId");
            Showroom showroom = showroomDao.findById(parseInt(request.getParameter("showroomId"), 0));
            if (showroom == null) {
                request.setAttribute("error", "Vui lòng chọn showroom hợp lệ.");
                doGet(request, response);
                return;
            }
            Timestamp appointmentDate = Timestamp.valueOf(LocalDateTime.parse(request.getParameter("appointmentDate")));
            String paymentProvider = "VNPAY".equals(request.getParameter("paymentProvider")) ? "VNPAY" : "COD";
            List<CartItem> items = new ArrayList<>(sessionCart.values());
            int orderId = orderDao.createOrder(userId, items, appointmentDate,
                    showroom.getName() + " - " + showroom.getAddress(), request.getParameter("note"), paymentProvider);
            sessionCart.clear();

            Order order = orderDao.findById(orderId);
            if ("VNPAY".equals(paymentProvider)) {
                if (AppConfig.vnpayTmnCode().isEmpty() || AppConfig.vnpayHashSecret().isEmpty()) {
                    request.setAttribute("error", "Chưa cấu hình VNPAY_TMN_CODE/VNPAY_HASH_SECRET.");
                    request.setAttribute("order", order);
                    request.getRequestDispatcher("/payment-result.jsp").forward(request, response);
                    return;
                }
                response.sendRedirect(vnpayService.createPaymentUrl(order, request));
                return;
            }

            orderDao.markPaymentResult(orderId, "COD_PENDING", "CONFIRMED", null, null, null);
            sendInvoiceQuietly(orderDao.findById(orderId));
            response.sendRedirect(request.getContextPath() + "/payment-result?orderId=" + orderId);
        } catch (Exception ex) {
            throw new ServletException("Cannot place order", ex);
        }
    }

    private void sendInvoiceQuietly(Order order) {
        try {
            mailService.sendInvoice(order);
        } catch (Exception ignored) {
            // Payment/order state must not be rolled back because of SMTP delivery problems.
        }
    }

    private int parseInt(String value, int fallback) {
        try {
            return value == null || value.trim().isEmpty() ? fallback : Integer.parseInt(value);
        } catch (NumberFormatException ex) {
            return fallback;
        }
    }
}
