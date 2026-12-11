package com.doan.backend.service;

import com.doan.backend.entity.NhatKy;
import com.doan.backend.entity.TaiKhoan;
import com.doan.backend.repository.NhatKyRepository;
import com.doan.backend.repository.TaiKhoanRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class NhatKyService {
    private final NhatKyRepository nhatKyRepo;
    private final TaiKhoanRepository taiKhoanRepo;

    @Transactional
    public NhatKy ghiNhatKy(Integer maTK, String hanhDong, String doiTuong, String maDoiTuong, String chiTiet) {
        TaiKhoan tk = (maTK != null) ? taiKhoanRepo.findById(maTK).orElse(null) : null;
        return nhatKyRepo.save(NhatKy.builder()
                .taiKhoan(tk)
                .hanhDong(hanhDong)
                .doiTuong(doiTuong)
                .maDoiTuong(maDoiTuong)
                .chiTiet(chiTiet)
                .thoiGian(LocalDateTime.now())
                .build());
    }
}
