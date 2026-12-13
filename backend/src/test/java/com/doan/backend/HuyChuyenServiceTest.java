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
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class HuyChuyenServiceTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private TaiKhoanRepository taiKhoanRepo;
    @Autowired private TaiXeRepository taiXeRepo;
    @Autowired private XeRepository xeRepo;
    @Autowired private HangGplxRepository hangRepo;
    @Autowired private LoaiHangRepository loaiHangRepo;
    @Autowired private LoaiXeRepository loaiXeRepo;
    @Autowired private TrangThaiChuyenRepository trangThaiRepo;
    @Autowired private BaiDangRepository baiDangRepo;
    @Autowired private BaoGiaRepository baoGiaRepo;
    @Autowired private ChuyenRepository chuyenRepo;
    @Autowired private GiaoDichRepository giaoDichRepo;
    @Autowired private HuyChuyenRepository huyChuyenRepo;
    @Autowired private ViRepository viRepo;
    @Autowired private GiaoDichViRepository gdViRepo;
    @Autowired private PhienDangNhapRepository phienRepo;
    @Autowired private OtpRepository otpRepo;
    @Autowired private ThongBaoRepository thongBaoRepo;
    @Autowired private NhatKyRepository nhatKyRepo;

    private String login(String email, String pass) throws Exception {
        MvcResult res = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"sdtHoacEmail\":\"" + email + "\",\"matKhau\":\"" + pass + "\"}"))
                .andExpect(status().isOk())
                .andReturn();
        Matcher m = Pattern.compile("\"token\"\\s*:\\s*\"([^\"]+)\"").matcher(res.getResponse().getContentAsString());
        assertTrue(m.find());
        return m.group(1);
    }

    private Chuyen createTrip(TaiKhoan khach, TaiXe tx, Xe xe, int step, BigDecimal amount) {
        BaiDang bd = baiDangRepo.save(BaiDang.builder()
                .khachHang(khach)
                .loaiHang(loaiHangRepo.findByTenLoaiHang("Hàng tiêu dùng").orElseThrow())
                .loaiXe(xe.getLoaiXe())
                .tieuDe("CANCEL_TEST_" + UUID.randomUUID().toString().substring(0, 5))
                .diemLay("Q1").diemGiao("Q7")
                .khoiLuongKg(new BigDecimal("10")).thoiGianLay(LocalDateTime.now().plusDays(1))
                .giaMongMuon(amount).giaoNhanh(false).phiDichVuThem(BigDecimal.ZERO)
                .nguoiNhan("A").sdtNguoiNhan("0911111111").trangThai("Đã chọn tài xế").build());

        BaoGia bg = baoGiaRepo.save(BaoGia.builder()
                .baiDang(bd).taiXe(tx).xe(xe).giaBao(amount)
                .tgLayDuKien(LocalDateTime.now().plusDays(1))
                .tgGiaoDuKien(LocalDateTime.now().plusDays(1).plusHours(2))
                .hieuLucDen(LocalDateTime.now().plusHours(24))
                .trangThai("Được chọn").build());

        Chuyen c = chuyenRepo.save(Chuyen.builder()
                .baoGia(bg).trangThaiChuyen(trangThaiRepo.findByThuTu(step).orElseThrow()).khachDaNhan(false).build());

        giaoDichRepo.save(GiaoDich.builder()
                .chuyen(c).maGDCong("CANCEL-GD-" + UUID.randomUUID().toString().substring(0, 8))
                .soTien(amount).phuongThuc("VNPay").trangThai("Đang giữ trung gian").build());
        return c;
    }

    @Test
    void cancelSyncsBaiDangAndBlocksFurtherActions() throws Exception {
        String khachToken = login("khach@demo.com", "Demo1234");
        String driverToken = login("taixe@demo.com", "Demo1234");
        TaiKhoan khach = taiKhoanRepo.findBySdtOrEmail("khach@demo.com", "khach@demo.com").orElseThrow();
        TaiKhoan driverTk = taiKhoanRepo.findBySdtOrEmail("taixe@demo.com", "taixe@demo.com").orElseThrow();
        TaiXe tx = taiXeRepo.findById(driverTk.getMaTK()).orElseThrow();
        Xe xe = xeRepo.findById("59X1-12345").orElseThrow();

        Chuyen c = createTrip(khach, tx, xe, 1, new BigDecimal("200000"));
        Integer maBD = c.getBaoGia().getBaiDang().getMaBD();
        Integer maChuyen = c.getMaChuyen();

        try {
            mockMvc.perform(post("/api/chuyen/" + maChuyen + "/huy")
                            .header("Authorization", "Bearer " + khachToken)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"lyDo\":\"Khách đổi ý\"}"))
                    .andExpect(status().isOk());

            assertEquals("Đã hủy", baiDangRepo.findById(maBD).orElseThrow().getTrangThai());

            mockMvc.perform(get("/api/chuyen/" + maChuyen)
                            .header("Authorization", "Bearer " + khachToken))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.daHuy").value(true))
                    .andExpect(jsonPath("$.lyDoHuy").value("Khách đổi ý"))
                    .andExpect(jsonPath("$.tenNguoiHuy").isNotEmpty())
                    .andExpect(jsonPath("$.thoiGianHuy").isNotEmpty());

            mockMvc.perform(patch("/api/chuyen/" + maChuyen + "/buoc-tiep-theo")
                            .header("Authorization", "Bearer " + driverToken))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message", containsString("đã bị hủy")));

            mockMvc.perform(post("/api/chuyen/" + maChuyen + "/vi-tri")
                            .header("Authorization", "Bearer " + driverToken)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"viDo\":10.76,\"kinhDo\":106.70}"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message", containsString("đã bị hủy")));

            mockMvc.perform(post("/api/thanh-toan/escrow")
                            .header("Authorization", "Bearer " + khachToken)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"maChuyen\":" + maChuyen + ",\"phuongThuc\":\"VNPay\"}"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message", containsString("đã bị hủy")));

            mockMvc.perform(post("/api/chuyen/" + maChuyen + "/xac-nhan-nhan")
                            .header("Authorization", "Bearer " + khachToken))
                    .andExpect(status().isBadRequest());
        } finally {
            huyChuyenRepo.findById(maChuyen).ifPresent(huyChuyenRepo::delete);
            gdViRepo.deleteByChuyen_MaChuyen(maChuyen);
            giaoDichRepo.deleteByChuyen_MaChuyen(maChuyen);
            chuyenRepo.deleteById(maChuyen);
            baoGiaRepo.deleteByBaiDang_MaBD(maBD);
            baiDangRepo.deleteById(maBD);
        }
    }

    @Test
    void cancellationFeeAndDriverAutoLockOn3rdCancelShouldWork() throws Exception {
        String khachToken = login("khach@demo.com", "Demo1234");
        TaiKhoan khach = taiKhoanRepo.findBySdtOrEmail("khach@demo.com", "khach@demo.com").orElseThrow();

        String tmpEmail = "canceldriver18@demo.com";
        String tmpSdt = "0977889900";
        List<Chuyen> createdTrips = new ArrayList<>();

        // Clean any leftover
        taiKhoanRepo.findBySdtOrEmail(tmpSdt, tmpEmail).ifPresent(tk -> {
            huyChuyenRepo.deleteByNguoiHuy_MaTK(tk.getMaTK());
            gdViRepo.deleteByVi_MaTK(tk.getMaTK());
            viRepo.findById(tk.getMaTK()).ifPresent(viRepo::delete);
            xeRepo.deleteByTaiXe_MaTX(tk.getMaTK());
            taiXeRepo.findById(tk.getMaTK()).ifPresent(taiXeRepo::delete);
            thongBaoRepo.deleteByTaiKhoan_MaTK(tk.getMaTK());
            nhatKyRepo.deleteByTaiKhoan_MaTK(tk.getMaTK());
            otpRepo.deleteByTaiKhoan_MaTK(tk.getMaTK());
            phienRepo.deleteByTaiKhoan_MaTK(tk.getMaTK());
            taiKhoanRepo.delete(tk);
        });

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"maNhom\":2,\"hoTen\":\"Cancel Driver\",\"sdt\":\"0977889900\",\"email\":\"canceldriver18@demo.com\",\"matKhau\":\"Pass1234\"}"))
                .andExpect(status().isOk());

        TaiKhoan dTk = taiKhoanRepo.findBySdtOrEmail(tmpSdt, tmpEmail).orElseThrow();
        String dToken = login(tmpEmail, "Pass1234");
        TaiXe tx = taiXeRepo.save(TaiXe.builder()
                .taiKhoan(dTk).ngaySinh(LocalDate.of(1994, 1, 1))
                .cccd("079094001818").soGPLX("GPLX1818")
                .hangGplx(hangRepo.findById("A1").orElseThrow())
                .ngayHetHanGPLX(LocalDate.now().plusYears(3))
                .trangThaiDuyet("Đã duyệt").build());
        Xe xe = xeRepo.save(Xe.builder()
                .bienSo("59C1-18181").taiXe(tx)
                .loaiXe(loaiXeRepo.findByTenLoaiXe("Xe máy").orElseThrow())
                .taiTrongKg(new BigDecimal("30")).hanBaoHiem(LocalDate.now().plusYears(1)).build());

        try {
            // 1. Customer cancels step 2 on 500k trip -> driver receives 100k fee (20%)
            Chuyen c1 = createTrip(khach, tx, xe, 2, new BigDecimal("500000"));
            createdTrips.add(c1);
            mockMvc.perform(post("/api/chuyen/" + c1.getMaChuyen() + "/huy")
                            .header("Authorization", "Bearer " + khachToken)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"lyDo\":\"Đổi ý\"}"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.phiHuy").value(100000));

            assertEquals(0, new BigDecimal("100000").compareTo(viRepo.findById(dTk.getMaTK()).orElseThrow().getSoDu()));

            // 2. Cancel at step 4 -> blocked 400
            Chuyen cStep4 = createTrip(khach, tx, xe, 4, new BigDecimal("100000"));
            createdTrips.add(cStep4);
            mockMvc.perform(post("/api/chuyen/" + cStep4.getMaChuyen() + "/huy")
                            .header("Authorization", "Bearer " + khachToken)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"lyDo\":\"Hủy trễ\"}"))
                    .andExpect(status().isBadRequest());

            // 3. Driver cancels 3 trips -> 3rd cancel locks driver account & revokes session (401)
            for (int i = 1; i <= 3; i++) {
                Chuyen cd = createTrip(khach, tx, xe, 1, new BigDecimal("100000"));
                createdTrips.add(cd);
                mockMvc.perform(post("/api/chuyen/" + cd.getMaChuyen() + "/huy")
                                .header("Authorization", "Bearer " + dToken)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{\"lyDo\":\"Hư xe lần " + i + "\"}"))
                        .andExpect(status().isOk())
                        .andExpect(jsonPath("$.taiKhoanBiKhoa").value(i == 3));
            }

            assertEquals("Bị khóa", taiKhoanRepo.findById(dTk.getMaTK()).orElseThrow().getTrangThai());
            mockMvc.perform(get("/api/auth/me").header("Authorization", "Bearer " + dToken))
                    .andExpect(status().isUnauthorized());
        } finally {
            for (Chuyen c : createdTrips) {
                huyChuyenRepo.findById(c.getMaChuyen()).ifPresent(huyChuyenRepo::delete);
                gdViRepo.deleteByChuyen_MaChuyen(c.getMaChuyen());
                giaoDichRepo.deleteByChuyen_MaChuyen(c.getMaChuyen());
                Integer maBD = c.getBaoGia().getBaiDang().getMaBD();
                chuyenRepo.deleteById(c.getMaChuyen());
                baoGiaRepo.deleteByBaiDang_MaBD(maBD);
                baiDangRepo.deleteById(maBD);
            }
            gdViRepo.deleteByVi_MaTK(dTk.getMaTK());
            viRepo.findById(dTk.getMaTK()).ifPresent(viRepo::delete);
            xeRepo.deleteByTaiXe_MaTX(dTk.getMaTK());
            taiXeRepo.findById(dTk.getMaTK()).ifPresent(taiXeRepo::delete);
            thongBaoRepo.deleteByTaiKhoan_MaTK(dTk.getMaTK());
            nhatKyRepo.deleteByTaiKhoan_MaTK(dTk.getMaTK());
            otpRepo.deleteByTaiKhoan_MaTK(dTk.getMaTK());
            phienRepo.deleteByTaiKhoan_MaTK(dTk.getMaTK());
            taiKhoanRepo.deleteById(dTk.getMaTK());
        }
    }
}
