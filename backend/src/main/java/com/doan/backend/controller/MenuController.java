package com.doan.backend.controller;

import com.doan.backend.entity.TaiKhoan;
import com.doan.backend.service.PhanQuyenService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/menu")
@RequiredArgsConstructor
public class MenuController {
    private final PhanQuyenService phanQuyenService;

    @GetMapping("/me")
    public ResponseEntity<List<Map<String, Object>>> getMyMenu(HttpServletRequest request) {
        TaiKhoan currentUser = (TaiKhoan) request.getAttribute("currentUser");
        return ResponseEntity.ok(phanQuyenService.getMenuTheoNhom(currentUser.getNhomNguoiDung().getMaNhom()));
    }
}
