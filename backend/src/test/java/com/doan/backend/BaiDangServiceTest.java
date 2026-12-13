package com.doan.backend;

import com.doan.backend.entity.BaiDang;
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
class BaiDangServiceTest {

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
    void priceAndWeightOutsideAllowedRangeAreRejected() throws Exception {
        String khachToken = login("khach@demo.com");
        LoaiHang noiThat = loaiHangRepo.findByTenLoaiHang("Đồ nội thất").orElseThrow();
        LoaiXe xeMay = loaiXeRepo.findByTenLoaiXe("Xe máy").orElseThrow();
        String tgLay = LocalDateTime.now().plusDays(1).withNano(0).toString();

        // Giá quá thấp so với khung đề xuất -> 400
        mockMvc.perform(post("/api/bai-dang")
                        .header("Authorization", "Bearer " + khachToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"maLoaiHang":%d,"maLoaiXe":%d,"tieuDe":"Giá phá giá","diemLay":"Quận 1","diemGiao":"Quận 7","toaDoLay":"10.7769,106.7009","toaDoGiao":"10.7327,106.7218","khoiLuongKg":20,"thoiGianLay":"%s","giaMongMuon":1000,"nguoiNhan":"Anh A","sdtNguoiNhan":"0912345678"}
                                """.formatted(noiThat.getMaLoaiHang(), xeMay.getMaLoaiXe(), tgLay)))
                .andExpect(status().isBadRequest());

        // Khối lượng vượt tải trọng xe máy -> 400
        mockMvc.perform(post("/api/bai-dang")
                        .header("Authorization", "Bearer " + khachToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"maLoaiHang":%d,"maLoaiXe":%d,"tieuDe":"Quá tải","diemLay":"Quận 1","diemGiao":"Quận 7","toaDoLay":"10.7769,106.7009","toaDoGiao":"10.7327,106.7218","khoiLuongKg":500,"thoiGianLay":"%s","giaMongMuon":100000,"nguoiNhan":"Anh A","sdtNguoiNhan":"0912345678"}
                                """.formatted(noiThat.getMaLoaiHang(), xeMay.getMaLoaiXe(), tgLay)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void qd3RulesAndPostLifecycleShouldWork() throws Exception {
        String khachToken = login("khach@demo.com");
        String taixeToken = login("taixe@demo.com");

        LoaiHang hangCam = loaiHangRepo.findByTenLoaiHang("Hàng cấm").orElseThrow();
        LoaiHang noiThat = loaiHangRepo.findByTenLoaiHang("Đồ nội thất").orElseThrow();
        LoaiXe xeMay = loaiXeRepo.findByTenLoaiXe("Xe máy").orElseThrow();
        String tgLay = LocalDateTime.now().plusDays(1).withNano(0).toString();

        // Forbidden goods -> 400
        mockMvc.perform(post("/api/bai-dang")
                        .header("Authorization", "Bearer " + khachToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"maLoaiHang":%d,"maLoaiXe":%d,"tieuDe":"Test Cam","diemLay":"Q1","diemGiao":"Q7","khoiLuongKg":10,"thoiGianLay":"%s","giaMongMuon":100000,"nguoiNhan":"Anh A","sdtNguoiNhan":"0912345678"}
                                """.formatted(hangCam.getMaLoaiHang(), xeMay.getMaLoaiXe(), tgLay)))
                .andExpect(status().isBadRequest());

        // Same pickup and dropoff -> 400
        mockMvc.perform(post("/api/bai-dang")
                        .header("Authorization", "Bearer " + khachToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"maLoaiHang":%d,"maLoaiXe":%d,"tieuDe":"Test Same","diemLay":"Quận 1","diemGiao":"Quận 1","khoiLuongKg":10,"thoiGianLay":"%s","giaMongMuon":100000,"nguoiNhan":"Anh A","sdtNguoiNhan":"0912345678"}
                                """.formatted(noiThat.getMaLoaiHang(), xeMay.getMaLoaiXe(), tgLay)))
                .andExpect(status().isBadRequest());

        // Valid post -> 200
        MvcResult createRes = mockMvc.perform(post("/api/bai-dang")
                        .header("Authorization", "Bearer " + khachToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"maLoaiHang":%d,"maLoaiXe":%d,"tieuDe":"Giao bàn học","diemLay":"Quận 1","diemGiao":"Quận 7","khoiLuongKg":25,"thoiGianLay":"%s","giaMongMuon":150000,"giaoNhanh":true,"phiDichVuThem":30000,"nguoiNhan":"Chị B","sdtNguoiNhan":"0912345678"}
                                """.formatted(noiThat.getMaLoaiHang(), xeMay.getMaLoaiXe(), tgLay)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.trangThai").value("Chờ duyệt"))
                .andReturn();

        Matcher idM = Pattern.compile("\"maBD\"\\s*:\\s*(\\d+)").matcher(createRes.getResponse().getContentAsString());
        assertTrue(idM.find());
        int maBD = Integer.parseInt(idM.group(1));

        try {
            // Non-owner updating post -> 403
            mockMvc.perform(put("/api/bai-dang/" + maBD)
                            .header("Authorization", "Bearer " + taixeToken)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    {"maLoaiHang":%d,"maLoaiXe":%d,"tieuDe":"Hack","diemLay":"Q1","diemGiao":"Q7","khoiLuongKg":25,"thoiGianLay":"%s","giaMongMuon":150000,"nguoiNhan":"Chị B","sdtNguoiNhan":"0912345678"}
                                    """.formatted(noiThat.getMaLoaiHang(), xeMay.getMaLoaiXe(), tgLay)))
                    .andExpect(status().isForbidden());

            // Set status to Đã chọn tài xế -> cannot update -> 400
            BaiDang bd = baiDangRepo.findById(maBD).orElseThrow();
            bd.setTrangThai("Đã chọn tài xế");
            baiDangRepo.save(bd);

            mockMvc.perform(put("/api/bai-dang/" + maBD)
                            .header("Authorization", "Bearer " + khachToken)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    {"maLoaiHang":%d,"maLoaiXe":%d,"tieuDe":"Edit Late","diemLay":"Q1","diemGiao":"Q7","khoiLuongKg":25,"thoiGianLay":"%s","giaMongMuon":150000,"nguoiNhan":"Chị B","sdtNguoiNhan":"0912345678"}
                                    """.formatted(noiThat.getMaLoaiHang(), xeMay.getMaLoaiXe(), tgLay)))
                    .andExpect(status().isBadRequest());
        } finally {
            anhRepo.deleteByBaiDang_MaBD(maBD);
            baiDangRepo.deleteById(maBD);
        }
    }
}
