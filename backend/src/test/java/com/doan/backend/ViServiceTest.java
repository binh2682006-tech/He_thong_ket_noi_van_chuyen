package com.doan.backend;

import com.doan.backend.entity.*;
import com.doan.backend.repository.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class ViServiceTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private TaiKhoanRepository taiKhoanRepo;
    @Autowired private TaiXeRepository taiXeRepo;
    @Autowired private XeRepository xeRepo;
    @Autowired private LoaiHangRepository loaiHangRepo;
    @Autowired private LoaiXeRepository loaiXeRepo;
    @Autowired private TrangThaiChuyenRepository trangThaiRepo;
    @Autowired private NganHangRepository nganHangRepo;
    @Autowired private BaiDangRepository baiDangRepo;
    @Autowired private BaoGiaRepository baoGiaRepo;
    @Autowired private ChuyenRepository chuyenRepo;
    @Autowired private GiaoDichRepository giaoDichRepo;
    @Autowired private ViRepository viRepo;
    @Autowired private GiaoDichViRepository gdViRepo;
    @Autowired private RutTienRepository rutTienRepo;
    @Autowired private LichSuTrangThaiRepository lichSuRepo;

    private String login(String email) throws Exception {
        MvcResult res = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"sdtHoacEmail\":\"" + email + "\",\"matKhau\":\"Demo1234\"}"))
                .andExpect(status().isOk())
                .andReturn();
        Matcher m = Pattern.compile("\"token\"\\s*:\\s*\"([^\"]+)\"").matcher(res.getResponse().getContentAsString());
        assertTrue(m.find());
        return m.group(1);
    }

    @Test
    void disbursementCommissionAndWithdrawalRulesShouldWork() throws Exception {
        String khachToken = login("khach@demo.com");
        String driverToken = login("taixe@demo.com");
        String adminToken = login("admin@demo.com");

        TaiKhoan khach = taiKhoanRepo.findBySdtOrEmail("khach@demo.com", "khach@demo.com").orElseThrow();
        TaiKhoan driverTk = taiKhoanRepo.findBySdtOrEmail("taixe@demo.com", "taixe@demo.com").orElseThrow();

        // Record initial driver balance
        BigDecimal initialBal = viRepo.findById(driverTk.getMaTK()).map(Vi::getSoDu).orElse(BigDecimal.ZERO);

        BaiDang bd = baiDangRepo.save(BaiDang.builder()
                .khachHang(khach)
                .loaiHang(loaiHangRepo.findByTenLoaiHang("Đồ nội thất").orElseThrow())
                .loaiXe(loaiXeRepo.findByTenLoaiXe("Xe tải nhỏ").orElseThrow())
                .tieuDe("WALLET_TEST").diemLay("Q1").diemGiao("Q7")
                .khoiLuongKg(new BigDecimal("300")).thoiGianLay(LocalDateTime.now().plusDays(1))
                .giaMongMuon(new BigDecimal("500000")).giaoNhanh(false).phiDichVuThem(BigDecimal.ZERO)
                .nguoiNhan("Anh K").sdtNguoiNhan("0988888888").trangThai("Đã chọn tài xế").build());

        BaoGia bg = baoGiaRepo.save(BaoGia.builder()
                .baiDang(bd).taiXe(taiXeRepo.findById(driverTk.getMaTK()).orElseThrow())
                .xe(xeRepo.findById("51C-67890").orElseThrow())
                .giaBao(new BigDecimal("500000"))
                .tgLayDuKien(LocalDateTime.now().plusDays(1))
                .tgGiaoDuKien(LocalDateTime.now().plusDays(1).plusHours(2))
                .hieuLucDen(LocalDateTime.now().plusHours(24))
                .trangThai("Được chọn").build());

        Chuyen chuyen = chuyenRepo.save(Chuyen.builder()
                .baoGia(bg).trangThaiChuyen(trangThaiRepo.findByThuTu(4).orElseThrow())
                .tgGiaoThucTe(LocalDateTime.now()).khachDaNhan(false).build());

        giaoDichRepo.save(GiaoDich.builder()
                .chuyen(chuyen).maGDCong("WALLET-GD-" + System.currentTimeMillis())
                .soTien(new BigDecimal("500000")).phuongThuc("VNPay")
                .trangThai("Đang giữ trung gian").build());

        Integer maRT = null;
        try {
            // Confirm trip step 5 -> 500k - 10% (50k) = +450k to driver wallet
            mockMvc.perform(post("/api/chuyen/" + chuyen.getMaChuyen() + "/xac-nhan-nhan")
                            .header("Authorization", "Bearer " + khachToken))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.thuTu").value(5));

            BigDecimal afterDisburse = viRepo.findById(driverTk.getMaTK()).orElseThrow().getSoDu();
            assertEquals(0, initialBal.add(new BigDecimal("450000")).compareTo(afterDisburse));

            GiaoDich gd = giaoDichRepo.findTopByChuyen_MaChuyenOrderByThoiGianDesc(chuyen.getMaChuyen()).orElseThrow();
            assertEquals(0, new BigDecimal("50000").compareTo(gd.getHoaHong()));
            assertEquals(0, new BigDecimal("450000").compareTo(gd.getTienGiaiNgan()));

            NganHang nh = nganHangRepo.findAll().get(0);

            // Withdraw 50k (< TS06 100k) -> 400
            mockMvc.perform(post("/api/vi/rut-tien")
                            .header("Authorization", "Bearer " + driverToken)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    {"maNH":%d,"soTaiKhoan":"1234567890","tenChuTK":"Trần Văn Tài Xế","soTien":50000}
                                    """.formatted(nh.getMaNH())))
                    .andExpect(status().isBadRequest());

            // Withdraw with wrong owner name -> 400
            mockMvc.perform(post("/api/vi/rut-tien")
                            .header("Authorization", "Bearer " + driverToken)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    {"maNH":%d,"soTaiKhoan":"1234567890","tenChuTK":"Người Lạ","soTien":200000}
                                    """.formatted(nh.getMaNH())))
                    .andExpect(status().isBadRequest());

            // Withdraw 200k valid -> 200
            MvcResult rtRes = mockMvc.perform(post("/api/vi/rut-tien")
                            .header("Authorization", "Bearer " + driverToken)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    {"maNH":%d,"soTaiKhoan":"1234567890","tenChuTK":"Trần Văn Tài Xế","soTien":200000}
                                    """.formatted(nh.getMaNH())))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.trangThai").value("Chờ xử lý"))
                    .andReturn();
            Matcher mRt = Pattern.compile("\"maRT\"\\s*:\\s*(\\d+)").matcher(rtRes.getResponse().getContentAsString());
            assertTrue(mRt.find());
            maRT = Integer.parseInt(mRt.group(1));

            // Admin rejects withdrawal -> refunds 200k back to wallet
            mockMvc.perform(patch("/api/admin/rut-tien/" + maRT)
                            .header("Authorization", "Bearer " + adminToken)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"trangThai\":\"Từ chối\"}"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.trangThai").value("Từ chối"));

            BigDecimal afterReject = viRepo.findById(driverTk.getMaTK()).orElseThrow().getSoDu();
            assertEquals(0, afterDisburse.compareTo(afterReject));
        } finally {
            if (maRT != null) rutTienRepo.deleteById(maRT);
            gdViRepo.deleteByChuyen_MaChuyen(chuyen.getMaChuyen());
            lichSuRepo.deleteByChuyen_MaChuyen(chuyen.getMaChuyen());
            giaoDichRepo.deleteByChuyen_MaChuyen(chuyen.getMaChuyen());
            chuyenRepo.deleteById(chuyen.getMaChuyen());
            baoGiaRepo.deleteByBaiDang_MaBD(bd.getMaBD());
            baiDangRepo.deleteById(bd.getMaBD());
        }
    }
}
