package com.doan.backend.repository;

import com.doan.backend.entity.BangChungKn;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface BangChungKnRepository extends JpaRepository<BangChungKn, Integer> {
    List<BangChungKn> findByKhieuNai_MaKN(Integer maKN);

    @Transactional
    void deleteByKhieuNai_MaKN(Integer maKN);
}
