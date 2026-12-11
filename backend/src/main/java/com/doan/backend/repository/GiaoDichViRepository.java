package com.doan.backend.repository;

import com.doan.backend.entity.GiaoDichVi;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface GiaoDichViRepository extends JpaRepository<GiaoDichVi, Integer> {
    List<GiaoDichVi> findByVi_MaTKOrderByThoiGianDesc(Integer maTK);

    @Transactional
    void deleteByChuyen_MaChuyen(Integer maChuyen);

    @Transactional
    void deleteByVi_MaTK(Integer maTK);
}
