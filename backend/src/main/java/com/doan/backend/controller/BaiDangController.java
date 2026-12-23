package com.doan.backend.controller;

import com.doan.backend.dto.BaiDangRequest;
import com.doan.backend.entity.TaiKhoan;
import com.doan.backend.service.BaiDangService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/bai-dang")
@RequiredArgsConstructor
public class BaiDangController {
    private final BaiDangService baiDangService;

    @PostMapping
    public ResponseEntity<Map<String, Object>> create(HttpServletRequest request,
                                                      @Valid @RequestBody BaiDangRequest req) {
        TaiKhoan user = (TaiKhoan) request.getAttribute("currentUser");
        return ResponseEntity.ok(baiDangService.taoBaiDang(user, req));
    }

    @GetMapping("/cua-toi")
    public ResponseEntity<List<Map<String, Object>>> myPosts(HttpServletRequest request) {
        TaiKhoan user = (TaiKhoan) request.getAttribute("currentUser");
        return ResponseEntity.ok(baiDangService.getBaiDangCuaToi(user.getMaTK()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> detail(@PathVariable Integer id) {
        return ResponseEntity.ok(baiDangService.getChiTiet(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> update(@PathVariable Integer id,
                                                      HttpServletRequest request,
                                                      @Valid @RequestBody BaiDangRequest req) {
        TaiKhoan user = (TaiKhoan) request.getAttribute("currentUser");
        return ResponseEntity.ok(baiDangService.capNhatBaiDang(id, user, req));
    }

    @PatchMapping("/{id}/tang-gia")
    public ResponseEntity<Map<String, Object>> boostPrice(@PathVariable Integer id,
                                                          HttpServletRequest request,
                                                          @RequestBody Map<String, Object> body) {
        TaiKhoan user = (TaiKhoan) request.getAttribute("currentUser");
        Object raw = body == null ? null : body.get("giaMoi");
        if (raw == null || String.valueOf(raw).isBlank()) {
            throw new RuntimeException("Thiếu giá mới (giaMoi)!");
        }
        BigDecimal giaMoi;
        try {
            giaMoi = new BigDecimal(String.valueOf(raw).trim());
        } catch (NumberFormatException e) {
            throw new RuntimeException("Giá mới không hợp lệ!");
        }
        return ResponseEntity.ok(baiDangService.tangGiaBaiDang(id, user, giaMoi));
    }

    @PatchMapping("/{id}/huy")
    public ResponseEntity<Map<String, Object>> cancel(@PathVariable Integer id, HttpServletRequest request) {
        TaiKhoan user = (TaiKhoan) request.getAttribute("currentUser");
        return ResponseEntity.ok(baiDangService.huyBaiDang(id, user));
    }
}
