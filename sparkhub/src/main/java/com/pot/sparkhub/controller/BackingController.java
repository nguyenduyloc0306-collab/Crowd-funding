package com.pot.sparkhub.controller;

import com.pot.sparkhub.common.Result;
import com.pot.sparkhub.dto.BackingCreateDTO;
import com.pot.sparkhub.dto.BackingDetailDTO;
import com.pot.sparkhub.entity.Backing;
import com.pot.sparkhub.service.BackingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/backings")
@PreAuthorize("hasRole('ROLE_USER')") // Toàn bộ module yêu cầu quyền "ROLE_USER"
public class BackingController {

    @Autowired
    private BackingService backingService;

    /**
     * 1. POST /api/backings
     * Tạo đơn ủng hộ (trạng thái: chờ thanh toán)
     */
    @PostMapping
    public Result<Backing> createBacking(@RequestBody BackingCreateDTO createDTO) {
        try {
            Backing newBacking = backingService.createBacking(createDTO);
            return Result.success(newBacking);
        } catch (Exception e) {
            return Result.error(400, "Tạo đơn thất bại: " + e.getMessage());
        }
    }

    /**
     * 3. GET /api/backings/my
     * Xem danh sách đơn ủng hộ của tôi
     */
    @GetMapping("/my")
    public Result<List<BackingDetailDTO>> getMyBackings() {
        List<BackingDetailDTO> backings = backingService.getMyBackings();
        return Result.success(backings);
    }
}