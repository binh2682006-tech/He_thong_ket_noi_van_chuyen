package com.doan.backend.repository;

import com.doan.backend.entity.DanhGia;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface DanhGiaRepository extends JpaRepository<DanhGia, Integer> {
    boolean existsByChuyen_MaChuyenAndNguoiDanhGia_MaTK(Integer maChuyen, Integer maTK);
    List<DanhGia> findByNguoiDuocDG_MaTKOrderByThoiGianDesc(Integer maTK);
    List<DanhGia> findByNguoiDanhGia_MaTKOrderByThoiGianDesc(Integer maTK);

    @Query("SELECT COALESCE(AVG(d.soSao), 0) FROM DanhGia d WHERE d.nguoiDuocDG.maTK = :maTK")
    Double findAvgRatingByUser(@Param("maTK") Integer maTK);

    long countByNguoiDuocDG_MaTK(Integer maTK);

    @Transactional
    void deleteByChuyen_MaChuyen(Integer maChuyen);
}
