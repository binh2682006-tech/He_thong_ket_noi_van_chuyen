package com.doan.backend.repository;

import com.doan.backend.entity.ThongBao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface ThongBaoRepository extends JpaRepository<ThongBao, Integer> {
    List<ThongBao> findTop30ByTaiKhoan_MaTKOrderByThoiGianDesc(Integer maTK);

    long countByTaiKhoan_MaTKAndDaDocFalse(Integer maTK);

    @Modifying
    @Transactional
    @Query("UPDATE ThongBao t SET t.daDoc = true WHERE t.taiKhoan.maTK = :maTK AND t.daDoc = false")
    int markAllReadByMaTK(@Param("maTK") Integer maTK);

    @Transactional
    void deleteByTaiKhoan_MaTK(Integer maTK);
}
