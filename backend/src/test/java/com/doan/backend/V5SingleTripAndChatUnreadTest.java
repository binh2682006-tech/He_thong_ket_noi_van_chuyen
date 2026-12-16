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
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class V5SingleTripAndChatUnreadTest {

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
    @Autowired private HuyChuyenRepository huyChuyenRepo;
    @Autowired private TinNhanRepository tinNhanRepo;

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

    private long extractLong(String json, String field) {
        Matcher m = Pattern.compile("\"" + field + "\"\\s*:\\s*(\\d+)").matcher(json);
        assertTrue(m.find(), "Missing field " + field + " in: " + json);
        return Long.parseLong(m.group(1));
    }

    @Test
    void driverHardBlockedToSingleActiveTripUntilDeliveredOrCancelled() throws Exception {
        String khachToken = login("khach@demo.com");
        String driverToken = login("taixe@demo.com");

        TaiKhoan khach = taiKhoanRepo.findBySdtOrEmail("khach@demo.com", "khach@demo.com").orElseThrow();
        TaiKhoan driverTk = taiKhoanRepo.findBySdtOrEmail("taixe@demo.com", "taixe@demo.com").orElseThrow();
        TaiXe driver = taiXeRepo.findById(driverTk.getMaTK()).orElseThrow();
        Xe truck = xeRepo.findById("51C-67890").orElseThrow();
        LoaiHang lh = loaiHangRepo.findByTenLoaiHang("Đồ nội thất").orElseThrow();
        LoaiXe xeTaiNho = loaiXeRepo.findByTenLoaiXe("Xe tải nhỏ").orElseThrow();
        TrangThaiChuyen tt4 = trangThaiRepo.findByThuTu(4).orElseThrow();

        // Tạm cất các chuyến đang chạy có sẵn (vd: demo c4) để test sạch, khôi phục trong finally
        Map<Integer, TrangThaiChuyen> originalStates = new HashMap<>();
        for (Chuyen active : chuyenRepo.findActiveTripsByDriver(driver.getMaTX())) {
            originalStates.put(active.getMaChuyen(), active.getTrangThaiChuyen());
            active.setTrangThaiChuyen(tt4);
            chuyenRepo.save(active);
        }

        BaiDang bd1 = baiDangRepo.save(BaiDang.builder()
                .khachHang(khach).loaiHang(lh).loaiXe(xeTaiNho)
                .tieuDe("V5_LOCK_POST_1").diemLay("Q1").diemGiao("Q7")
                .khoiLuongKg(new BigDecimal("100")).thoiGianLay(LocalDateTime.now().plusDays(1))
                .giaMongMuon(new BigDecimal("300000")).giaoNhanh(false).phiDichVuThem(BigDecimal.ZERO)
                .nguoiNhan("Anh V5A").sdtNguoiNhan("0911000001").trangThai("Đã duyệt").build());

        BaiDang bd2 = baiDangRepo.save(BaiDang.builder()
                .khachHang(khach).loaiHang(lh).loaiXe(xeTaiNho)
                .tieuDe("V5_LOCK_POST_2").diemLay("Q3").diemGiao("Q2")
                .khoiLuongKg(new BigDecimal("100")).thoiGianLay(LocalDateTime.now().plusDays(1))
                .giaMongMuon(new BigDecimal("300000")).giaoNhanh(false).phiDichVuThem(BigDecimal.ZERO)
                .nguoiNhan("Anh V5B").sdtNguoiNhan("0911000002").trangThai("Đã duyệt").build());

        Integer maChuyen1 = null;
        Integer maChuyenCancel = null;
        try {
            // 1. Khi chưa có chuyến đang chạy -> dangBan = false
            mockMvc.perform(get("/api/chuyen/dang-chay")
                            .header("Authorization", "Bearer " + driverToken))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.dangBan").value(false));

            String tgLay = LocalDateTime.now().plusDays(1).withNano(0).toString();
            String tgGiao = LocalDateTime.now().plusDays(1).plusHours(2).withNano(0).toString();

            // 2. Tài xế rảnh có thể gửi báo giá ở cả 2 bài đăng
            MvcResult q1Res = mockMvc.perform(post("/api/bao-gia")
                            .header("Authorization", "Bearer " + driverToken)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    {"maBD":%d,"bienSo":"51C-67890","giaBao":300000,"tgLayDuKien":"%s","tgGiaoDuKien":"%s"}
                                    """.formatted(bd1.getMaBD(), tgLay, tgGiao)))
                    .andExpect(status().isOk())
                    .andReturn();
            int maBG1 = (int) extractLong(q1Res.getResponse().getContentAsString(), "maBG");

            MvcResult q2Res = mockMvc.perform(post("/api/bao-gia")
                            .header("Authorization", "Bearer " + driverToken)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    {"maBD":%d,"bienSo":"51C-67890","giaBao":300000,"tgLayDuKien":"%s","tgGiaoDuKien":"%s"}
                                    """.formatted(bd2.getMaBD(), tgLay, tgGiao)))
                    .andExpect(status().isOk())
                    .andReturn();
            int maBG2 = (int) extractLong(q2Res.getResponse().getContentAsString(), "maBG");

            // 3. Khách chốt tài xế ở bd1 -> tạo chuyến step 1
            MvcResult chonRes = mockMvc.perform(post("/api/bao-gia/" + maBG1 + "/chon")
                            .header("Authorization", "Bearer " + khachToken))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.thuTu").value(1))
                    .andReturn();
            maChuyen1 = (int) extractLong(chonRes.getResponse().getContentAsString(), "maChuyen");

            // 4. Báo giá còn lại của tài xế ở bd2 tự động chuyển sang "Hết hạn"
            assertEquals("Hết hạn", baoGiaRepo.findById(maBG2).orElseThrow().getTrangThai());

            // 5. GET /api/chuyen/dang-chay trả dangBan = true với đúng maChuyen1
            mockMvc.perform(get("/api/chuyen/dang-chay")
                            .header("Authorization", "Bearer " + driverToken))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.dangBan").value(true))
                    .andExpect(jsonPath("$.maChuyen").value(maChuyen1))
                    .andExpect(jsonPath("$.thuTu").value(1));

            // 6. Đang bận -> chặn gửi báo giá mới (400)
            mockMvc.perform(post("/api/bao-gia")
                            .header("Authorization", "Bearer " + driverToken)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    {"maBD":%d,"bienSo":"51C-67890","giaBao":300000,"tgLayDuKien":"%s","tgGiaoDuKien":"%s"}
                                    """.formatted(bd2.getMaBD(), tgLay, tgGiao)))
                    .andExpect(status().isBadRequest());

            // 7. Đang bận -> chặn nhận đơn nhanh (400)
            mockMvc.perform(post("/api/bao-gia/nhan-nhanh")
                            .header("Authorization", "Bearer " + driverToken)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    {"maBD":%d,"bienSo":"51C-67890"}
                                    """.formatted(bd2.getMaBD())))
                    .andExpect(status().isBadRequest());

            // 8. Giả lập có 1 báo giá "Còn hiệu lực" của tài xế ở bd2 -> API báo taiXeDangBan=true và chặn chốt (400)
            BaoGia bg2Race = baoGiaRepo.save(BaoGia.builder()
                    .baiDang(bd2).taiXe(driver).xe(truck)
                    .giaBao(new BigDecimal("300000"))
                    .tgLayDuKien(LocalDateTime.now().plusDays(1))
                    .tgGiaoDuKien(LocalDateTime.now().plusDays(1).plusHours(2))
                    .hieuLucDen(LocalDateTime.now().plusHours(24))
                    .trangThai("Còn hiệu lực").build());

            mockMvc.perform(get("/api/bai-dang/" + bd2.getMaBD() + "/bao-gia")
                            .header("Authorization", "Bearer " + khachToken))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$[?(@.maBG == " + bg2Race.getMaBG() + ")].taiXeDangBan", hasItem(true)));

            mockMvc.perform(post("/api/bao-gia/" + bg2Race.getMaBG() + "/chon")
                            .header("Authorization", "Bearer " + khachToken))
                    .andExpect(status().isBadRequest());

            // 9. Khi chuyến 1 đạt bước 4 ("Đã giao") -> tài xế được mở khóa
            Chuyen c1 = chuyenRepo.findById(maChuyen1).orElseThrow();
            c1.setTrangThaiChuyen(tt4);
            chuyenRepo.save(c1);

            mockMvc.perform(get("/api/chuyen/dang-chay")
                            .header("Authorization", "Bearer " + driverToken))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.dangBan").value(false));

            // Khách chốt được báo giá bd2 -> tạo chuyến mới step 1
            MvcResult chon2Res = mockMvc.perform(post("/api/bao-gia/" + bg2Race.getMaBG() + "/chon")
                            .header("Authorization", "Bearer " + khachToken))
                    .andExpect(status().isOk())
                    .andReturn();
            maChuyenCancel = (int) extractLong(chon2Res.getResponse().getContentAsString(), "maChuyen");

            assertTrue(chuyenRepo.hasActiveTrip(driver.getMaTX()));

            // 10. Khi chuyến mới bị hủy qua API -> tài xế cũng được mở khóa ngay
            mockMvc.perform(post("/api/chuyen/" + maChuyenCancel + "/huy")
                            .header("Authorization", "Bearer " + khachToken)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"lyDo\":\"Test hủy mở khóa\"}"))
                    .andExpect(status().isOk());

            assertFalse(chuyenRepo.hasActiveTrip(driver.getMaTX()));
            mockMvc.perform(get("/api/chuyen/dang-chay")
                            .header("Authorization", "Bearer " + driverToken))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.dangBan").value(false));
        } finally {
            if (maChuyenCancel != null) {
                huyChuyenRepo.findById(maChuyenCancel).ifPresent(huyChuyenRepo::delete);
                lichSuRepo.deleteByChuyen_MaChuyen(maChuyenCancel);
                chuyenRepo.deleteById(maChuyenCancel);
            }
            if (maChuyen1 != null) {
                lichSuRepo.deleteByChuyen_MaChuyen(maChuyen1);
                chuyenRepo.deleteById(maChuyen1);
            }
            baoGiaRepo.deleteByBaiDang_MaBD(bd2.getMaBD());
            baoGiaRepo.deleteByBaiDang_MaBD(bd1.getMaBD());
            baiDangRepo.deleteById(bd2.getMaBD());
            baiDangRepo.deleteById(bd1.getMaBD());
            for (var entry : originalStates.entrySet()) {
                chuyenRepo.findById(entry.getKey()).ifPresent(c -> {
                    c.setTrangThaiChuyen(entry.getValue());
                    chuyenRepo.save(c);
                });
            }
        }
    }

    @Test
    void unreadChatCountIncrementsOnSendAndResetsWhenReceiverOpensConversation() throws Exception {
        String khachToken = login("khach@demo.com");
        String driverToken = login("taixe@demo.com");

        TaiKhoan khach = taiKhoanRepo.findBySdtOrEmail("khach@demo.com", "khach@demo.com").orElseThrow();
        TaiKhoan driverTk = taiKhoanRepo.findBySdtOrEmail("taixe@demo.com", "taixe@demo.com").orElseThrow();
        LoaiHang lh = loaiHangRepo.findByTenLoaiHang("Hàng tiêu dùng").orElseThrow();
        LoaiXe xeMay = loaiXeRepo.findByTenLoaiXe("Xe máy").orElseThrow();

        BaiDang bd = baiDangRepo.save(BaiDang.builder()
                .khachHang(khach).loaiHang(lh).loaiXe(xeMay)
                .tieuDe("V5_CHAT_UNREAD_TEST").diemLay("Q1").diemGiao("Q4")
                .khoiLuongKg(new BigDecimal("10")).thoiGianLay(LocalDateTime.now().plusDays(1))
                .giaMongMuon(new BigDecimal("80000")).giaoNhanh(false).phiDichVuThem(BigDecimal.ZERO)
                .nguoiNhan("Anh Chat").sdtNguoiNhan("0911000009").trangThai("Đã duyệt").build());

        try {
            MvcResult beforeDriverRes = mockMvc.perform(get("/api/tin-nhan/chua-doc")
                            .header("Authorization", "Bearer " + driverToken))
                    .andExpect(status().isOk())
                    .andReturn();
            long beforeDriverUnread = extractLong(beforeDriverRes.getResponse().getContentAsString(), "unreadCount");

            MvcResult beforeKhachRes = mockMvc.perform(get("/api/tin-nhan/chua-doc")
                            .header("Authorization", "Bearer " + khachToken))
                    .andExpect(status().isOk())
                    .andReturn();
            long beforeKhachUnread = extractLong(beforeKhachRes.getResponse().getContentAsString(), "unreadCount");

            // Khách gửi 2 tin nhắn cho tài xế
            for (int i = 1; i <= 2; i++) {
                mockMvc.perform(post("/api/tin-nhan")
                                .header("Authorization", "Bearer " + khachToken)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                        {"maBD":%d,"maNguoiNhan":%d,"noiDung":"Tin nhắn test chưa đọc #%d"}
                                        """.formatted(bd.getMaBD(), driverTk.getMaTK(), i)))
                        .andExpect(status().isOk())
                        .andExpect(jsonPath("$.daDoc").value(false));
            }

            // Tài xế thấy unreadCount tăng thêm 2
            mockMvc.perform(get("/api/tin-nhan/chua-doc")
                            .header("Authorization", "Bearer " + driverToken))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.unreadCount").value(beforeDriverUnread + 2));

            // Khách (người gửi) không bị tăng unreadCount
            mockMvc.perform(get("/api/tin-nhan/chua-doc")
                            .header("Authorization", "Bearer " + khachToken))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.unreadCount").value(beforeKhachUnread));

            // Danh sách hội thoại của tài xế hiển thị soChuaDoc = 2 ở bài đăng bd
            mockMvc.perform(get("/api/tin-nhan/hoi-thoai")
                            .header("Authorization", "Bearer " + driverToken))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$[?(@.maBD == " + bd.getMaBD() + ")].soChuaDoc", hasItem(2)));

            // Tài xế mở hội thoại -> tự động đánh dấu đã đọc
            mockMvc.perform(get("/api/tin-nhan")
                            .param("maBD", String.valueOf(bd.getMaBD()))
                            .param("doiTacId", String.valueOf(khach.getMaTK()))
                            .header("Authorization", "Bearer " + driverToken))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.length()").value(2));

            // Số tin chưa đọc của tài xế giảm về đúng mức ban đầu, soChuaDoc = 0
            mockMvc.perform(get("/api/tin-nhan/chua-doc")
                            .header("Authorization", "Bearer " + driverToken))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.unreadCount").value(beforeDriverUnread));

            mockMvc.perform(get("/api/tin-nhan/hoi-thoai")
                            .header("Authorization", "Bearer " + driverToken))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$[?(@.maBD == " + bd.getMaBD() + ")].soChuaDoc", hasItem(0)));
        } finally {
            tinNhanRepo.deleteByBaiDang_MaBD(bd.getMaBD());
            baiDangRepo.deleteById(bd.getMaBD());
        }
    }
}
