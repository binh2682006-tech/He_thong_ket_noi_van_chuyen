package com.doan.backend;

import com.doan.backend.entity.*;
import com.doan.backend.repository.*;
import org.junit.jupiter.api.AfterEach;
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
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class DriverDocumentRulesTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private TaiKhoanRepository taiKhoanRepo;
    @Autowired private TaiXeRepository taiXeRepo;
    @Autowired private XeRepository xeRepo;
    @Autowired private GiayToRepository giayToRepo;
    @Autowired private BaiDangRepository baiDangRepo;
    @Autowired private BaoGiaRepository baoGiaRepo;
    @Autowired private LoaiHangRepository loaiHangRepo;
    @Autowired private LoaiXeRepository loaiXeRepo;
    @Autowired private ThongBaoRepository thongBaoRepo;
    @Autowired private PhienDangNhapRepository phienRepo;
    @Autowired private OtpRepository otpRepo;

    private final String email = "driverdocrules@demo.com";
    private final String sdt = "0977998877";
    private Integer createdPostId = null;

    @AfterEach
    void cleanup() {
        if (createdPostId != null) {
            baoGiaRepo.deleteByBaiDang_MaBD(createdPostId);
            baiDangRepo.deleteById(createdPostId);
            createdPostId = null;
        }
        taiKhoanRepo.findBySdtOrEmail(sdt, email).ifPresent(tk -> {
            giayToRepo.deleteByTaiXe_MaTX(tk.getMaTK());
            xeRepo.deleteByTaiXe_MaTX(tk.getMaTK());
            thongBaoRepo.deleteByTaiKhoan_MaTK(tk.getMaTK());
            taiXeRepo.findById(tk.getMaTK()).ifPresent(taiXeRepo::delete);
            otpRepo.deleteByTaiKhoan_MaTK(tk.getMaTK());
            phienRepo.deleteByTaiKhoan_MaTK(tk.getMaTK());
            taiKhoanRepo.delete(tk);
        });
    }

    private String login(String userEmail, String pass) throws Exception {
        MvcResult res = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"sdtHoacEmail\":\"" + userEmail + "\",\"matKhau\":\"" + pass + "\"}"))
                .andExpect(status().isOk())
                .andReturn();
        Matcher m = Pattern.compile("\"token\"\\s*:\\s*\"([^\"]+)\"").matcher(res.getResponse().getContentAsString());
        assertTrue(m.find());
        return m.group(1);
    }

    private int extractInt(String json, String field) {
        Matcher m = Pattern.compile("\"" + field + "\"\\s*:\\s*(\\d+)").matcher(json);
        assertTrue(m.find(), "Missing " + field + " in " + json);
        return Integer.parseInt(m.group(1));
    }

    @Test
    void driverDocumentLifecycleExpiryAndPerDocReviewShouldWork() throws Exception {
        cleanup();
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"maNhom\":2,\"hoTen\":\"Driver Doc Test\",\"sdt\":\"" + sdt + "\",\"email\":\"" + email + "\",\"matKhau\":\"Pass1234\"}"))
                .andExpect(status().isOk());

        String driverToken = login(email, "Pass1234");
        String adminToken = login("admin@demo.com", "Demo1234");
        TaiKhoan driverTk = taiKhoanRepo.findBySdtOrEmail(sdt, email).orElseThrow();
        TaiKhoan khach = taiKhoanRepo.findBySdtOrEmail("khach@demo.com", "khach@demo.com").orElseThrow();

        String future2y = LocalDate.now().plusYears(2).toString();
        String future3y = LocalDate.now().plusYears(3).toString();
        LoaiXe xeMay = loaiXeRepo.findByTenLoaiXe("Xe máy").orElseThrow();
        LoaiXe xeTaiNho = loaiXeRepo.findByTenLoaiXe("Xe tải nhỏ").orElseThrow();

        // 1. Khai báo A1 + nộp GPLX A1 -> nâng lên B2 + nộp GPLX B2 phải ghi đè, KHÔNG trùng 2 bản ghi GPLX
        mockMvc.perform(post("/api/tai-xe/ho-so")
                        .header("Authorization", "Bearer " + driverToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"ngaySinh\":\"1995-04-04\",\"cccd\":\"079095009988\",\"soGPLX\":\"GPLX9988\",\"maHang\":\"A1\",\"ngayHetHanGPLX\":\"" + future2y + "\"}"))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/tai-xe/giay-to")
                        .header("Authorization", "Bearer " + driverToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"loaiGT\":\"GPLX hạng A1\",\"duongDan\":\"/uploads/drivers/a1.png\"}"))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/tai-xe/ho-so")
                        .header("Authorization", "Bearer " + driverToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"ngaySinh\":\"1995-04-04\",\"cccd\":\"079095009988\",\"soGPLX\":\"GPLX9988\",\"maHang\":\"B2\",\"ngayHetHanGPLX\":\"" + future2y + "\"}"))
                .andExpect(status().isOk());

        MvcResult gplxB2Res = mockMvc.perform(post("/api/tai-xe/giay-to")
                        .header("Authorization", "Bearer " + driverToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"loaiGT\":\"GPLX hạng B2\",\"duongDan\":\"/uploads/drivers/b2.png\"}"))
                .andExpect(status().isOk())
                .andReturn();
        int maGTGplx = extractInt(gplxB2Res.getResponse().getContentAsString(), "maGT");

        long gplxCount = giayToRepo.findByTaiXe_MaTX(driverTk.getMaTK()).stream()
                .filter(g -> g.getLoaiGT().toLowerCase().startsWith("gplx")).count();
        assertEquals(1, gplxCount, "Nâng hạng GPLX phải ghi đè bản ghi cũ, không được sinh trùng!");

        // 2. Thêm xe máy cũ + xe tải nhỏ -> chặn hạ hạng xuống A1 khi đang có xe tải nhỏ!
        mockMvc.perform(post("/api/tai-xe/xe")
                        .header("Authorization", "Bearer " + driverToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"bienSo\":\"59T9-99881\",\"maLoaiXe\":" + xeMay.getMaLoaiXe() + ",\"taiTrongKg\":40,\"hanDangKiem\":null,\"hanBaoHiem\":\"" + future2y + "\"}"))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/tai-xe/xe")
                        .header("Authorization", "Bearer " + driverToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"bienSo\":\"51C-99882\",\"maLoaiXe\":" + xeTaiNho.getMaLoaiXe() + ",\"taiTrongKg\":1000,\"hanDangKiem\":\"" + future2y + "\",\"hanBaoHiem\":\"" + future2y + "\"}"))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/tai-xe/ho-so")
                        .header("Authorization", "Bearer " + driverToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"ngaySinh\":\"1995-04-04\",\"cccd\":\"079095009988\",\"soGPLX\":\"GPLX9988\",\"maHang\":\"A1\",\"ngayHetHanGPLX\":\"" + future2y + "\"}"))
                .andExpect(status().isBadRequest());

        // 3. Admin xem chi tiết -> thấy danh sách giayToThieu; sau đó duyệt hồ sơ
        mockMvc.perform(get("/api/admin/tai-xe/" + driverTk.getMaTK())
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.giayToThieu").isNotEmpty());

        mockMvc.perform(patch("/api/admin/tai-xe/" + driverTk.getMaTK() + "/duyet")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"ketQua\":\"Đã duyệt\"}"))
                .andExpect(status().isOk());

        // 4. Chặn xóa giấy tờ đã duyệt khi tài xế đang Đã duyệt
        mockMvc.perform(delete("/api/tai-xe/giay-to/" + maGTGplx)
                        .header("Authorization", "Bearer " + driverToken))
                .andExpect(status().isBadRequest());

        // 5. Gia hạn bảo hiểm/đăng kiểm xe 51C-99882 bằng PUT /api/tai-xe/xe/{bienSo}
        mockMvc.perform(put("/api/tai-xe/xe/51C-99882")
                        .header("Authorization", "Bearer " + driverToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"bienSo\":\"51C-99882\",\"maLoaiXe\":" + xeTaiNho.getMaLoaiXe() + ",\"taiTrongKg\":1100,\"hanDangKiem\":\"" + future3y + "\",\"hanBaoHiem\":\"" + future3y + "\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.hanBaoHiem").value(future3y));

        // 6. Tài xế ĐÃ DUYỆT nộp thêm giấy tờ Chờ duyệt cho xe 51C-99882 -> hồ sơ vẫn Đã duyệt,
        //    NHƯNG Admin lọc "Chờ duyệt" vẫn thấy & báo giá bằng 51C-99882 bị chặn cho tới khi Admin duyệt riêng tờ đó!
        MvcResult bhRes = mockMvc.perform(post("/api/tai-xe/giay-to")
                        .header("Authorization", "Bearer " + driverToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"bienSo\":\"51C-99882\",\"loaiGT\":\"Bảo hiểm\",\"duongDan\":\"/uploads/drivers/bh-new.png\"}"))
                .andExpect(status().isOk())
                .andReturn();
        int maGTBh = extractInt(bhRes.getResponse().getContentAsString(), "maGT");

        assertEquals("Đã duyệt", taiXeRepo.findById(driverTk.getMaTK()).orElseThrow().getTrangThaiDuyet());

        mockMvc.perform(get("/api/admin/tai-xe")
                        .param("trangThai", "Chờ duyệt")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Driver Doc Test")));

        // Tạo 1 bài đăng mở để kiểm thử chặn báo giá khi giấy tờ xe đang Chờ duyệt hoặc hết hạn
        BaiDang bd = baiDangRepo.save(BaiDang.builder()
                .khachHang(khach)
                .loaiHang(loaiHangRepo.findByTenLoaiHang("Hàng tiêu dùng").orElseThrow())
                .loaiXe(xeTaiNho)
                .tieuDe("Test doc quote block")
                .diemLay("Quận 1").diemGiao("Quận 7")
                .khoiLuongKg(new BigDecimal("200"))
                .thoiGianLay(LocalDateTime.now().plusHours(4))
                .giaMongMuon(new BigDecimal("300000"))
                .nguoiNhan("Anh K").sdtNguoiNhan("0911223344")
                .trangThai("Đã duyệt").ngayDang(LocalDateTime.now()).build());
        createdPostId = bd.getMaBD();

        String tgLay = LocalDateTime.now().plusHours(4).withNano(0).toString();
        String tgGiao = LocalDateTime.now().plusHours(6).withNano(0).toString();

        // Xe 51C-99882 có Bảo hiểm đang Chờ duyệt -> bị chặn 400
        mockMvc.perform(post("/api/bao-gia")
                        .header("Authorization", "Bearer " + driverToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"maBD":%d,"bienSo":"51C-99882","giaBao":300000,"tgLayDuKien":"%s","tgGiaoDuKien":"%s"}
                                """.formatted(bd.getMaBD(), tgLay, tgGiao)))
                .andExpect(status().isBadRequest());

        // Admin duyệt riêng tờ Bảo hiểm -> vẫn thiếu Cà-vẹt xe & Đăng kiểm -> vẫn bị chặn 400!
        mockMvc.perform(patch("/api/admin/tai-xe/giay-to/" + maGTBh + "/duyet")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"ketQua\":\"Đã duyệt\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.trangThai").value("Đã duyệt"));

        mockMvc.perform(post("/api/bao-gia")
                        .header("Authorization", "Bearer " + driverToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"maBD":%d,"bienSo":"51C-99882","giaBao":300000,"tgLayDuKien":"%s","tgGiaoDuKien":"%s"}
                                """.formatted(bd.getMaBD(), tgLay, tgGiao)))
                .andExpect(status().isBadRequest());

        // Bổ sung đủ Cà-vẹt xe + Đăng kiểm đã duyệt cho 51C-99882
        TaiXe txObj = taiXeRepo.findById(driverTk.getMaTK()).orElseThrow();
        Xe xeObj = xeRepo.findById("51C-99882").orElseThrow();
        giayToRepo.save(GiayTo.builder().taiXe(txObj).xe(xeObj).loaiGT("Cà-vẹt xe")
                .duongDan("/uploads/drivers/cv-truck.png").trangThai("Đã duyệt").build());
        giayToRepo.save(GiayTo.builder().taiXe(txObj).xe(xeObj).loaiGT("Đăng kiểm")
                .duongDan("/uploads/drivers/dk-truck.png").trangThai("Đã duyệt").build());

        // Giả lập bảo hiểm hết hạn -> bị chặn 400
        xeObj.setHanBaoHiem(LocalDate.now().minusDays(1));
        xeRepo.save(xeObj);
        mockMvc.perform(post("/api/bao-gia")
                        .header("Authorization", "Bearer " + driverToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"maBD":%d,"bienSo":"51C-99882","giaBao":300000,"tgLayDuKien":"%s","tgGiaoDuKien":"%s"}
                                """.formatted(bd.getMaBD(), tgLay, tgGiao)))
                .andExpect(status().isBadRequest());

        // Khôi phục hạn bảo hiểm -> báo giá thành công 200 -> sau đó thử xóa xe đã có báo giá bị chặn 400!
        xeObj.setHanBaoHiem(LocalDate.now().plusYears(2));
        xeRepo.save(xeObj);
        mockMvc.perform(post("/api/bao-gia")
                        .header("Authorization", "Bearer " + driverToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"maBD":%d,"bienSo":"51C-99882","giaBao":300000,"tgLayDuKien":"%s","tgGiaoDuKien":"%s"}
                                """.formatted(bd.getMaBD(), tgLay, tgGiao)))
                .andExpect(status().isOk());

        mockMvc.perform(delete("/api/tai-xe/xe/51C-99882")
                        .header("Authorization", "Bearer " + driverToken))
                .andExpect(status().isBadRequest());

        // 7. Xóa xe 59T9-99881 chưa có báo giá (dù có giấy tờ gắn kèm) -> 200 OK (không lỗi khóa ngoại!)
        mockMvc.perform(post("/api/tai-xe/giay-to")
                        .header("Authorization", "Bearer " + driverToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"bienSo\":\"59T9-99881\",\"loaiGT\":\"Cà-vẹt xe\",\"duongDan\":\"/uploads/drivers/cv.png\"}"))
                .andExpect(status().isOk());

        mockMvc.perform(delete("/api/tai-xe/xe/59T9-99881")
                        .header("Authorization", "Bearer " + driverToken))
                .andExpect(status().isOk());
        assertFalse(xeRepo.existsById("59T9-99881"));
    }
}
