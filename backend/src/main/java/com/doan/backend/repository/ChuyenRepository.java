package com.doan.backend.repository;

import com.doan.backend.entity.Chuyen;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ChuyenRepository extends JpaRepository<Chuyen, Integer> {
    Optional<Chuyen> findByBaoGia_MaBG(Integer maBG);
    List<Chuyen> findByBaoGia_BaiDang_KhachHang_MaTKOrderByMaChuyenDesc(Integer maKH);
    List<Chuyen> findByBaoGia_TaiXe_MaTXOrderByMaChuyenDesc(Integer maTX);
    List<Chuyen> findByTrangThaiChuyen_ThuTu(Integer thuTu);
}
