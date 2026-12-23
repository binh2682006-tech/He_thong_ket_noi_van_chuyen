package com.doan.backend.controller;

import com.doan.backend.dto.DuyetRequest;
import com.doan.backend.entity.TaiKhoan;
import com.doan.backend.exception.ForbiddenException;
import com.doan.backend.service.AdminTaiXeService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/tai-xe")
@RequiredArgsConstructor
public class AdminTaiXeController {
    private final AdminTaiXeService adminTaiXeService;

    private TaiKhoan requireAdmin(HttpServletRequest request) {
        TaiKhoan user = (TaiKhoan) request.getAttribute("currentUser");
        if (!Integer.valueOf(3).equals(user.getNhomNguoiDung().getMaNhom())) {
            throw new ForbiddenException("Chỉ Admin mới được phép truy cập chức năng này!");
        }
        return user;
    }

    @GetMapping
    public ResponseEntity<List<Map<String, Object>>> list(
            @RequestParam(required = false) String trangThai,
            HttpServletRequest request) {
        requireAdmin(request);
        return ResponseEntity.ok(adminTaiXeService.getDanhSachTaiXe(trangThai));
    }

    @GetMapping("/{maTX}")
    public ResponseEntity<Map<String, Object>> detail(@PathVariable Integer maTX, HttpServletRequest request) {
        requireAdmin(request);
        return ResponseEntity.ok(adminTaiXeService.getChiTietHoSo(maTX));
    }

    @PatchMapping("/{maTX}/duyet")
    public ResponseEntity<Map<String, Object>> duyet(
            @PathVariable Integer maTX,
            @Valid @RequestBody DuyetRequest req,
            HttpServletRequest request) {
        TaiKhoan admin = requireAdmin(request);
        return ResponseEntity.ok(adminTaiXeService.duyetHoSo(maTX, admin, req));
    }

    @PatchMapping("/giay-to/{maGT}/duyet")
    public ResponseEntity<Map<String, Object>> duyetGiayTo(
            @PathVariable Integer maGT,
            @Valid @RequestBody DuyetRequest req,
            HttpServletRequest request) {
        TaiKhoan admin = requireAdmin(request);
        return ResponseEntity.ok(adminTaiXeService.duyetGiayTo(maGT, admin, req));
    }
}
