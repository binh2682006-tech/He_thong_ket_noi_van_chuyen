package com.doan.backend.service;

import com.doan.backend.dto.BaoCaoResponse;
import com.doan.backend.dto.DoiSoatRowDto;
import com.doan.backend.dto.KhoaTaiKhoanRequest;
import com.doan.backend.dto.ThamSoUpdateRequest;
import com.doan.backend.entity.*;
import com.doan.backend.repository.*;
import com.lowagie.text.Document;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class AdminSystemService {
    private final TaiKhoanRepository taiKhoanRepo;
    private final PhienDangNhapRepository phienRepo;
    private final NhatKyRepository nhatKyRepo;
    private final ThamSoRepository thamSoRepo;
    private final BaiDangRepository baiDangRepo;
    private final ChuyenRepository chuyenRepo;
    private final HuyChuyenRepository huyChuyenRepo;
    private final KhieuNaiRepository khieuNaiRepo;
    private final GiaoDichRepository giaoDichRepo;
    private final NhatKyService nhatKyService;

    public List<Map<String, Object>> getDanhSachTaiKhoan() {
        return taiKhoanRepo.findAll().stream().map(tk -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("maTK", tk.getMaTK());
            m.put("hoTen", tk.getHoTen());
            m.put("email", tk.getEmail());
            m.put("sdt", tk.getSdt());
            m.put("vaiTro", tk.getNhomNguoiDung().getTenNhom());
            m.put("trangThai", tk.getTrangThai());
            m.put("lyDoKhoa", tk.getLyDoKhoa());
            m.put("ngayTao", tk.getNgayTao());
            return m;
        }).toList();
    }

    @Transactional
    public Map<String, Object> khoaHoacMoTaiKhoan(Integer maTK, TaiKhoan admin, KhoaTaiKhoanRequest req) {
        TaiKhoan tk = taiKhoanRepo.findById(maTK)
                .orElseThrow(() -> new NoSuchElementException("Không tìm thấy tài khoản #" + maTK));
        String status = req.getTrangThai().trim();
        if (!"Hoạt động".equals(status) && !"Bị khóa".equals(status)) {
            throw new RuntimeException("Trạng thái phải là 'Hoạt động' hoặc 'Bị khóa'!");
        }
        if ("Bị khóa".equals(status) && (req.getLyDoKhoa() == null || req.getLyDoKhoa().isBlank())) {
            throw new RuntimeException("Bắt buộc nhập lý do khi khóa tài khoản!");
        }
        if ("Bị khóa".equals(status)) {
            if (tk.getNhomNguoiDung() != null && "Admin".equals(tk.getNhomNguoiDung().getTenNhom())) {
                throw new RuntimeException("Không được phép khóa tài khoản Admin!");
            }
            if (admin != null && tk.getMaTK().equals(admin.getMaTK())) {
                throw new RuntimeException("Admin không được tự khóa tài khoản của chính mình!");
            }
        }

        tk.setTrangThai(status);
        tk.setLyDoKhoa("Bị khóa".equals(status) ? req.getLyDoKhoa().trim() : null);
        taiKhoanRepo.save(tk);

        if ("Bị khóa".equals(status)) {
            phienRepo.deleteByTaiKhoan_MaTK(maTK);
        }

        nhatKyService.ghiNhatKy(admin.getMaTK(),
                "Bị khóa".equals(status) ? "KHOA_TAI_KHOAN" : "MO_KHOA_TAI_KHOAN",
                "TAIKHOAN", String.valueOf(maTK),
                "Trạng thái: " + status + (tk.getLyDoKhoa() != null ? " - " + tk.getLyDoKhoa() : ""));

        return Map.of("maTK", tk.getMaTK(), "trangThai", tk.getTrangThai(),
                "lyDoKhoa", tk.getLyDoKhoa() != null ? tk.getLyDoKhoa() : "");
    }

    public List<Map<String, Object>> traCuuNhatKy(String hanhDong) {
        List<NhatKy> list = (hanhDong == null || hanhDong.isBlank())
                ? nhatKyRepo.findTop100ByOrderByThoiGianDesc()
                : nhatKyRepo.findByHanhDongOrderByThoiGianDesc(hanhDong);
        return list.stream().map(nk -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("maNK", nk.getMaNK());
            m.put("nguoiThucHien", nk.getTaiKhoan() != null ? nk.getTaiKhoan().getHoTen() : "Hệ thống");
            m.put("hanhDong", nk.getHanhDong());
            m.put("doiTuong", nk.getDoiTuong());
            m.put("maDoiTuong", nk.getMaDoiTuong());
            m.put("chiTiet", nk.getChiTiet());
            m.put("thoiGian", nk.getThoiGian());
            return m;
        }).toList();
    }

    public List<ThamSo> getAllThamSo() {
        return thamSoRepo.findAll();
    }

    @Transactional
    public ThamSo capNhatThamSo(TaiKhoan admin, ThamSoUpdateRequest req) {
        ThamSo ts = thamSoRepo.findById(req.getMaTS())
                .orElseThrow(() -> new NoSuchElementException("Không tìm thấy tham số " + req.getMaTS()));
        kiemTraMienGiaTriThamSo(ts.getMaTS(), req.getGiaTri());
        BigDecimal oldVal = ts.getGiaTri();
        ts.setGiaTri(req.getGiaTri());
        if (req.getGhiChu() != null) {
            ts.setGhiChu(req.getGhiChu());
        }
        ThamSo saved = thamSoRepo.save(ts);
        nhatKyService.ghiNhatKy(admin.getMaTK(), "SUA_THAM_SO", "THAMSO", ts.getMaTS(),
                ts.getMaTS() + ": " + oldVal + " -> " + ts.getGiaTri());
        return saved;
    }

    private void kiemTraMienGiaTriThamSo(String maTS, BigDecimal giaTri) {
        if (giaTri == null) {
            throw new RuntimeException("Giá trị tham số không được trống!");
        }
        BigDecimal min;
        BigDecimal max;
        switch (maTS) {
            case "TS01" -> { min = BigDecimal.ZERO; max = BigDecimal.valueOf(100); }
            case "TS02" -> { min = BigDecimal.ZERO; max = BigDecimal.valueOf(100); }
            case "TS03" -> { min = BigDecimal.ONE; max = BigDecimal.valueOf(168); }
            case "TS04" -> { min = BigDecimal.ONE; max = BigDecimal.valueOf(720); }
            case "TS05" -> { min = BigDecimal.ONE; max = BigDecimal.valueOf(90); }
            case "TS06" -> { min = BigDecimal.ZERO; max = BigDecimal.valueOf(100_000_000); }
            case "TS07" -> { min = BigDecimal.ONE; max = BigDecimal.valueOf(60); }
            case "TS08" -> { min = BigDecimal.ONE; max = BigDecimal.valueOf(10); }
            case "TS09" -> { min = BigDecimal.ONE; max = BigDecimal.valueOf(720); }
            case "TS10" -> { min = BigDecimal.valueOf(16); max = BigDecimal.valueOf(99); }
            case "TS11" -> { min = BigDecimal.ONE; max = BigDecimal.valueOf(100); }
            case "TS12" -> { min = BigDecimal.ONE; max = BigDecimal.valueOf(365); }
            case "TS13" -> { min = BigDecimal.valueOf(6); max = BigDecimal.valueOf(64); }
            default -> { return; }
        }
        if (giaTri.compareTo(min) < 0 || giaTri.compareTo(max) > 0) {
            throw new RuntimeException("Giá trị tham số " + maTS + " phải nằm trong khoảng "
                    + min.stripTrailingZeros().toPlainString() + " - "
                    + max.stripTrailingZeros().toPlainString() + "!");
        }
    }

    public BaoCaoResponse thongKeBaoCao(LocalDate tuNgay, LocalDate denNgay) {
        LocalDate from = (tuNgay != null) ? tuNgay : LocalDate.now().minusMonths(1);
        LocalDate to = (denNgay != null) ? denNgay : LocalDate.now();
        if (from.isAfter(to)) {
            throw new RuntimeException("Từ ngày phải nhỏ hơn hoặc bằng đến ngày!");
        }
        LocalDateTime startDt = from.atStartOfDay();
        LocalDateTime endDt = to.plusDays(1).atStartOfDay().minusSeconds(1);

        List<GiaoDich> gds = giaoDichRepo.findByThoiGianBetweenOrderByThoiGianDesc(startDt, endDt);
        BigDecimal doanhThu = BigDecimal.ZERO;
        BigDecimal hoaHong = BigDecimal.ZERO;
        BigDecimal giaiNgan = BigDecimal.ZERO;
        BigDecimal hoanTien = BigDecimal.ZERO;

        for (GiaoDich gd : gds) {
            if (!"Thất bại".equals(gd.getTrangThai())) {
                doanhThu = doanhThu.add(gd.getSoTien());
            }
            if (gd.getHoaHong() != null) hoaHong = hoaHong.add(gd.getHoaHong());
            if (gd.getTienGiaiNgan() != null) giaiNgan = giaiNgan.add(gd.getTienGiaiNgan());
            if ("Đã hoàn tiền".equals(gd.getTrangThai())) {
                BigDecimal daGiaiNgan = gd.getTienGiaiNgan() != null ? gd.getTienGiaiNgan() : BigDecimal.ZERO;
                BigDecimal hh = gd.getHoaHong() != null ? gd.getHoaHong() : BigDecimal.ZERO;
                hoanTien = hoanTien.add(gd.getSoTien().subtract(daGiaiNgan).subtract(hh));
            }
        }

        return BaoCaoResponse.builder()
                .tuNgay(from)
                .denNgay(to)
                .tongBaiDang(baiDangRepo.countByNgayDangBetween(startDt, endDt))
                .tongChuyenHoanThanh(chuyenRepo.countHoanThanhTrongKhoang(startDt, endDt))
                .tongHuyChuyen(huyChuyenRepo.countByThoiGianHuyBetween(startDt, endDt))
                .tongKhieuNai(khieuNaiRepo.countByThoiGianGuiBetween(startDt, endDt))
                .tongDoanhThuCuoc(doanhThu)
                .tongHoaHong(hoaHong)
                .tongGiaiNgan(giaiNgan)
                .tongHoanTien(hoanTien)
                .build();
    }

    public List<DoiSoatRowDto> doiSoatGiaoDich() {
        return giaoDichRepo.findAll().stream().map(gd -> DoiSoatRowDto.builder()
                .maGD(gd.getMaGD())
                .maChuyen(gd.getChuyen().getMaChuyen())
                .maGDCong(gd.getMaGDCong())
                .soTienHeThong(gd.getSoTien())
                .soTienCongThanhToan(gd.getSoTien())
                .hoaHong(gd.getHoaHong() != null ? gd.getHoaHong() : BigDecimal.ZERO)
                .tienGiaiNgan(gd.getTienGiaiNgan() != null ? gd.getTienGiaiNgan() : BigDecimal.ZERO)
                .trangThai(gd.getTrangThai())
                .chenhLech(BigDecimal.ZERO)
                .build()).toList();
    }

    public byte[] xuatBaoCaoExcel(LocalDate tuNgay, LocalDate denNgay) {
        BaoCaoResponse bc = thongKeBaoCao(tuNgay, denNgay);
        try (Workbook wb = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = wb.createSheet("BaoCao");
            String[][] rows = {
                    {"Chi so", "Gia tri"},
                    {"Tu ngay", String.valueOf(bc.getTuNgay())},
                    {"Den ngay", String.valueOf(bc.getDenNgay())},
                    {"Tong bai dang", String.valueOf(bc.getTongBaiDang())},
                    {"Tong chuyen hoan thanh", String.valueOf(bc.getTongChuyenHoanThanh())},
                    {"Tong huy chuyen", String.valueOf(bc.getTongHuyChuyen())},
                    {"Tong khieu nai", String.valueOf(bc.getTongKhieuNai())},
                    {"Tong doanh thu cuoc", String.valueOf(bc.getTongDoanhThuCuoc())},
                    {"Tong hoa hong", String.valueOf(bc.getTongHoaHong())},
                    {"Tong giai ngan", String.valueOf(bc.getTongGiaiNgan())},
                    {"Tong hoan tien", String.valueOf(bc.getTongHoanTien())}
            };
            for (int i = 0; i < rows.length; i++) {
                Row r = sheet.createRow(i);
                r.createCell(0).setCellValue(rows[i][0]);
                r.createCell(1).setCellValue(rows[i][1]);
            }
            wb.write(out);
            return out.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Lỗi xuất file Excel: " + e.getMessage());
        }
    }

    public byte[] xuatBaoCaoPdf(LocalDate tuNgay, LocalDate denNgay) {
        BaoCaoResponse bc = thongKeBaoCao(tuNgay, denNgay);
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Document doc = new Document();
            PdfWriter.getInstance(doc, out);
            doc.open();
            doc.add(new Paragraph("BAO CAO THONG KE HE THONG VAN TAI TTNPB"));
            doc.add(new Paragraph("Ky bao cao: " + bc.getTuNgay() + " -> " + bc.getDenNgay()));
            doc.add(new Paragraph(" "));
            PdfPTable table = new PdfPTable(2);
            table.addCell("Chi so");
            table.addCell("Gia tri");
            table.addCell("Tong bai dang");
            table.addCell(String.valueOf(bc.getTongBaiDang()));
            table.addCell("Tong chuyen hoan thanh");
            table.addCell(String.valueOf(bc.getTongChuyenHoanThanh()));
            table.addCell("Tong doanh thu cuoc");
            table.addCell(String.valueOf(bc.getTongDoanhThuCuoc()));
            table.addCell("Tong hoa hong");
            table.addCell(String.valueOf(bc.getTongHoaHong()));
            table.addCell("Tong giai ngan");
            table.addCell(String.valueOf(bc.getTongGiaiNgan()));
            table.addCell("Tong hoan tien");
            table.addCell(String.valueOf(bc.getTongHoanTien()));
            doc.add(table);
            doc.close();
            return out.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Lỗi xuất file PDF: " + e.getMessage());
        }
    }
}
