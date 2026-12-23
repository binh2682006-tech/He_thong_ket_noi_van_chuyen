package com.doan.backend;

import com.doan.backend.entity.*;
import com.doan.backend.repository.*;
import com.doan.backend.scheduler.BaiDangLifecycleScheduler;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class V6AutoPublishBoostAndChatOfferTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private TaiKhoanRepository taiKhoanRepo;
    @Autowired private TaiXeRepository taiXeRepo;
    @Autowired private XeRepository xeRepo;
    @Autowired private LoaiHangRepository loaiHangRepo;
    @Autowired private LoaiXeRepository loaiXeRepo;
    @Autowired private BaiDangRepository baiDangRepo;
    @Autowired private BaoGiaRepository baoGiaRepo;
    @Autowired private TinNhanRepository tinNhanRepo;
    @Autowired private ThongBaoRepository thongBaoRepo;
    @Autowired private NhatKyRepository nhatKyRepo;
    @Autowired private BaiDangLifecycleScheduler scheduler;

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

    private int extractInt(String json, String field) {
        Matcher m = Pattern.compile("\"" + field + "\"\\s*:\\s*(\\d+)").matcher(json);
        assertTrue(m.find(), "Missing field " + field + " in: " + json);
        return Integer.parseInt(m.group(1));
    }

    private BaiDang taoBaiDang(TaiKhoan kh, String tieuDe, String tenLoaiXe, String khoiLuong,
                               String giaMongMuon, boolean giaoNhanh, LocalDateTime thoiGianLay,
                               LocalDateTime ngayDang) {
        return baiDangRepo.save(BaiDang.builder()
                .khachHang(kh)
                .loaiHang(loaiHangRepo.findByTenLoaiHang("Hàng tiêu dùng").orElseThrow())
                .loaiXe(loaiXeRepo.findByTenLoaiXe(tenLoaiXe).orElseThrow())
                .tieuDe(tieuDe)
                .diemLay("Quận 1").diemGiao("Quận 7")
                .khoiLuongKg(new BigDecimal(khoiLuong))
                .thoiGianLay(thoiGianLay)
                .giaMongMuon(new BigDecimal(giaMongMuon))
                .giaoNhanh(giaoNhanh)
                .phiDichVuThem(giaoNhanh ? new BigDecimal("25000") : BigDecimal.ZERO)
                .nguoiNhan("Anh V6").sdtNguoiNhan("0911000066")
                .trangThai("Đã duyệt")
                .ngayDang(ngayDang)
                .build());
    }

    private BaoGia taoBaoGia(BaiDang bd, TaiXe tx, Xe xe, String gia) {
        return baoGiaRepo.save(BaoGia.builder()
                .baiDang(bd).taiXe(tx).xe(xe)
                .giaBao(new BigDecimal(gia))
                .tgLayDuKien(LocalDateTime.now().plusDays(1))
                .tgGiaoDuKien(LocalDateTime.now().plusDays(1).plusHours(2))
                .hieuLucDen(LocalDateTime.now().plusHours(24))
                .trangThai("Còn hiệu lực").build());
    }

    private boolean coThongBao(Integer maTK, String loaiSuKien, String chuaChuoi) {
        List<ThongBao> list = thongBaoRepo.findTop30ByTaiKhoan_MaTKOrderByThoiGianDesc(maTK);
        return list.stream().anyMatch(tb -> loaiSuKien.equals(tb.getLoaiSuKien())
                && tb.getNoiDung() != null && tb.getNoiDung().contains(chuaChuoi));
    }

    // 1. Đăng đơn lên bản tin ngay + Hậu kiểm Admin gỡ bài vi phạm
    @Test
    void autoPublishAndPostModerationShouldWork() throws Exception {
        String khachToken = login("khach@demo.com");
        String adminToken = login("admin@demo.com");
        String driverToken = login("taixe@demo.com");

        TaiKhoan khach = taiKhoanRepo.findBySdtOrEmail("khach@demo.com", "khach@demo.com").orElseThrow();
        TaiKhoan driverTk = taiKhoanRepo.findBySdtOrEmail("taixe@demo.com", "taixe@demo.com").orElseThrow();
        TaiXe tx = taiXeRepo.findById(driverTk.getMaTK()).orElseThrow();
        Xe xe = xeRepo.findById("51C-67890").orElseThrow();
        LoaiHang lh = loaiHangRepo.findByTenLoaiHang("Hàng tiêu dùng").orElseThrow();
        LoaiXe lx = loaiXeRepo.findByTenLoaiXe("Xe máy").orElseThrow();
        String tgLay = LocalDateTime.now().plusDays(1).withNano(0).toString();

        MvcResult createRes = mockMvc.perform(post("/api/bai-dang")
                        .header("Authorization", "Bearer " + khachToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"maLoaiHang":%d,"maLoaiXe":%d,"tieuDe":"V6_AUTO_PUBLISH_TEST","diemLay":"Quận 1","diemGiao":"Quận 3","khoiLuongKg":10,"thoiGianLay":"%s","giaMongMuon":80000,"nguoiNhan":"Anh C","sdtNguoiNhan":"0911223344"}
                                """.formatted(lh.getMaLoaiHang(), lx.getMaLoaiXe(), tgLay)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.trangThai").value("Đã duyệt"))
                .andReturn();
        int maBD = extractInt(createRes.getResponse().getContentAsString(), "maBD");

        try {
            // Xuất hiện ngay trên bản tin tài xế
            mockMvc.perform(get("/api/ban-tin")
                            .header("Authorization", "Bearer " + driverToken))
                    .andExpect(status().isOk())
                    .andExpect(content().string(org.hamcrest.Matchers.containsString("V6_AUTO_PUBLISH_TEST")));

            // Có 1 báo giá còn hiệu lực -> Admin gỡ bài -> báo giá chuyển "Hết hạn"
            BaiDang bd = baiDangRepo.findById(maBD).orElseThrow();
            BaoGia bg = taoBaoGia(bd, tx, xe, "80000");

            mockMvc.perform(patch("/api/admin/bai-dang/" + maBD + "/duyet")
                            .header("Authorization", "Bearer " + adminToken)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"ketQua\":\"Từ chối\",\"lyDoTuChoi\":\"Bài đăng vi phạm quy định\"}"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.trangThai").value("Từ chối"));

            assertEquals("Hết hạn", baoGiaRepo.findById(bg.getMaBG()).orElseThrow().getTrangThai());
            assertTrue(coThongBao(khach.getMaTK(), "TU_CHOI_BAI_DANG", "V6_AUTO_PUBLISH_TEST"));
        } finally {
            tinNhanRepo.deleteByBaiDang_MaBD(maBD);
            baoGiaRepo.deleteByBaiDang_MaBD(maBD);
            baiDangRepo.deleteById(maBD);
        }
    }

    // 2. Gợi ý tăng giá & Tăng giá nhanh (Boost Price)
    @Test
    void boostSuggestionAndBoostPriceShouldWork() throws Exception {
        String khachToken = login("khach@demo.com");
        TaiKhoan khach = taiKhoanRepo.findBySdtOrEmail("khach@demo.com", "khach@demo.com").orElseThrow();

        // Đơn xe tải nhỏ (12km mặc định): giá đề xuất 280.000, khung hợp lệ 196.000 – 560.000
        BaiDang bd = taoBaiDang(khach, "V6_BOOST_TEST", "Xe tải nhỏ", "100", "300000", false,
                LocalDateTime.now().plusHours(3), LocalDateTime.now().minusMinutes(20));

        try {
            scheduler.processOpenPosts();

            BaiDang after = baiDangRepo.findById(bd.getMaBD()).orElseThrow();
            assertTrue(Boolean.TRUE.equals(after.getDaGoiYTangGia()));
            assertNotNull(after.getThoiGianGoiYTangGia());
            assertTrue(coThongBao(khach.getMaTK(), "GOI_Y_TANG_GIA", "Đơn #" + bd.getMaBD()));

            // Khách tăng giá hợp lệ -> cập nhật giá, tăng số lần, reset cờ gợi ý, đẩy lên đầu bản tin
            mockMvc.perform(patch("/api/bai-dang/" + bd.getMaBD() + "/tang-gia")
                            .header("Authorization", "Bearer " + khachToken)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"giaMoi\":350000}"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.giaMongMuon").value(350000));

            BaiDang boosted = baiDangRepo.findById(bd.getMaBD()).orElseThrow();
            assertEquals(0, new BigDecimal("350000").compareTo(boosted.getGiaMongMuon()));
            assertEquals(1, boosted.getSoLanTangGia());
            assertFalse(Boolean.TRUE.equals(boosted.getDaGoiYTangGia()));
            assertNotNull(boosted.getThoiGianDayDon());

            // Vượt quá giaMax (560.000) -> 400
            mockMvc.perform(patch("/api/bai-dang/" + bd.getMaBD() + "/tang-gia")
                            .header("Authorization", "Bearer " + khachToken)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"giaMoi\":999999}"))
                    .andExpect(status().isBadRequest());
        } finally {
            baoGiaRepo.deleteByBaiDang_MaBD(bd.getMaBD());
            baiDangRepo.deleteById(bd.getMaBD());
        }
    }

    // 3. Tự hủy đơn quá hạn (Giao nhanh 1h quá TS15 = 45 phút) & không hủy oan đơn hẹn ngày mai
    @Test
    void autoCancelOverduePostsShouldWork() throws Exception {
        TaiKhoan khach = taiKhoanRepo.findBySdtOrEmail("khach@demo.com", "khach@demo.com").orElseThrow();
        TaiKhoan driverTk = taiKhoanRepo.findBySdtOrEmail("taixe@demo.com", "taixe@demo.com").orElseThrow();
        TaiXe tx = taiXeRepo.findById(driverTk.getMaTK()).orElseThrow();
        Xe xe = xeRepo.findById("51C-67890").orElseThrow();

        // Đơn giao nhanh đã đăng 50 phút, chưa chốt -> quá 45 phút -> tự hủy
        BaiDang express = taoBaiDang(khach, "V6_AUTO_CANCEL_EXPRESS", "Xe máy", "5", "70000", true,
                LocalDateTime.now().plusMinutes(30), LocalDateTime.now().minusMinutes(50));
        BaoGia expressQuote = taoBaoGia(express, tx, xe, "70000");

        // Đơn thường hẹn ngày mai, đăng cách đây 5 giờ -> KHÔNG bị hủy oan
        BaiDang scheduled = taoBaiDang(khach, "V6_AUTO_CANCEL_SCHEDULED", "Xe máy", "10", "80000", false,
                LocalDateTime.now().plusDays(1), LocalDateTime.now().minusHours(5));

        try {
            scheduler.processOpenPosts();

            BaiDang expressAfter = baiDangRepo.findById(express.getMaBD()).orElseThrow();
            assertEquals("Đã hủy", expressAfter.getTrangThai());
            assertNotNull(expressAfter.getLyDoTuChoi());
            assertTrue(expressAfter.getLyDoTuChoi().toLowerCase().contains("tự động hủy"));
            assertEquals("Hết hạn", baoGiaRepo.findById(expressQuote.getMaBG()).orElseThrow().getTrangThai());
            assertTrue(coThongBao(khach.getMaTK(), "TU_HUY_BAI_DANG", "Đơn #" + express.getMaBD()));
            assertTrue(coThongBao(driverTk.getMaTK(), "TU_HUY_BAI_DANG", "Đơn #" + express.getMaBD()));
            assertTrue(nhatKyRepo.findByHanhDongOrderByThoiGianDesc("TU_HUY_BAI_DANG").stream()
                    .anyMatch(nk -> nk.getMaDoiTuong() != null && nk.getMaDoiTuong().equals(String.valueOf(express.getMaBD()))));

            BaiDang scheduledAfter = baiDangRepo.findById(scheduled.getMaBD()).orElseThrow();
            assertEquals("Đã duyệt", scheduledAfter.getTrangThai());
        } finally {
            tinNhanRepo.deleteByBaiDang_MaBD(express.getMaBD());
            baoGiaRepo.deleteByBaiDang_MaBD(express.getMaBD());
            baiDangRepo.deleteById(express.getMaBD());
            baoGiaRepo.deleteByBaiDang_MaBD(scheduled.getMaBD());
            baiDangRepo.deleteById(scheduled.getMaBD());
        }
    }

    // 4. Điều chỉnh báo giá 2 chiều trong Chat 1-1 (Counter-offer)
    @Test
    void counterOfferInChatShouldUpdateQuote() throws Exception {
        String khachToken = login("khach@demo.com");
        String driverToken = login("taixe@demo.com");

        TaiKhoan khach = taiKhoanRepo.findBySdtOrEmail("khach@demo.com", "khach@demo.com").orElseThrow();
        TaiKhoan driverTk = taiKhoanRepo.findBySdtOrEmail("taixe@demo.com", "taixe@demo.com").orElseThrow();
        TaiXe tx = taiXeRepo.findById(driverTk.getMaTK()).orElseThrow();
        Xe xe = xeRepo.findById("51C-67890").orElseThrow();

        // Đơn xe tải nhỏ (khung hợp lệ 196.000 – 560.000), báo giá ban đầu 250.000
        BaiDang bd = taoBaiDang(khach, "V6_CHAT_OFFER_TEST", "Xe tải nhỏ", "100", "300000", false,
                LocalDateTime.now().plusDays(1), LocalDateTime.now());
        BaoGia bg = taoBaoGia(bd, tx, xe, "250000");

        try {
            // a) Khách gửi đề xuất giá hợp lệ -> thẻ PRICE_OFFER "Đang chờ"
            MvcResult offerRes = mockMvc.perform(post("/api/tin-nhan/de-xuat-gia")
                            .header("Authorization", "Bearer " + khachToken)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    {"maBD":%d,"maBG":%d,"maNguoiNhan":%d,"giaMoi":320000,"ghiChu":"Hỗ trợ bốc xếp lên lầu 2"}
                                    """.formatted(bd.getMaBD(), bg.getMaBG(), driverTk.getMaTK())))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.loaiTinNhan").value("PRICE_OFFER"))
                    .andExpect(jsonPath("$.trangThaiDeXuat").value("Đang chờ"))
                    .andReturn();
            int maTN1 = extractInt(offerRes.getResponse().getContentAsString(), "maTN");

            // b) Khách tự bấm ACCEPT đề xuất của chính mình -> bị chặn (403)
            mockMvc.perform(patch("/api/tin-nhan/de-xuat-gia/" + maTN1)
                            .header("Authorization", "Bearer " + khachToken)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"hanhDong\":\"ACCEPT\"}"))
                    .andExpect(status().isForbidden());

            // c) Tài xế gửi đề xuất phản hồi (Counter-offer) -> thẻ cũ của khách tự đổi "Đã thay thế"
            MvcResult counterRes = mockMvc.perform(post("/api/tin-nhan/de-xuat-gia")
                            .header("Authorization", "Bearer " + driverToken)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    {"maBD":%d,"maBG":%d,"maNguoiNhan":%d,"giaMoi":340000,"ghiChu":"Giảm nhẹ mình chốt luôn"}
                                    """.formatted(bd.getMaBD(), bg.getMaBG(), khach.getMaTK())))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.loaiTinNhan").value("PRICE_OFFER"))
                    .andReturn();
            int maTN2 = extractInt(counterRes.getResponse().getContentAsString(), "maTN");

            assertEquals("Đã thay thế", tinNhanRepo.findById(maTN1).orElseThrow().getTrangThaiDeXuat());

            // d) Khách bấm ACCEPT thẻ của tài xế -> BaoGia.giaBao đổi 340.000 + sinh tin PRICE_ACCEPTED
            mockMvc.perform(patch("/api/tin-nhan/de-xuat-gia/" + maTN2)
                            .header("Authorization", "Bearer " + khachToken)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"hanhDong\":\"ACCEPT\"}"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.giaBaoMoi").value(340000))
                    .andExpect(jsonPath("$.tinNhan.trangThaiDeXuat").value("Đã chấp nhận"));

            assertEquals(0, new BigDecimal("340000").compareTo(baoGiaRepo.findById(bg.getMaBG()).orElseThrow().getGiaBao()));
            assertFalse(tinNhanRepo.findByBaoGia_MaBGAndLoaiTinNhanAndTrangThaiDeXuat(
                    bg.getMaBG(), "PRICE_ACCEPTED", "Đã chấp nhận").isEmpty());

            // e) Đề xuất giá ngoài khung PricingHelper (quá thấp) -> 400
            mockMvc.perform(post("/api/tin-nhan/de-xuat-gia")
                            .header("Authorization", "Bearer " + driverToken)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    {"maBD":%d,"maBG":%d,"maNguoiNhan":%d,"giaMoi":1000}
                                    """.formatted(bd.getMaBD(), bg.getMaBG(), khach.getMaTK())))
                    .andExpect(status().isBadRequest());
        } finally {
            tinNhanRepo.deleteByBaiDang_MaBD(bd.getMaBD());
            baoGiaRepo.deleteByBaiDang_MaBD(bd.getMaBD());
            baiDangRepo.deleteById(bd.getMaBD());
        }
    }
}
