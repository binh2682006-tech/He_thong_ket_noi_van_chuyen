package com.doan.backend.controller;

import com.doan.backend.dto.GiayToRequest;
import com.doan.backend.dto.TaiXeProfileRequest;
import com.doan.backend.dto.XeRequest;
import com.doan.backend.entity.TaiKhoan;
import com.doan.backend.service.TaiXeService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/tai-xe")
@RequiredArgsConstructor
public class TaiXeController {
    private final TaiXeService taiXeService;

    @GetMapping("/ho-so")
    public ResponseEntity<Map<String, Object>> getHoSo(HttpServletRequest request) {
        TaiKhoan user = (TaiKhoan) request.getAttribute("currentUser");
        return ResponseEntity.ok(taiXeService.getHoSo(user.getMaTK()));
    }

    @PostMapping("/ho-so")
    public ResponseEntity<Map<String, Object>> createHoSo(HttpServletRequest request,
                                                          @Valid @RequestBody TaiXeProfileRequest req) {
        TaiKhoan user = (TaiKhoan) request.getAttribute("currentUser");
        return ResponseEntity.ok(taiXeService.luuHoSo(user, req));
    }

    @PutMapping("/ho-so")
    public ResponseEntity<Map<String, Object>> updateHoSo(HttpServletRequest request,
                                                          @Valid @RequestBody TaiXeProfileRequest req) {
        TaiKhoan user = (TaiKhoan) request.getAttribute("currentUser");
        return ResponseEntity.ok(taiXeService.luuHoSo(user, req));
    }

    @GetMapping("/xe")
    public ResponseEntity<List<Map<String, Object>>> getXe(HttpServletRequest request) {
        TaiKhoan user = (TaiKhoan) request.getAttribute("currentUser");
        return ResponseEntity.ok(taiXeService.getDanhSachXe(user.getMaTK()));
    }

    @PostMapping("/xe")
    public ResponseEntity<Map<String, Object>> addXe(HttpServletRequest request,
                                                     @Valid @RequestBody XeRequest req) {
        TaiKhoan user = (TaiKhoan) request.getAttribute("currentUser");
        return ResponseEntity.ok(taiXeService.themXe(user, req));
    }

    @PutMapping("/xe/{bienSo}")
    public ResponseEntity<Map<String, Object>> updateXe(@PathVariable String bienSo,
                                                        HttpServletRequest request,
                                                        @Valid @RequestBody XeRequest req) {
        TaiKhoan user = (TaiKhoan) request.getAttribute("currentUser");
        return ResponseEntity.ok(taiXeService.capNhatXe(user, bienSo, req));
    }

    @DeleteMapping("/xe/{bienSo}")
    public ResponseEntity<Map<String, String>> deleteXe(@PathVariable String bienSo, HttpServletRequest request) {
        TaiKhoan user = (TaiKhoan) request.getAttribute("currentUser");
        taiXeService.xoaXe(user, bienSo);
        return ResponseEntity.ok(Map.of("message", "Đã xóa phương tiện " + bienSo));
    }

    @GetMapping("/giay-to")
    public ResponseEntity<List<Map<String, Object>>> getGiayTo(HttpServletRequest request) {
        TaiKhoan user = (TaiKhoan) request.getAttribute("currentUser");
        return ResponseEntity.ok(taiXeService.getDanhSachGiayTo(user.getMaTK()));
    }

    @PostMapping("/giay-to")
    public ResponseEntity<Map<String, Object>> addGiayTo(HttpServletRequest request,
                                                         @Valid @RequestBody GiayToRequest req) {
        TaiKhoan user = (TaiKhoan) request.getAttribute("currentUser");
        return ResponseEntity.ok(taiXeService.themGiayTo(user, req));
    }

    @DeleteMapping("/giay-to/{maGT}")
    public ResponseEntity<Map<String, String>> deleteGiayTo(@PathVariable Integer maGT, HttpServletRequest request) {
        TaiKhoan user = (TaiKhoan) request.getAttribute("currentUser");
        taiXeService.xoaGiayTo(user, maGT);
        return ResponseEntity.ok(Map.of("message", "Đã xóa giấy tờ"));
    }
}
