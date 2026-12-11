package com.doan.backend.repository;

import com.doan.backend.entity.TinNhan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface TinNhanRepository extends JpaRepository<TinNhan, Integer> {
    @Query("""
            SELECT t FROM TinNhan t
            WHERE t.baiDang.maBD = :maBD
              AND (:maBG IS NULL OR t.baoGia.maBG = :maBG)
              AND ((t.nguoiGui.maTK = :u1 AND t.nguoiNhan.maTK = :u2)
                OR (t.nguoiGui.maTK = :u2 AND t.nguoiNhan.maTK = :u1))
            ORDER BY t.thoiGian ASC
            """)
    List<TinNhan> findConversation(@Param("maBD") Integer maBD,
                                   @Param("maBG") Integer maBG,
                                   @Param("u1") Integer u1,
                                   @Param("u2") Integer u2);

    @Query("""
            SELECT t FROM TinNhan t
            WHERE t.nguoiGui.maTK = :maTK OR t.nguoiNhan.maTK = :maTK
            ORDER BY t.thoiGian DESC
            """)
    List<TinNhan> findMyMessages(@Param("maTK") Integer maTK);

    @Transactional
    void deleteByBaiDang_MaBD(Integer maBD);
}
