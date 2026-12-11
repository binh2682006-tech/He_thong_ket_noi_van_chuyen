package com.doan.backend.repository;

import com.doan.backend.entity.BaoGia;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface BaoGiaRepository extends JpaRepository<BaoGia, Integer> {
    boolean existsByBaiDang_MaBDAndTaiXe_MaTXAndTrangThai(Integer maBD, Integer maTX, String trangThai);
    List<BaoGia> findByBaiDang_MaBDOrderByGiaBaoAsc(Integer maBD);
    List<BaoGia> findByTaiXe_MaTXOrderByMaBGDesc(Integer maTX);

    @Transactional
    void deleteByBaiDang_MaBD(Integer maBD);
}
