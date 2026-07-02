package com.motosales.controller;

import com.motosales.dao.OrderDao;
import com.motosales.model.Order;
import com.motosales.service.MailService;
import com.motosales.service.VnpayService;
import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet(name = "PaymentServlet", urlPatterns = {"/vnpay-return", "/payment-result"})
public class PaymentServlet extends HttpServlet {
    private final OrderDao orderDao = new OrderDao();
    private final VnpayService vnpayService = new VnpayService();
    private final MailService mailService = new MailService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            if ("/vnpay-return".equals(request.getServletPath())) {
                handleVnpayReturn(request);
            }
            int orderId = parseInt(request.getParameter("orderId"), parseInt(request.getParameter("vnp_TxnRef"), 0));
            request.setAttribute("order", orderDao.findById(orderId));
            request.getRequestDispatcher("/payment-result.jsp").forward(request, response);
        } catch (Exception ex) {
            throw new ServletException("Cannot process payment result", ex);
        }
    }

    private void handleVnpayReturn(HttpServletRequest request) throws Exception {
        int orderId = parseInt(request.getParameter("vnp_TxnRef"), 0);
        boolean valid = vnpayService.isValidSignature(request.getParameterMap());
        boolean paid = valid && "00".equals(request.getParameter("vnp_ResponseCode"))
                && "00".equals(request.getParameter("vnp_TransactionStatus"));
        orderDao.markPaymentResult(orderId,
                paid ? "PAID" : "FAILED",
                paid ? "PAID" : "PAYMENT_FAILED",
                request.getParameter("vnp_TransactionNo"),
                request.getParameter("vnp_BankCode"),
                request.getParameter("vnp_ResponseCode"));
        if (paid) {
            Order order = orderDao.findById(orderId);
            try {
                mailService.sendInvoice(order);
            } catch (Exception ignored) {
                // Keep the verified payment result even if SMTP is temporarily unavailable.
            }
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
