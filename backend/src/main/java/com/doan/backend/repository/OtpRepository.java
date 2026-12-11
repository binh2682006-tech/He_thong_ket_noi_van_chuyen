package com.doan.backend.repository;

import com.doan.backend.entity.Otp;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

public interface OtpRepository extends JpaRepository<Otp, Integer> {
    Optional<Otp> findTopByTaiKhoan_MaTKAndMucDichOrderByMaOTPDesc(Integer maTK, String mucDich);

    @Transactional
    void deleteByTaiKhoan_MaTKAndMucDich(Integer maTK, String mucDich);

    @Transactional
    void deleteByTaiKhoan_MaTK(Integer maTK);
}
