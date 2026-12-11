package com.doan.backend.controller;

import com.doan.backend.dto.ThanhToanRequest;
import com.doan.backend.entity.TaiKhoan;
import com.doan.backend.service.ThanhToanService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/thanh-toan")
@RequiredArgsConstructor
public class ThanhToanController {
    private final ThanhToanService thanhToanService;

    @GetMapping("/chuyen/{maChuyen}")
    public ResponseEntity<Map<String, Object>> getTripPayment(@PathVariable Integer maChuyen, HttpServletRequest request) {
        TaiKhoan user = (TaiKhoan) request.getAttribute("currentUser");
        return ResponseEntity.ok(thanhToanService.getThongTinThanhToanChuyen(maChuyen, user));
    }

    @PostMapping("/escrow")
    public ResponseEntity<Map<String, Object>> payEscrow(HttpServletRequest request,
                                                         @Valid @RequestBody ThanhToanRequest req) {
        TaiKhoan user = (TaiKhoan) request.getAttribute("currentUser");
        return ResponseEntity.ok(thanhToanService.thanhToanEscrow(user, req));
    }

    @GetMapping("/lich-su")
    public ResponseEntity<List<Map<String, Object>>> history(HttpServletRequest request) {
        TaiKhoan user = (TaiKhoan) request.getAttribute("currentUser");
        return ResponseEntity.ok(thanhToanService.lichSuGiaoDich(user.getMaTK()));
    }
}
