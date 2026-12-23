package com.doan.backend.controller;

import com.doan.backend.dto.BaoCaoResponse;
import com.doan.backend.dto.DoiSoatRowDto;
import com.doan.backend.dto.KhoaTaiKhoanRequest;
import com.doan.backend.dto.ThamSoUpdateRequest;
import com.doan.backend.entity.TaiKhoan;
import com.doan.backend.entity.ThamSo;
import com.doan.backend.exception.ForbiddenException;
import com.doan.backend.service.AdminSystemService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminSystemController {
    private final AdminSystemService adminSystemService;

    private TaiKhoan requireAdmin(HttpServletRequest request) {
        TaiKhoan user = (TaiKhoan) request.getAttribute("currentUser");
        if (!Integer.valueOf(3).equals(user.getNhomNguoiDung().getMaNhom())) {
            throw new ForbiddenException("Chỉ Admin mới có quyền truy cập chức năng quản trị hệ thống!");
        }
        return user;
    }

    @GetMapping("/tai-khoan")
    public ResponseEntity<List<Map<String, Object>>> listAccounts(HttpServletRequest request) {
        requireAdmin(request);
        return ResponseEntity.ok(adminSystemService.getDanhSachTaiKhoan());
    }

    @PatchMapping("/tai-khoan/{maTK}/trang-thai")
    public ResponseEntity<Map<String, Object>> toggleAccount(
            @PathVariable Integer maTK,
            @Valid @RequestBody KhoaTaiKhoanRequest req,
            HttpServletRequest request) {
        TaiKhoan admin = requireAdmin(request);
        return ResponseEntity.ok(adminSystemService.khoaHoacMoTaiKhoan(maTK, admin, req));
    }

    @GetMapping("/nhat-ky")
    public ResponseEntity<List<Map<String, Object>>> auditLogs(
            @RequestParam(required = false) String hanhDong,
            HttpServletRequest request) {
        requireAdmin(request);
        return ResponseEntity.ok(adminSystemService.traCuuNhatKy(hanhDong));
    }

    @GetMapping("/tham-so")
    public ResponseEntity<List<ThamSo>> getParams(HttpServletRequest request) {
        requireAdmin(request);
        return ResponseEntity.ok(adminSystemService.getAllThamSo());
    }

    @PutMapping("/tham-so")
    public ResponseEntity<ThamSo> updateParam(
            @Valid @RequestBody ThamSoUpdateRequest req,
            HttpServletRequest request) {
        TaiKhoan admin = requireAdmin(request);
        return ResponseEntity.ok(adminSystemService.capNhatThamSo(admin, req));
    }

    @GetMapping("/bao-cao")
    public ResponseEntity<BaoCaoResponse> report(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate tuNgay,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate denNgay,
            HttpServletRequest request) {
        requireAdmin(request);
        return ResponseEntity.ok(adminSystemService.thongKeBaoCao(tuNgay, denNgay));
    }

    @GetMapping("/bao-cao/export")
    public ResponseEntity<byte[]> exportReport(
            @RequestParam(defaultValue = "excel") String type,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate tuNgay,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate denNgay,
            HttpServletRequest request) {
        requireAdmin(request);
        if ("pdf".equalsIgnoreCase(type)) {
            byte[] pdf = adminSystemService.xuatBaoCaoPdf(tuNgay, denNgay);
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=bao_cao_van_tai.pdf")
                    .contentType(MediaType.APPLICATION_PDF)
                    .body(pdf);
        }
        byte[] xlsx = adminSystemService.xuatBaoCaoExcel(tuNgay, denNgay);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=bao_cao_van_tai.xlsx")
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(xlsx);
    }

    @GetMapping("/doi-soat")
    public ResponseEntity<List<DoiSoatRowDto>> reconciliation(HttpServletRequest request) {
        requireAdmin(request);
        return ResponseEntity.ok(adminSystemService.doiSoatGiaoDich());
    }

    @GetMapping("/chuyen-bi-phat")
    public ResponseEntity<Map<String, Object>> penalizedTrips(HttpServletRequest request) {
        requireAdmin(request);
        return ResponseEntity.ok(adminSystemService.thongKeChuyenBiPhat());
    }
}
