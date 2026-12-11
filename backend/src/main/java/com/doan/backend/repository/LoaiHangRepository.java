package com.doan.backend.repository;

import com.doan.backend.entity.LoaiHang;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface LoaiHangRepository extends JpaRepository<LoaiHang, Integer> {
    Optional<LoaiHang> findByTenLoaiHang(String tenLoaiHang);
}