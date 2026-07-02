package com.motosales.controller;

import com.motosales.dao.BrandDao;
import com.motosales.dao.MotorcycleDao;
import com.motosales.model.Motorcycle;
import com.motosales.util.Base64Util;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.sql.SQLException;
import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.Part;

@MultipartConfig(maxFileSize = 2 * 1024 * 1024)
@WebServlet(name = "AdminProductServlet", urlPatterns = "/admin/products")
public class AdminProductServlet extends HttpServlet {
    private final MotorcycleDao motorcycleDao = new MotorcycleDao();
    private final BrandDao brandDao = new BrandDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            request.setAttribute("brands", brandDao.findAll(false));
            request.setAttribute("motorcycles", motorcycleDao.findAllForAdmin());
            request.getRequestDispatcher("/admin/manage-product.jsp").forward(request, response);
        } catch (SQLException ex) {
            throw new ServletException("Cannot load products", ex);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            if ("delete".equals(request.getParameter("action"))) {
                motorcycleDao.softDelete(Integer.parseInt(request.getParameter("id")));
            } else {
                motorcycleDao.save(readMotorcycle(request));
            }
            response.sendRedirect(request.getContextPath() + "/admin/products");
        } catch (SQLException ex) {
            throw new ServletException("Cannot save product", ex);
        }
    }

    private Motorcycle readMotorcycle(HttpServletRequest request) throws IOException, ServletException {
        Motorcycle motorcycle = new Motorcycle();
        motorcycle.setId(parseInt(request.getParameter("id")));
        motorcycle.setBrandId(parseInt(request.getParameter("brandId")));
        motorcycle.setModelName(request.getParameter("modelName"));
        motorcycle.setEngineCapacity(request.getParameter("engineCapacity"));
        motorcycle.setColor(request.getParameter("color"));
        motorcycle.setPrice(new BigDecimal(request.getParameter("price")));
        motorcycle.setStockQuantity(parseInt(request.getParameter("stockQuantity")));
        motorcycle.setDescription(request.getParameter("description"));
        motorcycle.setImageUrl(request.getParameter("imageUrl"));
        motorcycle.setActive(request.getParameter("active") != null);

        Part image = request.getPart("imageFile");
        if (image != null && image.getSize() > 0) {
            if (image.getContentType() == null || !image.getContentType().startsWith("image/")) {
                throw new ServletException("Only image uploads are allowed");
            }
            motorcycle.setImageBase64(Base64Util.encodeBytes(readAllBytes(image)));
            motorcycle.setImageContentType(image.getContentType());
        } else {
            motorcycle.setImageBase64(request.getParameter("existingImageBase64"));
            motorcycle.setImageContentType(request.getParameter("existingImageContentType"));
        }
        return motorcycle;
    }

    private byte[] readAllBytes(Part part) throws IOException {
        try (InputStream input = part.getInputStream();
             ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[8192];
            int read;
            while ((read = input.read(buffer)) != -1) {
                output.write(buffer, 0, read);
            }
            return output.toByteArray();
        }
    }

    private int parseInt(String value) {
        return value == null || value.trim().isEmpty() ? 0 : Integer.parseInt(value);
    }
}
