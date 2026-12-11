package com.doan.backend.repository;

import com.doan.backend.entity.RutTien;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface RutTienRepository extends JpaRepository<RutTien, Integer> {
    List<RutTien> findByVi_MaTKOrderByThoiGianYCDesc(Integer maTK);
    List<RutTien> findByTrangThaiOrderByThoiGianYCAsc(String trangThai);

    @Transactional
    void deleteByVi_MaTK(Integer maTK);
}
