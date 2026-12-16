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
class BaoGiaServiceTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private TaiKhoanRepository taiKhoanRepo;
    @Autowired private LoaiHangRepository loaiHangRepo;
    @Autowired private LoaiXeRepository loaiXeRepo;
    @Autowired private BaiDangRepository baiDangRepo;
    @Autowired private BaoGiaRepository baoGiaRepo;
    @Autowired private ChuyenRepository chuyenRepo;
    @Autowired private LichSuTrangThaiRepository lichSuRepo;
    @Autowired private TrangThaiChuyenRepository trangThaiRepo;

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
    void quoteRulesCapacityDuplicateAndChooseDriverShouldWork() throws Exception {
        String khachToken = login("khach@demo.com");
        String driverToken = login("taixe@demo.com");

        TaiKhoan khach = taiKhoanRepo.findBySdtOrEmail("khach@demo.com", "khach@demo.com").orElseThrow();
        TaiKhoan driverTk = taiKhoanRepo.findBySdtOrEmail("taixe@demo.com", "taixe@demo.com").orElseThrow();
        LoaiHang lh = loaiHangRepo.findByTenLoaiHang("Đồ nội thất").orElseThrow();
        LoaiXe xeTaiNho = loaiXeRepo.findByTenLoaiXe("Xe tải nhỏ").orElseThrow();

        // Tạm chuyển các chuyến đang chạy sẵn (vd: demo c4) sang bước 4 trong thời gian test, khôi phục ở finally
        var pausedTrips = chuyenRepo.findActiveTripsByDriver(driverTk.getMaTK());
        var originalStates = new java.util.HashMap<Integer, TrangThaiChuyen>();
        TrangThaiChuyen tt4 = trangThaiRepo.findByThuTu(4).orElseThrow();
        for (Chuyen active : pausedTrips) {
            originalStates.put(active.getMaChuyen(), active.getTrangThaiChuyen());
            active.setTrangThaiChuyen(tt4);
            chuyenRepo.save(active);
        }

        BaiDang bd = baiDangRepo.save(BaiDang.builder()
                .khachHang(khach).loaiHang(lh).loaiXe(xeTaiNho)
                .tieuDe("QUOTE_TEST_POST").diemLay("Q1").diemGiao("Q7")
                .khoiLuongKg(new BigDecimal("200")).thoiGianLay(LocalDateTime.now().plusDays(1))
                .giaMongMuon(new BigDecimal("350000")).giaoNhanh(false).phiDichVuThem(BigDecimal.ZERO)
                .nguoiNhan("Anh E").sdtNguoiNhan("0933333333").trangThai("Đã duyệt").build());

        Integer maChuyen = null;
        try {
            String tgLay = LocalDateTime.now().plusDays(1).withNano(0).toString();
            String tgGiao = LocalDateTime.now().plusDays(1).plusHours(3).withNano(0).toString();

            // Using 30kg motorbike for 200kg goods -> 400
            mockMvc.perform(post("/api/bao-gia")
                            .header("Authorization", "Bearer " + driverToken)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    {"maBD":%d,"bienSo":"59X1-12345","giaBao":300000,"tgLayDuKien":"%s","tgGiaoDuKien":"%s"}
                                    """.formatted(bd.getMaBD(), tgLay, tgGiao)))
                    .andExpect(status().isBadRequest());

            // Giá báo vượt khung hợp lệ -> 400
            mockMvc.perform(post("/api/bao-gia")
                            .header("Authorization", "Bearer " + driverToken)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    {"maBD":%d,"bienSo":"51C-67890","giaBao":900000,"tgLayDuKien":"%s","tgGiaoDuKien":"%s"}
                                    """.formatted(bd.getMaBD(), tgLay, tgGiao)))
                    .andExpect(status().isBadRequest());

            // Valid quote using 1500kg truck -> 200
            MvcResult qRes = mockMvc.perform(post("/api/bao-gia")
                            .header("Authorization", "Bearer " + driverToken)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    {"maBD":%d,"bienSo":"51C-67890","giaBao":320000,"tgLayDuKien":"%s","tgGiaoDuKien":"%s"}
                                    """.formatted(bd.getMaBD(), tgLay, tgGiao)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.trangThai").value("Còn hiệu lực"))
                    .andReturn();
            Matcher mBg = Pattern.compile("\"maBG\"\\s*:\\s*(\\d+)").matcher(qRes.getResponse().getContentAsString());
            assertTrue(mBg.find());
            int maBG = Integer.parseInt(mBg.group(1));

            // Duplicate active quote by same driver on same post -> 400
            mockMvc.perform(post("/api/bao-gia")
                            .header("Authorization", "Bearer " + driverToken)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    {"maBD":%d,"bienSo":"51C-67890","giaBao":310000,"tgLayDuKien":"%s","tgGiaoDuKien":"%s"}
                                    """.formatted(bd.getMaBD(), tgLay, tgGiao)))
                    .andExpect(status().isBadRequest());

            // Customer chooses driver -> creates Chuyen step 1
            MvcResult chonRes = mockMvc.perform(post("/api/bao-gia/" + maBG + "/chon")
                            .header("Authorization", "Bearer " + khachToken))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.thuTu").value(1))
                    .andReturn();
            Matcher mCh = Pattern.compile("\"maChuyen\"\\s*:\\s*(\\d+)").matcher(chonRes.getResponse().getContentAsString());
            assertTrue(mCh.find());
            maChuyen = Integer.parseInt(mCh.group(1));

            assertEquals("Đã chọn tài xế", baiDangRepo.findById(bd.getMaBD()).orElseThrow().getTrangThai());
            assertEquals(1, lichSuRepo.findByChuyen_MaChuyenOrderByThoiGianAsc(maChuyen).size());
        } finally {
            if (maChuyen != null) {
                lichSuRepo.deleteByChuyen_MaChuyen(maChuyen);
                chuyenRepo.deleteById(maChuyen);
            }
            baoGiaRepo.deleteByBaiDang_MaBD(bd.getMaBD());
            baiDangRepo.deleteById(bd.getMaBD());
            for (var entry : originalStates.entrySet()) {
                chuyenRepo.findById(entry.getKey()).ifPresent(c -> {
                    c.setTrangThaiChuyen(entry.getValue());
                    chuyenRepo.save(c);
                });
            }
        }
    }
}
