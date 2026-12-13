package com.doan.backend.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class BaiDangRequest {
    @NotNull(message = "Vui lòng chọn loại hàng")
    private Integer maLoaiHang;

    @NotNull(message = "Vui lòng chọn loại xe yêu cầu")
    private Integer maLoaiXe;

    @NotBlank(message = "Tiêu đề bài đăng không được để trống")
    private String tieuDe;

    @NotBlank(message = "Điểm lấy hàng không được để trống")
    private String diemLay;

    @NotBlank(message = "Điểm giao hàng không được để trống")
    private String diemGiao;

    private String toaDoLay;
    private String toaDoGiao;

    @NotNull(message = "Vui lòng nhập khối lượng (kg)")
    @Positive(message = "Khối lượng phải lớn hơn 0 kg")
    private BigDecimal khoiLuongKg;

    private String kichThuoc;

    @NotNull(message = "Vui lòng chọn thời gian lấy hàng")
    @Future(message = "Thời gian lấy hàng phải lớn hơn hiện tại")
    private LocalDateTime thoiGianLay;

    @Positive(message = "Giá mong muốn phải lớn hơn 0")
    private BigDecimal giaMongMuon;

    private Boolean giaoNhanh = false;
    private BigDecimal phiDichVuThem = BigDecimal.ZERO;

    @NotBlank(message = "Vui lòng nhập tên người nhận")
    @Size(min = 2, max = 100, message = "Tên người nhận phải có từ 2 đến 100 ký tự")
    @Pattern(regexp = "^[\\p{L}]+(?:\\s[\\p{L}]+)*$", message = "Tên người nhận chỉ gồm chữ cái và khoảng trắng")
    private String nguoiNhan;

    @NotBlank(message = "Vui lòng nhập SĐT người nhận")
    @Pattern(regexp = "^[0-9]{10}$", message = "SĐT người nhận phải gồm đúng 10 chữ số")
    private String sdtNguoiNhan;

    private String ghiChu;
    private List<String> danhSachAnh;

    // Gộp khoảng trắng liên tiếp và cắt đầu/cuối trước khi validate.
    public void setNguoiNhan(String nguoiNhan) {
        this.nguoiNhan = nguoiNhan == null ? null : nguoiNhan.trim().replaceAll("\\s+", " ");
    }
}
