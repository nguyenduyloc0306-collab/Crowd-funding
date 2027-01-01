package com.pot.sparkhub.controller;

import com.pot.sparkhub.common.Result;
import com.pot.sparkhub.entity.Backing;
import com.pot.sparkhub.entity.User;
import com.pot.sparkhub.mapper.BackingMapper;
import com.pot.sparkhub.service.BackingService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.view.RedirectView;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/payments/vnpay")
public class VnpayController {
    @Autowired private BackingMapper backingMapper;
    @Autowired private BackingService backingService;
    @Value("${vnpay.tmn-code}") private String tmnCode;
    @Value("${vnpay.hash-secret}") private String secret;
    @Value("${vnpay.pay-url}") private String payUrl;
    @Value("${vnpay.return-url}") private String returnUrl;
    @Value("${vnpay.result-url}") private String resultUrl;

    @PostMapping("/{id}")
    public Result<String> create(@PathVariable Long id, @AuthenticationPrincipal User user, HttpServletRequest req) {
        Backing b = backingMapper.findByIdForUpdate(id);
        if (b == null || !b.getBackerId().equals(user.getId()) || b.getStatus() != 0) {
            return Result.error(400, "Đơn ủng hộ không hợp lệ");
        }
        var deadline = b.getCreateTime().plusMinutes(com.pot.sparkhub.scheduler.BackingScheduler.EXPIRE_MINUTES);
        if (!deadline.isAfter(java.time.LocalDateTime.now())) {
            return Result.error(400, "Đơn đã quá hạn thanh toán, vui lòng ủng hộ lại");
        }
        var fmt = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
        var now = ZonedDateTime.now(ZoneId.of("Asia/Ho_Chi_Minh"));
        Map<String, String> p = new TreeMap<>();
        p.put("vnp_Version", "2.1.0");
        p.put("vnp_Command", "pay");
        p.put("vnp_TmnCode", tmnCode);
        p.put("vnp_Amount", b.getBackingAmount().movePointRight(2).toBigInteger().toString());
        p.put("vnp_CurrCode", "VND");
        p.put("vnp_TxnRef", id + "_" + System.currentTimeMillis());
        p.put("vnp_OrderInfo", "Ung ho don " + id);
        p.put("vnp_OrderType", "other");
        p.put("vnp_Locale", "vn");
        p.put("vnp_ReturnUrl", returnUrl);
        p.put("vnp_IpAddr", req.getRemoteAddr());
        p.put("vnp_CreateDate", now.format(fmt));
        p.put("vnp_ExpireDate", deadline.atZone(ZoneId.systemDefault()).withZoneSameInstant(now.getZone()).format(fmt));
        String query = query(p);
        return Result.success(payUrl + "?" + query + "&vnp_SecureHash=" + sign(query));
    }

    // VNPAY gọi server-to-server, cần URL công khai
    @GetMapping("/ipn")
    public Map<String, String> ipn(@RequestParam Map<String, String> params) {
        String code;
        try {
            code = process(params);
        } catch (Exception e) {
            code = "99";
        }
        return Map.of("RspCode", code, "Message", code.equals("00") ? "Confirm Success" : "Error " + code);
    }

    // Trình duyệt quay về. Xác nhận cả ở đây vì localhost không nhận được IPN
    @GetMapping("/return")
    public RedirectView back(@RequestParam Map<String, String> params) {
        String code = process(params);
        boolean ok = (code.equals("00") || code.equals("02")) && "00".equals(params.get("vnp_ResponseCode"));
        String result = ok ? "success" : "failed";
        if (ok) {
            Backing b = backingMapper.findById(Long.valueOf(params.get("vnp_TxnRef").split("_")[0]));
            if (b.getStatus() == 3) result = "refund";
        }
        return new RedirectView(resultUrl + "?vnpay=" + result);
    }

    private String process(Map<String, String> params) {
        Map<String, String> p = new TreeMap<>(params);
        String received = p.remove("vnp_SecureHash");
        p.remove("vnp_SecureHashType");
        if (received == null || !MessageDigest.isEqual(sign(query(p)).getBytes(), received.toLowerCase().getBytes())) {
            return "97";
        }
        Long id;
        try {
            id = Long.valueOf(p.get("vnp_TxnRef").split("_")[0]);
        } catch (RuntimeException e) {
            return "01";
        }
        boolean paid = "00".equals(p.get("vnp_ResponseCode")) && "00".equals(p.get("vnp_TransactionStatus"));
        BigDecimal amount = new BigDecimal(p.get("vnp_Amount")).movePointLeft(2);
        return backingService.confirmVnpay(id, amount, paid);
    }

    private String query(Map<String, String> p) {
        return p.entrySet().stream()
                .filter(e -> e.getValue() != null && !e.getValue().isEmpty())
                .map(e -> e.getKey() + "=" + URLEncoder.encode(e.getValue(), StandardCharsets.US_ASCII))
                .collect(Collectors.joining("&"));
    }

    private String sign(String data) {
        try {
            Mac mac = Mac.getInstance("HmacSHA512");
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA512"));
            return HexFormat.of().formatHex(mac.doFinal(data.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }
}
