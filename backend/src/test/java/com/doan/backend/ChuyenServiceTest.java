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
class ChuyenServiceTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private TaiKhoanRepository taiKhoanRepo;
    @Autowired private TaiXeRepository taiXeRepo;
    @Autowired private XeRepository xeRepo;
    @Autowired private LoaiHangRepository loaiHangRepo;
    @Autowired private LoaiXeRepository loaiXeRepo;
    @Autowired private TrangThaiChuyenRepository trangThaiRepo;
    @Autowired private BaiDangRepository baiDangRepo;
    @Autowired private BaoGiaRepository baoGiaRepo;
    @Autowired private ChuyenRepository chuyenRepo;
    @Autowired private LichSuTrangThaiRepository lichSuRepo;
    @Autowired private AnhGiaoRepository anhGiaoRepo;
    @Autowired private GiaoDichRepository giaoDichRepo;
    @Autowired private GiaoDichViRepository gdViRepo;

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
    void fiveStepTripStateMachineEnforcesEscrowOrderAndProof() throws Exception {
        String khachToken = login("khach@demo.com");
        String driverToken = login("taixe@demo.com");

        TaiKhoan khach = taiKhoanRepo.findBySdtOrEmail("khach@demo.com", "khach@demo.com").orElseThrow();
        TaiKhoan driverTk = taiKhoanRepo.findBySdtOrEmail("taixe@demo.com", "taixe@demo.com").orElseThrow();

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
                .khachHang(khach)
                .loaiHang(loaiHangRepo.findByTenLoaiHang("Hàng tiêu dùng").orElseThrow())
                .loaiXe(loaiXeRepo.findByTenLoaiXe("Xe máy").orElseThrow())
                .tieuDe("TRIP_5STEP_TEST").diemLay("Q1").diemGiao("Q7")
                .khoiLuongKg(new BigDecimal("10")).thoiGianLay(LocalDateTime.now().plusDays(1))
                .giaMongMuon(new BigDecimal("100000")).giaoNhanh(false).phiDichVuThem(BigDecimal.ZERO)
                .nguoiNhan("Anh H").sdtNguoiNhan("0966666666").trangThai("Đã chọn tài xế").build());

        BaoGia bg = baoGiaRepo.save(BaoGia.builder()
                .baiDang(bd).taiXe(taiXeRepo.findById(driverTk.getMaTK()).orElseThrow())
                .xe(xeRepo.findById("59X1-12345").orElseThrow())
                .giaBao(new BigDecimal("100000"))
                .tgLayDuKien(LocalDateTime.now().plusDays(1))
                .tgGiaoDuKien(LocalDateTime.now().plusDays(1).plusHours(2))
                .hieuLucDen(LocalDateTime.now().plusHours(24))
                .trangThai("Được chọn").build());

        TrangThaiChuyen tt1 = trangThaiRepo.findByThuTu(1).orElseThrow();
        Chuyen chuyen = chuyenRepo.save(Chuyen.builder().baoGia(bg).trangThaiChuyen(tt1).khachDaNhan(false).build());
        lichSuRepo.save(LichSuTrangThai.builder().chuyen(chuyen).trangThaiChuyen(tt1).build());

        try {
            // Start trip without Escrow -> 400
            mockMvc.perform(patch("/api/chuyen/" + chuyen.getMaChuyen() + "/buoc-tiep-theo")
                            .header("Authorization", "Bearer " + driverToken))
                    .andExpect(status().isBadRequest());

            // Pay Escrow
            mockMvc.perform(post("/api/thanh-toan/escrow")
                            .header("Authorization", "Bearer " + khachToken)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"maChuyen\":" + chuyen.getMaChuyen() + ",\"phuongThuc\":\"VNPay\"}"))
                    .andExpect(status().isOk());

            // Skip step 1 -> 3 -> 400
            mockMvc.perform(patch("/api/chuyen/" + chuyen.getMaChuyen() + "/buoc-tiep-theo")
                            .header("Authorization", "Bearer " + driverToken)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"thuTuMucTieu\":3}"))
                    .andExpect(status().isBadRequest());

            // Step 1 -> 2 -> 3
            mockMvc.perform(patch("/api/chuyen/" + chuyen.getMaChuyen() + "/buoc-tiep-theo")
                            .header("Authorization", "Bearer " + driverToken))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.thuTu").value(2));

            mockMvc.perform(patch("/api/chuyen/" + chuyen.getMaChuyen() + "/buoc-tiep-theo")
                            .header("Authorization", "Bearer " + driverToken))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.thuTu").value(3));

            // Step 3 -> 4 without photo -> 400
            mockMvc.perform(patch("/api/chuyen/" + chuyen.getMaChuyen() + "/buoc-tiep-theo")
                            .header("Authorization", "Bearer " + driverToken)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"tinhTrangHang\":\"Nguyên vẹn\",\"danhSachAnh\":[]}"))
                    .andExpect(status().isBadRequest());

            // Step 3 -> 4 damaged without description -> 400
            mockMvc.perform(patch("/api/chuyen/" + chuyen.getMaChuyen() + "/buoc-tiep-theo")
                            .header("Authorization", "Bearer " + driverToken)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"tinhTrangHang\":\"Hư hỏng\",\"danhSachAnh\":[\"/uploads/deliveries/a.jpg\"]}"))
                    .andExpect(status().isBadRequest());

            // Step 3 -> 4 valid -> 200
            mockMvc.perform(patch("/api/chuyen/" + chuyen.getMaChuyen() + "/buoc-tiep-theo")
                            .header("Authorization", "Bearer " + driverToken)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"tinhTrangHang\":\"Nguyên vẹn\",\"danhSachAnh\":[\"/uploads/deliveries/ok.jpg\"]}"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.thuTu").value(4));

            // Step 4 -> 5 customer confirms -> 200
            mockMvc.perform(post("/api/chuyen/" + chuyen.getMaChuyen() + "/xac-nhan-nhan")
                            .header("Authorization", "Bearer " + khachToken))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.thuTu").value(5));

            assertEquals(5, lichSuRepo.findByChuyen_MaChuyenOrderByThoiGianAsc(chuyen.getMaChuyen()).size());
            assertEquals("Hoàn thành", baiDangRepo.findById(bd.getMaBD()).orElseThrow().getTrangThai());
        } finally {
            gdViRepo.deleteByChuyen_MaChuyen(chuyen.getMaChuyen());
            anhGiaoRepo.deleteByChuyen_MaChuyen(chuyen.getMaChuyen());
            lichSuRepo.deleteByChuyen_MaChuyen(chuyen.getMaChuyen());
            giaoDichRepo.deleteByChuyen_MaChuyen(chuyen.getMaChuyen());
            chuyenRepo.deleteById(chuyen.getMaChuyen());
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
