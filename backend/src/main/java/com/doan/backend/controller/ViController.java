package com.doan.backend.controller;

import com.doan.backend.dto.RutTienRequest;
import com.doan.backend.entity.TaiKhoan;
import com.doan.backend.exception.ForbiddenException;
import com.doan.backend.service.ViService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ViController {
    private final ViService viService;

    @GetMapping("/vi")
    public ResponseEntity<Map<String, Object>> getWallet(HttpServletRequest request) {
        TaiKhoan user = (TaiKhoan) request.getAttribute("currentUser");
        return ResponseEntity.ok(viService.getViCuaToi(user));
    }

    @GetMapping("/vi/sao-ke")
    public ResponseEntity<List<Map<String, Object>>> getLedger(HttpServletRequest request) {
        TaiKhoan user = (TaiKhoan) request.getAttribute("currentUser");
        return ResponseEntity.ok(viService.getSaoKe(user.getMaTK()));
    }

    @GetMapping("/vi/rut-tien")
    public ResponseEntity<List<Map<String, Object>>> getMyWithdrawals(HttpServletRequest request) {
        TaiKhoan user = (TaiKhoan) request.getAttribute("currentUser");
        return ResponseEntity.ok(viService.getLichSuRutTien(user.getMaTK()));
    }

    @PostMapping("/vi/rut-tien")
    public ResponseEntity<Map<String, Object>> createWithdrawal(HttpServletRequest request,
                                                                @Valid @RequestBody RutTienRequest req) {
        TaiKhoan user = (TaiKhoan) request.getAttribute("currentUser");
        return ResponseEntity.ok(viService.taoLenhRutTien(user, req));
    }

    @GetMapping("/admin/rut-tien")
    public ResponseEntity<List<Map<String, Object>>> adminList(
            @RequestParam(required = false) String trangThai,
            HttpServletRequest request) {
        requireAdmin(request);
        return ResponseEntity.ok(viService.getDanhSachRutTienAdmin(trangThai));
    }

    @PatchMapping("/admin/rut-tien/{maRT}")
    public ResponseEntity<Map<String, Object>> adminProcess(
            @PathVariable Integer maRT,
            @RequestBody Map<String, String> body,
            HttpServletRequest request) {
        TaiKhoan admin = requireAdmin(request);
        return ResponseEntity.ok(viService.adminXuLyRutTien(maRT, admin, body.get("trangThai")));
    }

    private TaiKhoan requireAdmin(HttpServletRequest request) {
        TaiKhoan user = (TaiKhoan) request.getAttribute("currentUser");
        if (!Integer.valueOf(3).equals(user.getNhomNguoiDung().getMaNhom())) {
            throw new ForbiddenException("Chỉ Admin mới có quyền duyệt rút tiền!");
        }
        return user;
    }
}
