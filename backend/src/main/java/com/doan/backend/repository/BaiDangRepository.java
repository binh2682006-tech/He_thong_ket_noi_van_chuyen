package com.doan.backend.repository;

import com.doan.backend.entity.BaiDang;
import org.springframework.data.jpa.repository.JpaRepository;

import java.math.BigDecimal;
import java.util.List;

public interface BaiDangRepository extends JpaRepository<BaiDang, Integer> {
    boolean existsByTieuDe(String tieuDe);
    long countByNgayDangBetween(java.time.LocalDateTime from, java.time.LocalDateTime to);

    List<BaiDang> findByKhachHang_MaTKOrderByNgayDangDesc(Integer maKH);
    List<BaiDang> findByTrangThaiOrderByNgayDangDesc(String trangThai);
    List<BaiDang> findByTrangThaiAndKhoiLuongKgLessThanEqualOrderByNgayDangDesc(String trangThai, BigDecimal maxKg);
}
