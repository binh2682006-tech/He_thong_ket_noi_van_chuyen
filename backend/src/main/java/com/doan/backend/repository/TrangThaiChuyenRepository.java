package com.doan.backend.repository;

import com.doan.backend.entity.TrangThaiChuyen;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface TrangThaiChuyenRepository extends JpaRepository<TrangThaiChuyen, Integer> {
    Optional<TrangThaiChuyen> findByThuTu(Integer thuTu);
}