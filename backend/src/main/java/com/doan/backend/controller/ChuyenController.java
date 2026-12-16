package com.doan.backend.controller;

import com.doan.backend.dto.CapNhatTrangThaiChuyenRequest;
import com.doan.backend.entity.TaiKhoan;
import com.doan.backend.service.ChuyenService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/chuyen")
@RequiredArgsConstructor
public class ChuyenController {
    private final ChuyenService chuyenService;

    @GetMapping("/cua-toi")
    public ResponseEntity<List<Map<String, Object>>> myTrips(HttpServletRequest request) {
        TaiKhoan user = (TaiKhoan) request.getAttribute("currentUser");
        return ResponseEntity.ok(chuyenService.getChuyenCuaToi(user));
    }

    @GetMapping("/dang-chay")
    public ResponseEntity<Map<String, Object>> activeTrip(HttpServletRequest request) {
        TaiKhoan user = (TaiKhoan) request.getAttribute("currentUser");
        return ResponseEntity.ok(chuyenService.getChuyenDangChayCuaTaiXe(user));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> detail(@PathVariable Integer id, HttpServletRequest request) {
        TaiKhoan user = (TaiKhoan) request.getAttribute("currentUser");
        return ResponseEntity.ok(chuyenService.getChiTiet(id, user));
    }

    @PatchMapping("/{id}/buoc-tiep-theo")
    public ResponseEntity<Map<String, Object>> nextStep(
            @PathVariable Integer id,
            @Valid @RequestBody(required = false) CapNhatTrangThaiChuyenRequest req,
            HttpServletRequest request) {
        TaiKhoan user = (TaiKhoan) request.getAttribute("currentUser");
        return ResponseEntity.ok(chuyenService.chuyenBuocTiepTheo(id, user, req));
    }

    @PostMapping("/{id}/xac-nhan-nhan")
    public ResponseEntity<Map<String, Object>> confirmReceived(@PathVariable Integer id, HttpServletRequest request) {
        TaiKhoan user = (TaiKhoan) request.getAttribute("currentUser");
        return ResponseEntity.ok(chuyenService.xacNhanNhanHang(id, user));
    }
}
