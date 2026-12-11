package com.doan.backend.repository;

import com.doan.backend.entity.BaiDang;
import org.springframework.data.jpa.repository.JpaRepository;

import java.math.BigDecimal;
import java.util.List;

public interface BaiDangRepository extends JpaRepository<BaiDang, Integer> {
    List<BaiDang> findByKhachHang_MaTKOrderByNgayDangDesc(Integer maKH);
    List<BaiDang> findByTrangThaiOrderByNgayDangDesc(String trangThai);
    List<BaiDang> findByTrangThaiAndKhoiLuongKgLessThanEqualOrderByNgayDangDesc(String trangThai, BigDecimal maxKg);
}
