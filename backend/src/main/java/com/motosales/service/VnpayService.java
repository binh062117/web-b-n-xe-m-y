package com.motosales.service;

import com.motosales.config.AppConfig;
import com.motosales.model.Order;
import java.io.UnsupportedEncodingException;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TimeZone;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import javax.servlet.http.HttpServletRequest;

public class VnpayService {
    public String createPaymentUrl(Order order, HttpServletRequest request) {
        Map<String, String> params = new HashMap<>();
        String txnRef = String.valueOf(order.getId());
        String amount = order.getTotalAmount().multiply(BigDecimal.valueOf(100)).toBigInteger().toString();
        String now = now();

        params.put("vnp_Version", "2.1.0");
        params.put("vnp_Command", "pay");
        params.put("vnp_TmnCode", AppConfig.vnpayTmnCode());
        params.put("vnp_Amount", amount);
        params.put("vnp_CurrCode", "VND");
        params.put("vnp_TxnRef", txnRef);
        params.put("vnp_OrderInfo", "Thanh toan don hang MotoSales #" + order.getId());
        params.put("vnp_OrderType", "other");
        params.put("vnp_Locale", "vn");
        params.put("vnp_ReturnUrl", AppConfig.baseUrl() + "/vnpay-return");
        params.put("vnp_IpAddr", clientIp(request));
        params.put("vnp_CreateDate", now);
        params.put("vnp_ExpireDate", plusMinutes(15));

        String query = buildQuery(params, true);
        String hash = hmacSha512(AppConfig.vnpayHashSecret(), buildQuery(params, true));
        return AppConfig.vnpayPayUrl() + "?" + query + "&vnp_SecureHash=" + hash;
    }

    public boolean isValidSignature(Map<String, String[]> rawParams) {
        Map<String, String> params = new HashMap<>();
        String receivedHash = null;
        for (Map.Entry<String, String[]> entry : rawParams.entrySet()) {
            String key = entry.getKey();
            if ("vnp_SecureHash".equals(key)) {
                receivedHash = entry.getValue()[0];
            } else if (!"vnp_SecureHashType".equals(key) && entry.getValue().length > 0) {
                params.put(key, entry.getValue()[0]);
            }
        }
        if (receivedHash == null || AppConfig.vnpayHashSecret().isEmpty()) {
            return false;
        }
        String calculated = hmacSha512(AppConfig.vnpayHashSecret(), buildQuery(params, true));
        return calculated.equalsIgnoreCase(receivedHash);
    }

    private String buildQuery(Map<String, String> params, boolean encodeValues) {
        List<String> keys = new ArrayList<>(params.keySet());
        Collections.sort(keys);
        StringBuilder builder = new StringBuilder();
        for (String key : keys) {
            String value = params.get(key);
            if (value == null || value.isEmpty()) {
                continue;
            }
            if (builder.length() > 0) {
                builder.append('&');
            }
            builder.append(urlEncode(key)).append('=');
            builder.append(encodeValues ? urlEncode(value) : value);
        }
        return builder.toString();
    }

    private String hmacSha512(String key, String data) {
        try {
            Mac hmac = Mac.getInstance("HmacSHA512");
            hmac.init(new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), "HmacSHA512"));
            byte[] bytes = hmac.doFinal(data.getBytes(StandardCharsets.UTF_8));
            StringBuilder hash = new StringBuilder(bytes.length * 2);
            for (byte b : bytes) {
                hash.append(String.format("%02x", b));
            }
            return hash.toString();
        } catch (Exception ex) {
            throw new IllegalStateException("Cannot sign VNPay request", ex);
        }
    }

    private String urlEncode(String value) {
        try {
            return URLEncoder.encode(value, "UTF-8");
        } catch (UnsupportedEncodingException ex) {
            throw new IllegalStateException(ex);
        }
    }

    private String now() {
        SimpleDateFormat formatter = new SimpleDateFormat("yyyyMMddHHmmss");
        formatter.setTimeZone(TimeZone.getTimeZone("Asia/Ho_Chi_Minh"));
        return formatter.format(new Date());
    }

    private String plusMinutes(int minutes) {
        return new SimpleDateFormat("yyyyMMddHHmmss").format(new Date(System.currentTimeMillis() + minutes * 60_000L));
    }

    private String clientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.trim().isEmpty()) {
            return forwarded.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
