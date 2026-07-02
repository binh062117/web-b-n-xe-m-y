package com.motosales.filter;

import java.io.IOException;
import java.security.SecureRandom;
import java.util.Base64;
import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebFilter(urlPatterns = "/checkout")
public class CsrfFilter implements Filter {
    private final SecureRandom secureRandom = new SecureRandom();

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        ensureToken(httpRequest);
        if ("POST".equalsIgnoreCase(httpRequest.getMethod())) {
            String expected = (String) httpRequest.getSession().getAttribute("csrfToken");
            String actual = httpRequest.getParameter("csrfToken");
            if (expected == null || !expected.equals(actual)) {
                httpResponse.sendError(HttpServletResponse.SC_FORBIDDEN, "Invalid CSRF token");
                return;
            }
        }
        chain.doFilter(request, response);
    }

    private void ensureToken(HttpServletRequest request) {
        if (request.getSession().getAttribute("csrfToken") == null) {
            byte[] bytes = new byte[32];
            secureRandom.nextBytes(bytes);
            request.getSession().setAttribute("csrfToken", Base64.getUrlEncoder().withoutPadding().encodeToString(bytes));
        }
    }
}
