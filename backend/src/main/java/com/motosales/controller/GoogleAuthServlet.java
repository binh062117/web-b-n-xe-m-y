package com.motosales.controller;

import com.motosales.config.AppConfig;
import com.motosales.dao.UserDao;
import com.motosales.model.User;
import com.motosales.service.GoogleOAuthService;
import java.io.IOException;
import java.security.SecureRandom;
import java.sql.SQLException;
import java.util.Base64;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebServlet(name = "GoogleAuthServlet", urlPatterns = {"/auth/google", "/auth/google/callback"})
public class GoogleAuthServlet extends HttpServlet {
    private final GoogleOAuthService googleOAuthService = new GoogleOAuthService();
    private final UserDao userDao = new UserDao();
    private final SecureRandom secureRandom = new SecureRandom();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (AppConfig.googleClientId().isEmpty() || AppConfig.googleClientSecret().isEmpty()) {
            request.setAttribute("error", "Chưa cấu hình GOOGLE_CLIENT_ID/GOOGLE_CLIENT_SECRET.");
            request.getRequestDispatcher("/login.jsp").forward(request, response);
            return;
        }
        if ("/auth/google".equals(request.getServletPath())) {
            String state = state();
            request.getSession().setAttribute("googleOAuthState", state);
            response.sendRedirect(googleOAuthService.authUrl(state));
            return;
        }
        callback(request, response);
    }

    private void callback(HttpServletRequest request, HttpServletResponse response)
            throws IOException, ServletException {
        String expected = (String) request.getSession().getAttribute("googleOAuthState");
        if (expected == null || !expected.equals(request.getParameter("state"))) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Invalid Google OAuth state");
            return;
        }
        try {
            GoogleOAuthService.GoogleProfile profile = googleOAuthService.fetchProfile(request.getParameter("code"));
            if (!profile.isEmailVerified()) {
                request.setAttribute("error", "Google account chưa xác minh email.");
                request.getRequestDispatcher("/login.jsp").forward(request, response);
                return;
            }
            User user = userDao.findOrCreateGoogleUser(profile.getName(), profile.getEmail(), profile.getId());
            HttpSession session = request.getSession(true);
            session.setAttribute("currentUser", user);
            session.setAttribute("userId", user.getId());
            session.setAttribute("role", user.getRole());
            response.sendRedirect(request.getContextPath() + "/home");
        } catch (SQLException ex) {
            throw new ServletException("Cannot login with Google", ex);
        }
    }

    private String state() {
        byte[] bytes = new byte[24];
        secureRandom.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}
