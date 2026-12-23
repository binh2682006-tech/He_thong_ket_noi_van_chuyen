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
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class BanTinServiceTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private TaiKhoanRepository taiKhoanRepo;
    @Autowired private TaiXeRepository taiXeRepo;
    @Autowired private XeRepository xeRepo;
    @Autowired private HangGplxRepository hangRepo;
    @Autowired private LoaiXeRepository loaiXeRepo;
    @Autowired private LoaiHangRepository loaiHangRepo;
    @Autowired private BaiDangRepository baiDangRepo;
    @Autowired private GiayToRepository giayToRepo;
    @Autowired private PhienDangNhapRepository phienRepo;
    @Autowired private OtpRepository otpRepo;

    private final String smallDriverEmail = "smalldriver11@demo.com";
    private final String smallDriverSdt = "0977556677";
    private Integer postSmallId;
    private Integer postHeavyId;

    @AfterEach
    void cleanup() {
        if (postSmallId != null) { baiDangRepo.deleteById(postSmallId); postSmallId = null; }
        if (postHeavyId != null) { baiDangRepo.deleteById(postHeavyId); postHeavyId = null; }
        taiKhoanRepo.findBySdtOrEmail(smallDriverSdt, smallDriverEmail).ifPresent(tk -> {
            giayToRepo.deleteByTaiXe_MaTX(tk.getMaTK());
            xeRepo.deleteByTaiXe_MaTX(tk.getMaTK());
            taiXeRepo.findById(tk.getMaTK()).ifPresent(taiXeRepo::delete);
            otpRepo.deleteByTaiKhoan_MaTK(tk.getMaTK());
            phienRepo.deleteByTaiKhoan_MaTK(tk.getMaTK());
            taiKhoanRepo.delete(tk);
        });
    }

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

    @Test
    void feedFiltersByApprovalAndVehicleCapacity() throws Exception {
        cleanup();

        // Register unapproved driver -> GET /api/ban-tin returns 403
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"maNhom\":2,\"hoTen\":\"Xe May Driver\",\"sdt\":\"0977556677\",\"email\":\"smalldriver11@demo.com\",\"matKhau\":\"Pass1234\"}"))
                .andExpect(status().isOk());
        String smallToken = login(smallDriverEmail, "Pass1234");

        mockMvc.perform(get("/api/ban-tin").header("Authorization", "Bearer " + smallToken))
                .andExpect(status().isForbidden());

        // Approve small driver with only a 30kg motorbike
        TaiKhoan smallTk = taiKhoanRepo.findBySdtOrEmail(smallDriverSdt, smallDriverEmail).orElseThrow();
        TaiXe smallTx = taiXeRepo.save(TaiXe.builder()
                .taiKhoan(smallTk)
                .ngaySinh(LocalDate.of(1996, 1, 1))
                .cccd("079096009911")
                .soGPLX("GPLX9911")
                .hangGplx(hangRepo.findById("A1").orElseThrow())
                .ngayHetHanGPLX(LocalDate.now().plusYears(3))
                .trangThaiDuyet("Đã duyệt")
                .build());
        LoaiXe xeMay = loaiXeRepo.findByTenLoaiXe("Xe máy").orElseThrow();
        LoaiXe xeTaiNho = loaiXeRepo.findByTenLoaiXe("Xe tải nhỏ").orElseThrow();
        Xe smallXe = xeRepo.save(Xe.builder()
                .bienSo("59Z1-99111")
                .taiXe(smallTx)
                .loaiXe(xeMay)
                .taiTrongKg(new BigDecimal("30"))
                .hanBaoHiem(LocalDate.now().plusYears(1))
                .build());
        giayToRepo.save(GiayTo.builder().taiXe(smallTx).xe(smallXe).loaiGT("Cà-vẹt xe")
                .duongDan("/uploads/drivers/demo-cavet-51C88401.png").trangThai("Đã duyệt").build());
        giayToRepo.save(GiayTo.builder().taiXe(smallTx).xe(smallXe).loaiGT("Bảo hiểm")
                .duongDan("/uploads/drivers/demo-baohiem-51C88401.png").trangThai("Đã duyệt").build());

        // Create 2 approved posts: 20kg (giaoNhanh=true) and 500kg (giaoNhanh=false)
        TaiKhoan khach = taiKhoanRepo.findBySdtOrEmail("khach@demo.com", "khach@demo.com").orElseThrow();
        LoaiHang lh = loaiHangRepo.findByTenLoaiHang("Hàng tiêu dùng").orElseThrow();
        BaiDang pSmall = baiDangRepo.save(BaiDang.builder()
                .khachHang(khach).loaiHang(lh).loaiXe(xeMay)
                .tieuDe("FEED_SMALL_20KG").diemLay("Q1").diemGiao("Q3")
                .khoiLuongKg(new BigDecimal("20")).thoiGianLay(LocalDateTime.now().plusDays(1))
                .giaMongMuon(new BigDecimal("50000")).giaoNhanh(true).phiDichVuThem(new BigDecimal("15000"))
                .nguoiNhan("A").sdtNguoiNhan("0911111111").trangThai("Đã duyệt").build());
        postSmallId = pSmall.getMaBD();

        BaiDang pHeavy = baiDangRepo.save(BaiDang.builder()
                .khachHang(khach).loaiHang(lh).loaiXe(xeTaiNho)
                .tieuDe("FEED_HEAVY_500KG").diemLay("Q1").diemGiao("Q7")
                .khoiLuongKg(new BigDecimal("500")).thoiGianLay(LocalDateTime.now().plusDays(1))
                .giaMongMuon(new BigDecimal("400000")).giaoNhanh(false).phiDichVuThem(BigDecimal.ZERO)
                .nguoiNhan("B").sdtNguoiNhan("0922222222").trangThai("Đã duyệt").build());
        postHeavyId = pHeavy.getMaBD();

        // Small driver (30kg) sees 20kg but NOT 500kg
        String smallFeed = mockMvc.perform(get("/api/ban-tin")
                        .header("Authorization", "Bearer " + smallToken))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        assertTrue(smallFeed.contains("FEED_SMALL_20KG"));
        assertFalse(smallFeed.contains("FEED_HEAVY_500KG"));

        // Demo driver (1500kg truck) sees both, and giaoNhanh=true filter shows only small
        String bigToken = login("taixe@demo.com", "Demo1234");
        String bigFeed = mockMvc.perform(get("/api/ban-tin")
                        .header("Authorization", "Bearer " + bigToken))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        assertTrue(bigFeed.contains("FEED_SMALL_20KG"));
        assertTrue(bigFeed.contains("FEED_HEAVY_500KG"));

        String fastFeed = mockMvc.perform(get("/api/ban-tin?giaoNhanh=true")
                        .header("Authorization", "Bearer " + bigToken))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        assertTrue(fastFeed.contains("FEED_SMALL_20KG"));
        assertFalse(fastFeed.contains("FEED_HEAVY_500KG"));
    }
}
