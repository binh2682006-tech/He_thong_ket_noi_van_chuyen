package com.doan.backend.controller;

import com.doan.backend.dto.DanhGiaRequest;
import com.doan.backend.dto.KhieuNaiRequest;
import com.doan.backend.dto.XuLyKhieuNaiRequest;
import com.doan.backend.entity.TaiKhoan;
import com.doan.backend.exception.ForbiddenException;
import com.doan.backend.service.DanhGiaService;
import com.doan.backend.service.KhieuNaiService;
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
public class DanhGiaKhieuNaiController {
    private final DanhGiaService danhGiaService;
    private final KhieuNaiService khieuNaiService;

    @PostMapping("/danh-gia")
    public ResponseEntity<Map<String, Object>> rate(HttpServletRequest request,
                                                    @Valid @RequestBody DanhGiaRequest req) {
        TaiKhoan user = (TaiKhoan) request.getAttribute("currentUser");
        return ResponseEntity.ok(danhGiaService.taoDanhGia(user, req));
    }

    @GetMapping("/danh-gia/user/{maTK}")
    public ResponseEntity<Map<String, Object>> getUserRatings(@PathVariable Integer maTK) {
        return ResponseEntity.ok(danhGiaService.getDanhGiaCuaUser(maTK));
    }

    @GetMapping("/admin/danh-gia")
    public ResponseEntity<List<Map<String, Object>>> getAllRatings(HttpServletRequest request) {
        TaiKhoan user = (TaiKhoan) request.getAttribute("currentUser");
        if (!Integer.valueOf(3).equals(user.getNhomNguoiDung().getMaNhom())) {
            throw new ForbiddenException("Chỉ Admin mới có quyền xem toàn bộ đánh giá hệ thống!");
        }
        return ResponseEntity.ok(danhGiaService.getTatCaDanhGia());
    }

    @PostMapping("/khieu-nai")
    public ResponseEntity<Map<String, Object>> createDispute(HttpServletRequest request,
                                                             @Valid @RequestBody KhieuNaiRequest req) {
        TaiKhoan user = (TaiKhoan) request.getAttribute("currentUser");
        return ResponseEntity.ok(khieuNaiService.guiKhieuNai(user, req));
    }

    @GetMapping("/khieu-nai")
    public ResponseEntity<List<Map<String, Object>>> listDisputes(HttpServletRequest request) {
        TaiKhoan user = (TaiKhoan) request.getAttribute("currentUser");
        return ResponseEntity.ok(khieuNaiService.getDanhSachKhieuNai(user));
    }

    @GetMapping("/khieu-nai/{maKN}")
    public ResponseEntity<Map<String, Object>> disputeDetail(@PathVariable Integer maKN) {
        return ResponseEntity.ok(khieuNaiService.getChiTiet(maKN));
    }

    @PatchMapping("/admin/khieu-nai/{maKN}/xu-ly")
    public ResponseEntity<Map<String, Object>> resolveDispute(@PathVariable Integer maKN,
                                                              @Valid @RequestBody XuLyKhieuNaiRequest req,
                                                              HttpServletRequest request) {
        TaiKhoan user = (TaiKhoan) request.getAttribute("currentUser");
        if (!Integer.valueOf(3).equals(user.getNhomNguoiDung().getMaNhom())) {
            throw new ForbiddenException("Chỉ Admin mới có quyền phân xử khiếu nại!");
        }
        return ResponseEntity.ok(khieuNaiService.adminXuLyKhieuNai(maKN, user, req));
    }
}
