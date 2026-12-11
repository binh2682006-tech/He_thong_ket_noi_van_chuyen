package com.doan.backend.repository;

import com.doan.backend.entity.LichSuTrangThai;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface LichSuTrangThaiRepository extends JpaRepository<LichSuTrangThai, Integer> {
    List<LichSuTrangThai> findByChuyen_MaChuyenOrderByThoiGianAsc(Integer maChuyen);

    @Transactional
    void deleteByChuyen_MaChuyen(Integer maChuyen);
}
