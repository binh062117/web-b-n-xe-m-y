package com.motosales.controller;

import com.motosales.dao.UserDao;
import com.motosales.model.User;
import java.io.IOException;
import java.sql.SQLException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebServlet(name = "AuthServlet", urlPatterns = {"/login", "/register", "/logout"})
public class AuthServlet extends HttpServlet {
    private final UserDao userDao = new UserDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String path = request.getServletPath();
        if ("/logout".equals(path)) {
            request.getSession().invalidate();
            response.sendRedirect(request.getContextPath() + "/home");
            return;
        }
        request.getRequestDispatcher(path + ".jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            if ("/register".equals(request.getServletPath())) {
                register(request, response);
            } else {
                login(request, response);
            }
        } catch (SQLException ex) {
            throw new ServletException("Authentication failed", ex);
        }
    }

    private void login(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {
        User user = userDao.authenticate(request.getParameter("email"), request.getParameter("password"));
        if (user == null) {
            request.setAttribute("error", "Email hoặc mật khẩu không đúng.");
            request.getRequestDispatcher("/login.jsp").forward(request, response);
            return;
        }
        HttpSession session = request.getSession(true);
        session.setAttribute("currentUser", user);
        session.setAttribute("userId", user.getId());
        session.setAttribute("role", user.getRole());
        response.sendRedirect(request.getContextPath() + ("ADMIN".equals(user.getRole()) ? "/admin/dashboard" : "/home"));
    }

    private void register(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {
        String password = request.getParameter("password");
        String confirm = request.getParameter("confirmPassword");
        if (password == null || password.length() < 6 || !password.equals(confirm)) {
            request.setAttribute("error", "Mật khẩu phải có ít nhất 6 ký tự và khớp xác nhận.");
            request.getRequestDispatcher("/register.jsp").forward(request, response);
            return;
        }
        userDao.createCustomer(request.getParameter("fullName"), request.getParameter("email"), password);
        request.setAttribute("message", "Đăng ký thành công. Bạn có thể đăng nhập.");
        request.getRequestDispatcher("/login.jsp").forward(request, response);
    }
}
