package com.doan.backend.controller;

import com.doan.backend.dto.*;
import com.doan.backend.entity.Otp;
import com.doan.backend.entity.TaiKhoan;
import com.doan.backend.service.AuthService;
import com.doan.backend.service.OtpService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;
    private final OtpService otpService;

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest req) {
        return ResponseEntity.ok(authService.dangKy(req));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest req) {
        return ResponseEntity.ok(authService.dangNhap(req));
    }

    @PostMapping("/logout")
    public ResponseEntity<Map<String, String>> logout(HttpServletRequest request) {
        String token = (String) request.getAttribute("currentToken");
        authService.dangXuat(token);
        return ResponseEntity.ok(Map.of("message", "Đăng xuất thành công"));
    }

    @GetMapping("/me")
    public ResponseEntity<AuthResponse> me(HttpServletRequest request) {
        TaiKhoan currentUser = (TaiKhoan) request.getAttribute("currentUser");
        String token = (String) request.getAttribute("currentToken");
        return ResponseEntity.ok(authService.toAuthResponse(currentUser, token));
    }

    @PostMapping("/otp/send")
    public ResponseEntity<Map<String, Object>> sendOtp(@Valid @RequestBody OtpSendRequest req) {
        Otp otp = otpService.guiOtp(req.getSdtHoacEmail(), req.getMucDich());
        return ResponseEntity.ok(Map.of(
                "message", "Đã gửi mã OTP (Dev: " + otp.getMaXacThuc() + ")",
                "hetHanLuc", otp.getHetHanLuc().toString()
        ));
    }

    @PostMapping("/otp/verify")
    public ResponseEntity<Map<String, String>> verifyOtp(@Valid @RequestBody OtpVerifyRequest req) {
        otpService.xacThucOtp(req.getSdtHoacEmail(), req.getMaXacThuc(), req.getMucDich());
        return ResponseEntity.ok(Map.of("message", "Xác thực OTP thành công"));
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<Map<String, String>> forgotPassword(@Valid @RequestBody ForgotPasswordRequest req) {
        authService.datLaiMatKhau(req);
        return ResponseEntity.ok(Map.of("message", "Đặt lại mật khẩu thành công. Vui lòng đăng nhập lại."));
    }
}
