package com.doan.backend.repository;

import com.doan.backend.entity.PhienDangNhap;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

public interface PhienDangNhapRepository extends JpaRepository<PhienDangNhap, Integer> {
    Optional<PhienDangNhap> findByToken(String token);

    @Transactional
    void deleteByToken(String token);

    @Transactional
    void deleteByTaiKhoan_MaTK(Integer maTK);
}
