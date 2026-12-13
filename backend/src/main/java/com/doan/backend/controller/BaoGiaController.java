package com.doan.backend.controller;

import com.doan.backend.dto.BaoGiaRequest;
import com.doan.backend.entity.TaiKhoan;
import com.doan.backend.service.BaoGiaService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class BaoGiaController {
    private final BaoGiaService baoGiaService;

    @PostMapping("/bao-gia")
    public ResponseEntity<Map<String, Object>> createQuote(HttpServletRequest request,
                                                           @Valid @RequestBody BaoGiaRequest req) {
        TaiKhoan user = (TaiKhoan) request.getAttribute("currentUser");
        return ResponseEntity.ok(baoGiaService.guiBaoGia(user, req));
    }

    @PostMapping("/bao-gia/nhan-nhanh")
    public ResponseEntity<Map<String, Object>> quickAccept(HttpServletRequest request,
                                                           @RequestBody Map<String, Object> body) {
        TaiKhoan user = (TaiKhoan) request.getAttribute("currentUser");
        Integer maBD = Integer.valueOf(body.get("maBD").toString());
        String bienSo = body.get("bienSo").toString();
        return ResponseEntity.ok(baoGiaService.nhanDonNhanh(user, maBD, bienSo));
    }

    @PatchMapping("/bao-gia/{id}/rut-lai")
    public ResponseEntity<Map<String, Object>> withdraw(@PathVariable Integer id, HttpServletRequest request) {
        TaiKhoan user = (TaiKhoan) request.getAttribute("currentUser");
        return ResponseEntity.ok(baoGiaService.rutLaiBaoGia(id, user));
    }

    @GetMapping("/bao-gia/cua-toi")
    public ResponseEntity<List<Map<String, Object>>> myQuotes(HttpServletRequest request) {
        TaiKhoan user = (TaiKhoan) request.getAttribute("currentUser");
        return ResponseEntity.ok(baoGiaService.getBaoGiaCuaToi(user));
    }

    @GetMapping("/bai-dang/{maBD}/bao-gia")
    public ResponseEntity<List<Map<String, Object>>> listByPost(@PathVariable Integer maBD) {
        return ResponseEntity.ok(baoGiaService.getBaoGiaTheoBaiDang(maBD));
    }

    @PostMapping("/bao-gia/{id}/chon")
    public ResponseEntity<Map<String, Object>> chooseDriver(@PathVariable Integer id, HttpServletRequest request) {
        TaiKhoan user = (TaiKhoan) request.getAttribute("currentUser");
        return ResponseEntity.ok(baoGiaService.chonTaiXe(id, user));
    }
}
