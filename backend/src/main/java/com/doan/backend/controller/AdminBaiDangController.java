package com.doan.backend.controller;

import com.doan.backend.dto.DuyetRequest;
import com.doan.backend.entity.TaiKhoan;
import com.doan.backend.exception.ForbiddenException;
import com.doan.backend.service.AdminBaiDangService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/bai-dang")
@RequiredArgsConstructor
public class AdminBaiDangController {
    private final AdminBaiDangService adminBaiDangService;

    private TaiKhoan requireAdmin(HttpServletRequest request) {
        TaiKhoan user = (TaiKhoan) request.getAttribute("currentUser");
        if (!Integer.valueOf(3).equals(user.getNhomNguoiDung().getMaNhom())) {
            throw new ForbiddenException("Chỉ Admin mới có quyền kiểm duyệt bài đăng!");
        }
        return user;
    }

    @GetMapping
    public ResponseEntity<List<Map<String, Object>>> list(
            @RequestParam(required = false) String trangThai,
            HttpServletRequest request) {
        requireAdmin(request);
        return ResponseEntity.ok(adminBaiDangService.getDanhSachBaiDang(trangThai));
    }

    @PatchMapping("/{maBD}/duyet")
    public ResponseEntity<Map<String, Object>> duyet(@PathVariable Integer maBD,
                                                     @Valid @RequestBody DuyetRequest req,
                                                     HttpServletRequest request) {
        TaiKhoan admin = requireAdmin(request);
        return ResponseEntity.ok(adminBaiDangService.duyetBaiDang(maBD, admin, req));
    }
}
