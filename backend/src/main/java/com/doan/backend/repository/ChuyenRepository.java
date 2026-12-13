package com.doan.backend.repository;

import com.doan.backend.entity.Chuyen;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface ChuyenRepository extends JpaRepository<Chuyen, Integer> {
    Optional<Chuyen> findByBaoGia_MaBG(Integer maBG);
    List<Chuyen> findByBaoGia_BaiDang_KhachHang_MaTKOrderByMaChuyenDesc(Integer maKH);
    Optional<Chuyen> findFirstByBaoGia_BaiDang_MaBDOrderByMaChuyenDesc(Integer maBD);
    List<Chuyen> findByBaoGia_TaiXe_MaTXOrderByMaChuyenDesc(Integer maTX);
    List<Chuyen> findByTrangThaiChuyen_ThuTu(Integer thuTu);

    @Query("select count(c) from Chuyen c where c.trangThaiChuyen.thuTu = 5 "
            + "and c.tgXacNhanNhan between :from and :to")
    long countHoanThanhTrongKhoang(@Param("from") LocalDateTime from, @Param("to") LocalDateTime to);
}
