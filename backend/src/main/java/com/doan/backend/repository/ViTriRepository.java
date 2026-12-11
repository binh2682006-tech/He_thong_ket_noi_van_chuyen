package com.doan.backend.repository;

import com.doan.backend.entity.ViTri;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

public interface ViTriRepository extends JpaRepository<ViTri, Integer> {
    List<ViTri> findByChuyen_MaChuyenOrderByThoiGianAsc(Integer maChuyen);
    Optional<ViTri> findTopByChuyen_MaChuyenOrderByThoiGianDesc(Integer maChuyen);

    @Transactional
    void deleteByChuyen_MaChuyen(Integer maChuyen);
}
