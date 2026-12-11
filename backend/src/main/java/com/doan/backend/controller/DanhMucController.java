package com.doan.backend.controller;

import com.doan.backend.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/danh-muc")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class DanhMucController {

    private final HangGplxRepository hangGplxRepo;
    private final LoaiXeRepository loaiXeRepo;
    private final LoaiHangRepository loaiHangRepo;
    private final TrangThaiChuyenRepository trangThaiChuyenRepo;
    private final LoaiKhieuNaiRepository loaiKhieuNaiRepo;
    private final NganHangRepository nganHangRepo;
    private final LoaiGdViRepository loaiGdViRepo;

    @GetMapping("/hang-gplx")
    public ResponseEntity<?> getHangGplx() {
        return ResponseEntity.ok(hangGplxRepo.findAll());
    }

    @GetMapping("/loai-xe")
    public ResponseEntity<?> getLoaiXe() {
        return ResponseEntity.ok(loaiXeRepo.findAll());
    }

    @GetMapping("/loai-hang")
    public ResponseEntity<?> getLoaiHang() {
        return ResponseEntity.ok(loaiHangRepo.findAll());
    }

    @GetMapping("/trang-thai-chuyen")
    public ResponseEntity<?> getTrangThaiChuyen() {
        return ResponseEntity.ok(trangThaiChuyenRepo.findAll());
    }

    @GetMapping("/loai-khieu-nai")
    public ResponseEntity<?> getLoaiKhieuNai() {
        return ResponseEntity.ok(loaiKhieuNaiRepo.findAll());
    }

    @GetMapping("/ngan-hang")
    public ResponseEntity<?> getNganHang() {
        return ResponseEntity.ok(nganHangRepo.findAll());
    }

    @GetMapping("/loai-gd-vi")
    public ResponseEntity<?> getLoaiGdVi() {
        return ResponseEntity.ok(loaiGdViRepo.findAll());
    }
}