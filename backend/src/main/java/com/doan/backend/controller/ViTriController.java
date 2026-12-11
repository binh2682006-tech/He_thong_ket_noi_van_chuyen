package com.doan.backend.controller;

import com.doan.backend.dto.ViTriRequest;
import com.doan.backend.entity.TaiKhoan;
import com.doan.backend.service.ViTriService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/chuyen/{maChuyen}/vi-tri")
@RequiredArgsConstructor
public class ViTriController {
    private final ViTriService viTriService;

    @PostMapping
    public ResponseEntity<Map<String, Object>> postLocation(@PathVariable Integer maChuyen,
                                                            @Valid @RequestBody ViTriRequest req,
                                                            HttpServletRequest request) {
        TaiKhoan user = (TaiKhoan) request.getAttribute("currentUser");
        return ResponseEntity.ok(viTriService.capNhatViTri(maChuyen, user, req));
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> getLocation(@PathVariable Integer maChuyen,
                                                           HttpServletRequest request) {
        TaiKhoan user = (TaiKhoan) request.getAttribute("currentUser");
        return ResponseEntity.ok(viTriService.getViTriChuyen(maChuyen, user));
    }
}
