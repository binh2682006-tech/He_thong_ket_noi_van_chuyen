package com.doan.backend.repository;

import com.doan.backend.entity.TaiKhoan;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface TaiKhoanRepository extends JpaRepository<TaiKhoan, Integer> {
    boolean existsBySdt(String sdt);

    boolean existsByEmail(String email);

    Optional<TaiKhoan> findBySdtOrEmail(String sdt, String email);

    List<TaiKhoan> findByNhomNguoiDung_MaNhom(Integer maNhom);
}
