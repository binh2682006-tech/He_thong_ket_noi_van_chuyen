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
class DanhGiaKhieuNaiTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private TaiKhoanRepository taiKhoanRepo;
    @Autowired private TaiXeRepository taiXeRepo;
    @Autowired private XeRepository xeRepo;
    @Autowired private LoaiHangRepository loaiHangRepo;
    @Autowired private LoaiXeRepository loaiXeRepo;
    @Autowired private LoaiKhieuNaiRepository loaiKnRepo;
    @Autowired private TrangThaiChuyenRepository trangThaiRepo;
    @Autowired private BaiDangRepository baiDangRepo;
    @Autowired private BaoGiaRepository baoGiaRepo;
    @Autowired private ChuyenRepository chuyenRepo;
    @Autowired private GiaoDichRepository giaoDichRepo;
    @Autowired private ViRepository viRepo;
    @Autowired private GiaoDichViRepository gdViRepo;
    @Autowired private DanhGiaRepository danhGiaRepo;
    @Autowired private KhieuNaiRepository khieuNaiRepo;
    @Autowired private BangChungKnRepository bangChungRepo;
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
    void ratingAndDisputePartialRefundShouldCalculateCorrectly() throws Exception {
        String khachToken = login("khach@demo.com");
        String adminToken = login("admin@demo.com");
        TaiKhoan khach = taiKhoanRepo.findBySdtOrEmail("khach@demo.com", "khach@demo.com").orElseThrow();
        TaiKhoan driverTk = taiKhoanRepo.findBySdtOrEmail("taixe@demo.com", "taixe@demo.com").orElseThrow();

        BigDecimal initialBal = viRepo.findById(driverTk.getMaTK()).map(Vi::getSoDu).orElse(BigDecimal.ZERO);

        BaiDang bd = baiDangRepo.save(BaiDang.builder()
                .khachHang(khach)
                .loaiHang(loaiHangRepo.findByTenLoaiHang("Đồ nội thất").orElseThrow())
                .loaiXe(loaiXeRepo.findByTenLoaiXe("Xe tải nhỏ").orElseThrow())
                .tieuDe("DISPUTE_TEST").diemLay("Q1").diemGiao("Q7")
                .khoiLuongKg(new BigDecimal("100")).thoiGianLay(LocalDateTime.now().plusDays(1))
                .giaMongMuon(new BigDecimal("500000")).giaoNhanh(false).phiDichVuThem(BigDecimal.ZERO)
                .nguoiNhan("Anh L").sdtNguoiNhan("0999999999").trangThai("Đã chọn tài xế").build());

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
                .tgGiaoThucTe(LocalDateTime.now().minusHours(2)).khachDaNhan(false).build());

        giaoDichRepo.save(GiaoDich.builder()
                .chuyen(chuyen).maGDCong("DISP-GD-" + System.currentTimeMillis())
                .soTien(new BigDecimal("500000")).phuongThuc("VNPay")
                .trangThai("Đang giữ trung gian").build());

        Integer maKN = null;
        try {
            // Rating before step 5 -> 400
            mockMvc.perform(post("/api/danh-gia")
                            .header("Authorization", "Bearer " + khachToken)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"maChuyen\":" + chuyen.getMaChuyen() + ",\"soSao\":5,\"nhanXet\":\"Good\"}"))
                    .andExpect(status().isBadRequest());

            // Submit dispute within 24h -> 200
            LoaiKhieuNai loai = loaiKnRepo.findAll().get(0);
            MvcResult knRes = mockMvc.perform(post("/api/khieu-nai")
                            .header("Authorization", "Bearer " + khachToken)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    {"maChuyen":%d,"maLoaiKN":%d,"noiDung":"Hàng bị trầy xước nhẹ ở góc bàn trong quá trình bốc xếp.","deNghi":"Hoàn 200.000đ","danhSachBangChung":["/uploads/disputes/p1.jpg"]}
                                    """.formatted(chuyen.getMaChuyen(), loai.getMaLoaiKN())))
                    .andExpect(status().isOk())
                    .andReturn();
            Matcher mKn = Pattern.compile("\"maKN\"\\s*:\\s*(\\d+)").matcher(knRes.getResponse().getContentAsString());
            assertTrue(mKn.find());
            maKN = Integer.parseInt(mKn.group(1));

            // Admin accepts partial refund 200k on 500k -> remaining 300k - 10% (30k) = +270k to driver wallet
            mockMvc.perform(patch("/api/admin/khieu-nai/" + maKN + "/xu-ly")
                            .header("Authorization", "Bearer " + adminToken)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"ketQua\":\"Chấp nhận\",\"soTienHoan\":200000,\"ghiChuXL\":\"Hỗ trợ hoàn 200k\"}"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.ketQua").value("Chấp nhận"));

            BigDecimal newBal = viRepo.findById(driverTk.getMaTK()).orElseThrow().getSoDu();
            assertEquals(0, initialBal.add(new BigDecimal("270000")).compareTo(newBal));

            // Trip is now step 5 -> Rating succeeds once, 2nd time returns 400
            mockMvc.perform(post("/api/danh-gia")
                            .header("Authorization", "Bearer " + khachToken)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"maChuyen\":" + chuyen.getMaChuyen() + ",\"soSao\":4,\"nhanXet\":\"Xử lý ổn\"}"))
                    .andExpect(status().isOk());

            // Cờ đánh giá phải hiện đúng cho người dùng hiện tại (Phần 5)
            mockMvc.perform(get("/api/chuyen/" + chuyen.getMaChuyen())
                            .header("Authorization", "Bearer " + khachToken))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.daDanhGia").value(true));

            // Lịch sử đánh giá đã gửi phải có bản ghi
            mockMvc.perform(get("/api/danh-gia/user/" + khach.getMaTK())
                            .header("Authorization", "Bearer " + khachToken))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.daGui").isNotEmpty());

            mockMvc.perform(post("/api/danh-gia")
                            .header("Authorization", "Bearer " + khachToken)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"maChuyen\":" + chuyen.getMaChuyen() + ",\"soSao\":5,\"nhanXet\":\"Trùng\"}"))
                    .andExpect(status().isBadRequest());
        } finally {
            if (maKN != null) bangChungRepo.deleteByKhieuNai_MaKN(maKN);
            khieuNaiRepo.deleteByChuyen_MaChuyen(chuyen.getMaChuyen());
            danhGiaRepo.deleteByChuyen_MaChuyen(chuyen.getMaChuyen());
            gdViRepo.deleteByChuyen_MaChuyen(chuyen.getMaChuyen());
            lichSuRepo.deleteByChuyen_MaChuyen(chuyen.getMaChuyen());
            giaoDichRepo.deleteByChuyen_MaChuyen(chuyen.getMaChuyen());
            chuyenRepo.deleteById(chuyen.getMaChuyen());
            baoGiaRepo.deleteByBaiDang_MaBD(bd.getMaBD());
            baiDangRepo.deleteById(bd.getMaBD());
        }
    }

    @Test
    void adminAndRelatedDriverShouldLoadDisputeListBeforeAndAfterProcessing() throws Exception {
        String khachToken = login("khach@demo.com");
        String adminToken = login("admin@demo.com");
        String driverToken = login("taixe@demo.com");
        TaiKhoan khach = taiKhoanRepo.findBySdtOrEmail("khach@demo.com", "khach@demo.com").orElseThrow();
        TaiKhoan driverTk = taiKhoanRepo.findBySdtOrEmail("taixe@demo.com", "taixe@demo.com").orElseThrow();

        BaiDang bd = baiDangRepo.save(BaiDang.builder()
                .khachHang(khach)
                .loaiHang(loaiHangRepo.findByTenLoaiHang("Đồ nội thất").orElseThrow())
                .loaiXe(loaiXeRepo.findByTenLoaiXe("Xe tải nhỏ").orElseThrow())
                .tieuDe("DISPUTE_LIST_TEST").diemLay("Q1").diemGiao("Q7")
                .khoiLuongKg(new BigDecimal("100")).thoiGianLay(LocalDateTime.now().plusDays(1))
                .giaMongMuon(new BigDecimal("500000")).giaoNhanh(false).phiDichVuThem(BigDecimal.ZERO)
                .nguoiNhan("Anh L").sdtNguoiNhan("0999999999").trangThai("Đã chọn tài xế").build());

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
                .tgGiaoThucTe(LocalDateTime.now().minusHours(2)).khachDaNhan(false).build());

        giaoDichRepo.save(GiaoDich.builder()
                .chuyen(chuyen).maGDCong("DISP-LIST-GD-" + System.currentTimeMillis())
                .soTien(new BigDecimal("500000")).phuongThuc("VNPay")
                .trangThai("Đang giữ trung gian").build());

        Integer maKN = null;
        try {
            LoaiKhieuNai loai = loaiKnRepo.findAll().get(0);
            MvcResult knRes = mockMvc.perform(post("/api/khieu-nai")
                            .header("Authorization", "Bearer " + khachToken)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    {"maChuyen":%d,"maLoaiKN":%d,"noiDung":"Hàng giao thiếu một thùng hàng so với danh sách đóng gói.","deNghi":"Kiểm tra lại"}
                                    """.formatted(chuyen.getMaChuyen(), loai.getMaLoaiKN())))
                    .andExpect(status().isOk())
                    .andReturn();
            Matcher mKn = Pattern.compile("\"maKN\"\\s*:\\s*(\\d+)").matcher(knRes.getResponse().getContentAsString());
            assertTrue(mKn.find());
            maKN = Integer.parseInt(mKn.group(1));
            final int knId = maKN;

            // Admin xem danh sách khiếu nại khi chưa xử lý (nguoiXL == null)
            mockMvc.perform(get("/api/khieu-nai")
                            .header("Authorization", "Bearer " + adminToken))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$[?(@.maKN == " + knId + ")].maKN").isNotEmpty());

            // Tài xế của chuyến xem được khiếu nại gắn trên chuyến mình chạy
            mockMvc.perform(get("/api/khieu-nai")
                            .header("Authorization", "Bearer " + driverToken))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$[?(@.maKN == " + knId + ")].maKN").isNotEmpty());

            // Admin xử lý -> nguoiXL khác null
            mockMvc.perform(patch("/api/admin/khieu-nai/" + maKN + "/xu-ly")
                            .header("Authorization", "Bearer " + adminToken)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"ketQua\":\"Chấp nhận\",\"soTienHoan\":0,\"ghiChuXL\":\"Đã kiểm tra\"}"))
                    .andExpect(status().isOk());
            assertNotNull(khieuNaiRepo.findById(maKN).orElseThrow().getNguoiXL());

            // Admin vẫn tải được danh sách sau khi đã có nguoiXL (không LazyInitializationException)
            mockMvc.perform(get("/api/khieu-nai")
                            .header("Authorization", "Bearer " + adminToken))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$[?(@.maKN == " + knId + ")].maKN").isNotEmpty())
                    .andExpect(jsonPath("$[?(@.maKN == " + knId + ")].nguoiXL").isNotEmpty());

            // Tài xế vẫn tải được danh sách sau khi khiếu nại đã xử lý
            mockMvc.perform(get("/api/khieu-nai")
                            .header("Authorization", "Bearer " + driverToken))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$[?(@.maKN == " + knId + ")].maKN").isNotEmpty());
        } finally {
            if (maKN != null) bangChungRepo.deleteByKhieuNai_MaKN(maKN);
            khieuNaiRepo.deleteByChuyen_MaChuyen(chuyen.getMaChuyen());
            gdViRepo.deleteByChuyen_MaChuyen(chuyen.getMaChuyen());
            lichSuRepo.deleteByChuyen_MaChuyen(chuyen.getMaChuyen());
            giaoDichRepo.deleteByChuyen_MaChuyen(chuyen.getMaChuyen());
            chuyenRepo.deleteById(chuyen.getMaChuyen());
            baoGiaRepo.deleteByBaiDang_MaBD(bd.getMaBD());
            baiDangRepo.deleteById(bd.getMaBD());
        }
    }
}
