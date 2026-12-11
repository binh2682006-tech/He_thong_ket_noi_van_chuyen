package com.doan.backend.repository;

import com.doan.backend.entity.LoaiKhieuNai;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface LoaiKhieuNaiRepository extends JpaRepository<LoaiKhieuNai, Integer> {
    Optional<LoaiKhieuNai> findByTenLoaiKN(String tenLoaiKN);
}