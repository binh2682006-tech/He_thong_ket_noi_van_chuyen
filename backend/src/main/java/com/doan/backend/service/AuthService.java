package com.doan.backend.service;

import com.doan.backend.dto.LoginRequest;
import com.doan.backend.dto.RegisterRequest;
import com.doan.backend.entity.NhomNguoiDung;
import com.doan.backend.entity.TaiKhoan;
import com.doan.backend.repository.NhomNguoiDungRepository;
import com.doan.backend.repository.TaiKhoanRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final TaiKhoanRepository taiKhoanRepo;
    private final NhomNguoiDungRepository nhomRepo;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public TaiKhoan dangKy(RegisterRequest req) {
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
                .trangThai("Hoạt động")
                .ngayTao(LocalDateTime.now())
                .build();

        return taiKhoanRepo.save(tk);
    }

    public Map<String, Object> dangNhap(LoginRequest req) {
        TaiKhoan tk = taiKhoanRepo.findBySdtOrEmail(req.getSdtHoacEmail(), req.getSdtHoacEmail())
                .orElseThrow(() -> new RuntimeException("Sai SĐT/Email hoặc mật khẩu!"));

        if ("Bị khóa".equals(tk.getTrangThai())) {
            throw new RuntimeException("Tài khoản đã bị khóa: " + tk.getLyDoKhoa());
        }
        if (!passwordEncoder.matches(req.getMatKhau(), tk.getMatKhauHash())) {
            throw new RuntimeException("Sai SĐT/Email hoặc mật khẩu!");
        }

        return Map.of(
                "message", "Đăng nhập thành công",
                "maTK", tk.getMaTK(),
                "hoTen", tk.getHoTen(),
                "vaiTro", tk.getNhomNguoiDung().getTenNhom());
    }
}
