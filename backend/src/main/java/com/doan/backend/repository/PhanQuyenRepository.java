package com.doan.backend.repository;

import com.doan.backend.entity.PhanQuyen;
import com.doan.backend.entity.PhanQuyenId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PhanQuyenRepository extends JpaRepository<PhanQuyen, PhanQuyenId> {
    List<PhanQuyen> findByNhomNguoiDung_MaNhomAndXemTrueAndChucNang_HienThiMenuTrueOrderByChucNang_ThuTuAsc(Integer maNhom);

    Optional<PhanQuyen> findByNhomNguoiDung_MaNhomAndChucNang_Url(Integer maNhom, String url);
}
