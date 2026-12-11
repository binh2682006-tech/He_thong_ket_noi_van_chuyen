package com.doan.backend.repository;

import com.doan.backend.entity.TaiXe;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TaiXeRepository extends JpaRepository<TaiXe, Integer> {
    boolean existsByCccd(String cccd);
    boolean existsByCccdAndMaTXNot(String cccd, Integer maTX);
    boolean existsBySoGPLX(String soGPLX);
    boolean existsBySoGPLXAndMaTXNot(String soGPLX, Integer maTX);
    List<TaiXe> findByTrangThaiDuyetOrderByMaTXDesc(String trangThaiDuyet);
}
