package com.doan.backend.repository;

import com.doan.backend.entity.AnhGiao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface AnhGiaoRepository extends JpaRepository<AnhGiao, Integer> {
    List<AnhGiao> findByChuyen_MaChuyen(Integer maChuyen);

    @Transactional
    void deleteByChuyen_MaChuyen(Integer maChuyen);
}
