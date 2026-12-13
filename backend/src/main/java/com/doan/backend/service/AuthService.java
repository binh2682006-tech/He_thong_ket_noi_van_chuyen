package com.doan.backend.service;

import com.doan.backend.dto.AuthResponse;
import com.doan.backend.dto.ForgotPasswordRequest;
import com.doan.backend.dto.LoginRequest;
import com.doan.backend.dto.RegisterRequest;
import com.doan.backend.entity.NhomNguoiDung;
import com.doan.backend.entity.PhienDangNhap;
import com.doan.backend.entity.TaiKhoan;
import com.doan.backend.repository.NhomNguoiDungRepository;
import com.doan.backend.repository.PhienDangNhapRepository;
import com.doan.backend.repository.TaiKhoanRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final TaiKhoanRepository taiKhoanRepo;
    private final NhomNguoiDungRepository nhomRepo;
    private final PhienDangNhapRepository phienRepo;
    private final OtpService otpService;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Transactional
    public AuthResponse dangKy(RegisterRequest req) {
        if (Integer.valueOf(3).equals(req.getMaNhom())) {
            throw new RuntimeException("Không được phép tự đăng ký tài khoản Admin!");
        }
        if (taiKhoanRepo.existsBySdt(req.getSdt())) {
            throw new RuntimeException("Số điện thoại đã được đăng ký!");
        }
        if (taiKhoanRepo.existsByEmail(req.getEmail())) {
            throw new RuntimeException("Email đã được đăng ký!");
        }
        NhomNguoiDung nhom = nhomRepo.findById(req.getMaNhom())
                .orElseThrow(() -> new RuntimeException("Nhóm người dùng không tồn tại!"));

        TaiKhoan tk = TaiKhoan.builder()
                .nhomNguoiDung(nhom)
                .hoTen(req.getHoTen())
                .sdt(req.getSdt())
                .email(req.getEmail())
                .matKhauHash(passwordEncoder.encode(req.getMatKhau()))
                .diaChi(req.getDiaChi() != null ? req.getDiaChi().trim() : null)
                .trangThai("Hoạt động")
                .ngayTao(LocalDateTime.now())
                .build();

        TaiKhoan saved = taiKhoanRepo.save(tk);
        otpService.taoOtp(saved, "DANG_KY");
        return toAuthResponse(saved, null);
    }

    @Transactional
    public void datLaiMatKhau(ForgotPasswordRequest req) {
        TaiKhoan tk = otpService.xacThucOtp(req.getSdtHoacEmail(), req.getMaXacThuc(), "QUEN_MAT_KHAU");
        tk.setMatKhauHash(passwordEncoder.encode(req.getMatKhauMoi()));
        taiKhoanRepo.save(tk);
        phienRepo.deleteByTaiKhoan_MaTK(tk.getMaTK());
    }

    @Transactional
    public AuthResponse dangNhap(LoginRequest req) {
        TaiKhoan tk = taiKhoanRepo.findBySdtOrEmail(req.getSdtHoacEmail(), req.getSdtHoacEmail())
                .orElseThrow(() -> new RuntimeException("Sai SĐT/Email hoặc mật khẩu!"));

        if ("Bị khóa".equals(tk.getTrangThai())) {
            throw new RuntimeException("Tài khoản đã bị khóa: " + (tk.getLyDoKhoa() != null ? tk.getLyDoKhoa() : ""));
        }
        if (!passwordEncoder.matches(req.getMatKhau(), tk.getMatKhauHash())) {
            throw new RuntimeException("Sai SĐT/Email hoặc mật khẩu!");
        }

        String token = UUID.randomUUID().toString();
        PhienDangNhap phien = PhienDangNhap.builder()
                .taiKhoan(tk)
                .token(token)
                .hetHanLuc(LocalDateTime.now().plusDays(7))
                .build();
        phienRepo.save(phien);

        return toAuthResponse(tk, token);
    }

    @Transactional
    public void dangXuat(String token) {
        if (token != null && !token.isBlank()) {
            phienRepo.deleteByToken(token);
        }
    }

    public AuthResponse toAuthResponse(TaiKhoan tk, String token) {
        return AuthResponse.builder()
                .token(token)
                .maTK(tk.getMaTK())
                .hoTen(tk.getHoTen())
                .email(tk.getEmail())
                .sdt(tk.getSdt())
                .avatar(tk.getAvatar())
                .diaChi(tk.getDiaChi())
                .maNhom(tk.getNhomNguoiDung().getMaNhom())
                .vaiTro(tk.getNhomNguoiDung().getTenNhom())
                .build();
    }

    public String encodePassword(String rawPassword) {
        return passwordEncoder.encode(rawPassword);
    }

    public boolean matchesPassword(String rawPassword, String encodedPassword) {
        return passwordEncoder.matches(rawPassword, encodedPassword);
    }
}
