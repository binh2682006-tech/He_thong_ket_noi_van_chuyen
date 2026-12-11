package com.doan.backend.controller;

import com.doan.backend.dto.BanTinFilterRequest;
import com.doan.backend.entity.TaiKhoan;
import com.doan.backend.service.BanTinService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/ban-tin")
@RequiredArgsConstructor
public class BanTinController {
    private final BanTinService banTinService;

    @GetMapping
    public ResponseEntity<List<Map<String, Object>>> getFeed(BanTinFilterRequest filter,
                                                             HttpServletRequest request) {
        TaiKhoan user = (TaiKhoan) request.getAttribute("currentUser");
        return ResponseEntity.ok(banTinService.getBanTinPhuHop(user, filter));
    }
}
