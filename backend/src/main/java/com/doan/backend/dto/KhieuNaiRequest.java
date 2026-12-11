package com.doan.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Data
public class KhieuNaiRequest {
    @NotNull(message = "Thiếu mã chuyến")
    private Integer maChuyen;

    @NotNull(message = "Vui lòng chọn loại khiếu nại")
    private Integer maLoaiKN;

    @NotBlank(message = "Vui lòng nhập nội dung khiếu nại")
    @Size(min = 20, max = 1000, message = "Nội dung khiếu nại từ 20 đến 1000 ký tự")
    private String noiDung;

    private String deNghi;
    private List<String> danhSachBangChung;
}
