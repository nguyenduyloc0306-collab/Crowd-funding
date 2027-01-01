package com.pot.sparkhub.controller;

import com.pot.sparkhub.common.Result;
import com.pot.sparkhub.entity.User;
import com.pot.sparkhub.mapper.ShippingMapper;
import com.pot.sparkhub.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/shipping")
public class ShippingController {
    @Autowired private ShippingMapper mapper;
    @Autowired private NotificationService notificationService;

    public record Address(String recipientName, String phone, String address) {}
    public record Shipment(Integer shippingStatus, String carrier, String trackingCode) {}

    @GetMapping("/my/{id}")
    public Result<Map<String, Object>> get(@PathVariable Long id, @AuthenticationPrincipal User user) {
        if (mapper.ownsBacking(id, user.getId()) == 0) return Result.error(403, "Bạn không có quyền với đơn này");
        return Result.success(mapper.find(id));
    }

    @PutMapping("/my/{id}")
    @Transactional
    public Result<String> save(@PathVariable Long id, @RequestBody Address a, @AuthenticationPrincipal User user) {
        if (mapper.ownsBacking(id, user.getId()) == 0) return Result.error(403, "Bạn không có quyền với đơn này");
        String name = clean(a.recipientName()), phone = clean(a.phone()), address = clean(a.address());
        if (name.isEmpty() || name.length() > 100 || address.isEmpty() || address.length() > 300
                || !phone.matches("0\\d{9}")) {
            return Result.error(400, "Nhập đủ họ tên, địa chỉ và số điện thoại 10 số");
        }
        if (mapper.updateAddress(id, name, phone, address) == 0) {
            if (mapper.find(id) != null) return Result.error(400, "Quà đã gửi, không thể đổi địa chỉ");
            mapper.insert(id, name, phone, address);
        }
        return Result.success("Đã lưu địa chỉ nhận quà");
    }

    @GetMapping("/project/{projectId}")
    public Result<List<Map<String, Object>>> list(@PathVariable Long projectId, @AuthenticationPrincipal User user) {
        if (mapper.ownsProject(projectId, user.getId()) == 0) return Result.error(403, "Bạn không phải chủ dự án");
        return Result.success(mapper.supporters(projectId));
    }

    @PutMapping("/project/{projectId}/{id}")
    public Result<String> ship(@PathVariable Long projectId, @PathVariable Long id,
                               @RequestBody Shipment s, @AuthenticationPrincipal User user) {
        if (mapper.ownsProject(projectId, user.getId()) == 0) return Result.error(403, "Bạn không phải chủ dự án");
        Integer status = s.shippingStatus();
        String carrier = clean(s.carrier()), code = clean(s.trackingCode());
        if (status == null || status < 0 || status > 2 || carrier.length() > 50 || code.length() > 50) {
            return Result.error(400, "Thông tin giao hàng không hợp lệ");
        }
        if (mapper.ship(projectId, id, status, carrier, code) == 0) {
            return Result.error(400, "Chỉ cập nhật được khi dự án thành công và người ủng hộ đã nhập địa chỉ");
        }
        if (status == 1) {
            notificationService.sendSystemNotification(mapper.backerId(id), "SHIPPING",
                    "Quà của bạn đã được gửi. " + carrier + " " + code, "/my-backings");
        }
        return Result.success("Đã cập nhật");
    }

    private static String clean(String s) {
        return s == null ? "" : s.trim();
    }
}
