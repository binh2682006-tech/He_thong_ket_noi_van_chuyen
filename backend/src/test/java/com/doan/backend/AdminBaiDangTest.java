package com.doan.backend;

import com.doan.backend.entity.LoaiHang;
import com.doan.backend.entity.LoaiXe;
import com.doan.backend.repository.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.LocalDateTime;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class AdminBaiDangTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private LoaiHangRepository loaiHangRepo;
    @Autowired private LoaiXeRepository loaiXeRepo;
    @Autowired private BaiDangRepository baiDangRepo;
    @Autowired private AnhBaiDangRepository anhRepo;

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
    void adminPostModerationRulesShouldWork() throws Exception {
        String khachToken = login("khach@demo.com");
        String adminToken = login("admin@demo.com");
        LoaiHang lh = loaiHangRepo.findByTenLoaiHang("Hàng tiêu dùng").orElseThrow();
        LoaiXe lx = loaiXeRepo.findByTenLoaiXe("Xe máy").orElseThrow();
        String tgLay = LocalDateTime.now().plusDays(1).withNano(0).toString();

        // Tạo đơn hợp lệ -> tự động lên bản tin ngay ("Đã duyệt"), không còn "Chờ duyệt"
        MvcResult res1 = mockMvc.perform(post("/api/bai-dang")
                        .header("Authorization", "Bearer " + khachToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"maLoaiHang":%d,"maLoaiXe":%d,"tieuDe":"Đơn duyệt test","diemLay":"Q1","diemGiao":"Q3","khoiLuongKg":10,"thoiGianLay":"%s","giaMongMuon":80000,"nguoiNhan":"Anh C","sdtNguoiNhan":"0911223344"}
                                """.formatted(lh.getMaLoaiHang(), lx.getMaLoaiXe(), tgLay)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.trangThai").value("Đã duyệt"))
                .andReturn();
        Matcher m1 = Pattern.compile("\"maBD\"\\s*:\\s*(\\d+)").matcher(res1.getResponse().getContentAsString());
        assertTrue(m1.find());
        int maBD1 = Integer.parseInt(m1.group(1));

        MvcResult res2 = mockMvc.perform(post("/api/bai-dang")
                        .header("Authorization", "Bearer " + khachToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"maLoaiHang":%d,"maLoaiXe":%d,"tieuDe":"Đơn hủy test","diemLay":"Q2","diemGiao":"Q4","khoiLuongKg":15,"thoiGianLay":"%s","giaMongMuon":90000,"nguoiNhan":"Anh D","sdtNguoiNhan":"0911223355"}
                                """.formatted(lh.getMaLoaiHang(), lx.getMaLoaiXe(), tgLay)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.trangThai").value("Đã duyệt"))
                .andReturn();
        Matcher m2 = Pattern.compile("\"maBD\"\\s*:\\s*(\\d+)").matcher(res2.getResponse().getContentAsString());
        assertTrue(m2.find());
        int maBD2 = Integer.parseInt(m2.group(1));

        try {
            // Gỡ bài (Từ chối) không có lý do -> 400
            mockMvc.perform(patch("/api/admin/bai-dang/" + maBD1 + "/duyet")
                            .header("Authorization", "Bearer " + adminToken)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"ketQua\":\"Từ chối\",\"lyDoTuChoi\":\"\"}"))
                    .andExpect(status().isBadRequest());

            // Gỡ bài vi phạm trên bài đang "Đã duyệt" (có lý do hợp lệ) -> 200, chuyển "Từ chối"
            mockMvc.perform(patch("/api/admin/bai-dang/" + maBD1 + "/duyet")
                            .header("Authorization", "Bearer " + adminToken)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"ketQua\":\"Từ chối\",\"lyDoTuChoi\":\"Nội dung bài đăng vi phạm quy định\"}"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.trangThai").value("Từ chối"));

            // Khách hủy bài 2 -> "Đã hủy"; Admin thử gỡ/duyệt bài đã hủy -> 400
            mockMvc.perform(patch("/api/bai-dang/" + maBD2 + "/huy")
                            .header("Authorization", "Bearer " + khachToken))
                    .andExpect(status().isOk());

            mockMvc.perform(patch("/api/admin/bai-dang/" + maBD2 + "/duyet")
                            .header("Authorization", "Bearer " + adminToken)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"ketQua\":\"Từ chối\",\"lyDoTuChoi\":\"Thử gỡ bài đã hủy\"}"))
                    .andExpect(status().isBadRequest());
        } finally {
            anhRepo.deleteByBaiDang_MaBD(maBD1);
            baiDangRepo.deleteById(maBD1);
            anhRepo.deleteByBaiDang_MaBD(maBD2);
            baiDangRepo.deleteById(maBD2);
        }
    }
}
