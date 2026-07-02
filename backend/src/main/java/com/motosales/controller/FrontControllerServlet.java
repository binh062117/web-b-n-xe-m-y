package com.motosales.controller;

import java.io.IOException;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet(name = "FrontControllerServlet", urlPatterns = "/app/*")
public class FrontControllerServlet extends HttpServlet {
    private static final Map<String, String> ROUTES;

    static {
        Map<String, String> routes = new HashMap<>();
        routes.put("/", "/home");
        routes.put("/home", "/home");
        routes.put("/products", "/products");
        routes.put("/product-detail", "/product-detail");
        routes.put("/cart", "/cart");
        routes.put("/checkout", "/checkout");
        routes.put("/order-history", "/order-history");
        routes.put("/login", "/login");
        routes.put("/register", "/register");
        ROUTES = Collections.unmodifiableMap(routes);
    }

    @Override
    protected void service(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String path = request.getPathInfo() == null ? "/" : request.getPathInfo();
        String target = ROUTES.get(path);
        if (target == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        RequestDispatcher dispatcher = request.getRequestDispatcher(target);
        dispatcher.forward(request, response);
    }
}
