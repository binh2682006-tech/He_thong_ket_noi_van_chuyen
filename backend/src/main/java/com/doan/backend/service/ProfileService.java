package com.doan.backend.service;

import com.doan.backend.dto.AuthResponse;
import com.doan.backend.dto.ChangePasswordRequest;
import com.doan.backend.dto.UpdateProfileRequest;
import com.doan.backend.entity.TaiKhoan;
import com.doan.backend.repository.TaiKhoanRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ProfileService {
    private final TaiKhoanRepository taiKhoanRepo;
    private final AuthService authService;

    public AuthResponse getProfile(Integer maTK, String token) {
        TaiKhoan tk = taiKhoanRepo.findById(maTK)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy tài khoản"));
        return authService.toAuthResponse(tk, token);
    }

    @Transactional
    public AuthResponse updateProfile(Integer maTK, String token, UpdateProfileRequest req) {
        TaiKhoan tk = taiKhoanRepo.findById(maTK)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy tài khoản"));
        tk.setHoTen(req.getHoTen().trim());
        tk.setDiaChi(req.getDiaChi());
        if (req.getAvatar() != null && !req.getAvatar().isBlank()) {
            tk.setAvatar(req.getAvatar());
        }
        return authService.toAuthResponse(taiKhoanRepo.save(tk), token);
    }

    @Transactional
    public void changePassword(Integer maTK, ChangePasswordRequest req) {
        TaiKhoan tk = taiKhoanRepo.findById(maTK)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy tài khoản"));
        if (!authService.matchesPassword(req.getMatKhauCu(), tk.getMatKhauHash())) {
            throw new RuntimeException("Mật khẩu cũ không chính xác!");
        }
        tk.setMatKhauHash(authService.encodePassword(req.getMatKhauMoi()));
        taiKhoanRepo.save(tk);
    }
}
