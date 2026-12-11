package com.doan.backend.repository;

import com.doan.backend.entity.NganHang;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface NganHangRepository extends JpaRepository<NganHang, Integer> {
    Optional<NganHang> findByTenNH(String tenNH);
}