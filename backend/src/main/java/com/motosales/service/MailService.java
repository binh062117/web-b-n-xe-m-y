package com.motosales.service;

import com.motosales.config.AppConfig;
import com.motosales.model.Order;
import com.motosales.model.OrderItem;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.Properties;
import javax.mail.Message;
import javax.mail.MessagingException;
import javax.mail.PasswordAuthentication;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;

public class MailService {
    public void sendInvoice(Order order) throws MessagingException {
        if (AppConfig.mailUsername().isEmpty() || AppConfig.mailPassword().isEmpty()) {
            return;
        }

        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host", AppConfig.mailHost());
        props.put("mail.smtp.port", String.valueOf(AppConfig.mailPort()));

        Session session = Session.getInstance(props, new javax.mail.Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(AppConfig.mailUsername(), AppConfig.mailPassword());
            }
        });

        Message message = new MimeMessage(session);
        message.setFrom(new InternetAddress(AppConfig.mailFrom()));
        message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(order.getCustomerEmail()));
        message.setSubject("Hoa don MotoSales #" + order.getId());
        message.setContent(buildHtml(order), "text/html; charset=UTF-8");
        Transport.send(message);
    }

    private String buildHtml(Order order) {
        NumberFormat vnd = NumberFormat.getCurrencyInstance(new Locale("vi", "VN"));
        StringBuilder rows = new StringBuilder();
        for (OrderItem item : order.getItems()) {
            rows.append("<tr>")
                    .append("<td>").append(escape(item.getProductName())).append("</td>")
                    .append("<td>").append(item.getQuantity()).append("</td>")
                    .append("<td>").append(vnd.format(item.getUnitPrice())).append("</td>")
                    .append("<td>").append(vnd.format(item.getLineTotal())).append("</td>")
                    .append("</tr>");
        }
        return "<h2>Hoa don MotoSales #" + order.getId() + "</h2>"
                + "<p>Cam on " + escape(order.getCustomerName()) + " da dat mua xe tai MotoSales.</p>"
                + "<p>Trang thai don: <strong>" + escape(order.getStatus()) + "</strong>; thanh toan: <strong>"
                + escape(order.getPaymentStatus()) + "</strong></p>"
                + "<table border='1' cellpadding='8' cellspacing='0'>"
                + "<thead><tr><th>San pham</th><th>SL</th><th>Don gia</th><th>Thanh tien</th></tr></thead>"
                + "<tbody>" + rows + "</tbody></table>"
                + "<h3>Tong cong: " + vnd.format(order.getTotalAmount()) + "</h3>"
                + "<p>Lich hen/showroom: " + escape(order.getShowroomAddress()) + "</p>";
    }

    private String escape(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }
}
