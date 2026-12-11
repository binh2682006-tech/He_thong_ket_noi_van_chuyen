package com.doan.backend.controller;

import com.doan.backend.dto.AuthResponse;
import com.doan.backend.dto.ChangePasswordRequest;
import com.doan.backend.dto.UpdateProfileRequest;
import com.doan.backend.entity.TaiKhoan;
import com.doan.backend.service.ProfileService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/profile")
@RequiredArgsConstructor
public class ProfileController {
    private final ProfileService profileService;

    @GetMapping
    public ResponseEntity<AuthResponse> getProfile(HttpServletRequest request) {
        TaiKhoan user = (TaiKhoan) request.getAttribute("currentUser");
        String token = (String) request.getAttribute("currentToken");
        return ResponseEntity.ok(profileService.getProfile(user.getMaTK(), token));
    }

    @PutMapping
    public ResponseEntity<AuthResponse> updateProfile(HttpServletRequest request,
                                                      @Valid @RequestBody UpdateProfileRequest req) {
        TaiKhoan user = (TaiKhoan) request.getAttribute("currentUser");
        String token = (String) request.getAttribute("currentToken");
        return ResponseEntity.ok(profileService.updateProfile(user.getMaTK(), token, req));
    }

    @PutMapping("/password")
    public ResponseEntity<Map<String, String>> changePassword(HttpServletRequest request,
                                                              @Valid @RequestBody ChangePasswordRequest req) {
        TaiKhoan user = (TaiKhoan) request.getAttribute("currentUser");
        profileService.changePassword(user.getMaTK(), req);
        return ResponseEntity.ok(Map.of("message", "Đổi mật khẩu thành công"));
    }
}
