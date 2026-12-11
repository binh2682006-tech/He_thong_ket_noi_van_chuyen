package com.doan.backend.service;

import com.doan.backend.dto.GiayToRequest;
import com.doan.backend.dto.TaiXeProfileRequest;
import com.doan.backend.dto.XeRequest;
import com.doan.backend.entity.*;
import com.doan.backend.exception.ForbiddenException;
import com.doan.backend.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.Period;
import java.util.*;

@Service
@RequiredArgsConstructor
public class TaiXeService {
    private final TaiXeRepository taiXeRepo;
    private final XeRepository xeRepo;
    private final GiayToRepository giayToRepo;
    private final TaiKhoanRepository taiKhoanRepo;
    private final HangGplxRepository hangGplxRepo;
    private final LoaiXeRepository loaiXeRepo;
    private final ThamSoService thamSoService;

    private static final Map<String, Integer> LICENSE_RANK = Map.of(
            "A1", 1,
            "A2", 2,
            "B2", 3,
            "C", 4
    );

    public Map<String, Object> getHoSo(Integer maTX) {
        Optional<TaiXe> opt = taiXeRepo.findById(maTX);
        if (opt.isEmpty()) {
            return Map.of("daKhaiBao", false);
        }
        return toTaiXeDto(opt.get());
    }

    @Transactional
    public Map<String, Object> luuHoSo(TaiKhoan currentUser, TaiXeProfileRequest req) {
        if (!Integer.valueOf(2).equals(currentUser.getNhomNguoiDung().getMaNhom())) {
            throw new ForbiddenException("Chỉ tài khoản Tài xế mới được khai báo hồ sơ hành nghề");
        }
        int minAge = thamSoService.getInt("TS10");
        int age = Period.between(req.getNgaySinh(), LocalDate.now()).getYears();
        if (age < minAge) {
            throw new RuntimeException("Tài xế phải đủ " + minAge + " tuổi trở lên (QĐ2)!");
        }
        if (!req.getNgayHetHanGPLX().isAfter(LocalDate.now())) {
            throw new RuntimeException("GPLX phải còn hiệu lực!");
        }

        HangGplx hang = hangGplxRepo.findById(req.getMaHang())
                .orElseThrow(() -> new RuntimeException("Hạng GPLX không hợp lệ: " + req.getMaHang()));

        Integer maTX = currentUser.getMaTK();
        boolean exists = taiXeRepo.existsById(maTX);
        if (exists) {
            if (taiXeRepo.existsByCccdAndMaTXNot(req.getCccd(), maTX)) {
                throw new RuntimeException("Số CCCD đã được đăng ký bởi tài xế khác!");
            }
            if (taiXeRepo.existsBySoGPLXAndMaTXNot(req.getSoGPLX(), maTX)) {
                throw new RuntimeException("Số GPLX đã được đăng ký bởi tài xế khác!");
            }
        } else {
            if (taiXeRepo.existsByCccd(req.getCccd())) {
                throw new RuntimeException("Số CCCD đã tồn tại trong hệ thống!");
            }
            if (taiXeRepo.existsBySoGPLX(req.getSoGPLX())) {
                throw new RuntimeException("Số GPLX đã tồn tại trong hệ thống!");
            }
        }

        TaiKhoan managedTk = taiKhoanRepo.findById(maTX).orElseThrow();
        TaiXe tx = taiXeRepo.findById(maTX).orElseGet(() -> TaiXe.builder().taiKhoan(managedTk).build());
        tx.setNgaySinh(req.getNgaySinh());
        tx.setCccd(req.getCccd());
        tx.setSoGPLX(req.getSoGPLX());
        tx.setHangGplx(hang);
        tx.setNgayHetHanGPLX(req.getNgayHetHanGPLX());
        tx.setTrangThaiDuyet("Chờ duyệt");
        tx.setLyDoTuChoi(null);

        TaiXe saved = taiXeRepo.save(tx);
        return toTaiXeDto(saved);
    }

    public List<Map<String, Object>> getDanhSachXe(Integer maTX) {
        List<Xe> list = xeRepo.findByTaiXe_MaTX(maTX);
        List<Map<String, Object>> res = new ArrayList<>();
        for (Xe x : list) {
            res.add(toXeDto(x));
        }
        return res;
    }

    @Transactional
    public Map<String, Object> themXe(TaiKhoan currentUser, XeRequest req) {
        TaiXe tx = taiXeRepo.findById(currentUser.getMaTK())
                .orElseThrow(() -> new RuntimeException("Vui lòng khai báo hồ sơ tài xế (CCCD/GPLX) trước khi thêm xe!"));

        String bienSo = req.getBienSo().trim().toUpperCase();
        if (xeRepo.existsById(bienSo)) {
            throw new RuntimeException("Biển số xe " + bienSo + " đã tồn tại trong hệ thống!");
        }

        LoaiXe loaiXe = loaiXeRepo.findById(req.getMaLoaiXe())
                .orElseThrow(() -> new RuntimeException("Loại xe không tồn tại!"));

        int driverRank = LICENSE_RANK.getOrDefault(tx.getHangGplx().getMaHang(), 0);
        int requiredRank = LICENSE_RANK.getOrDefault(loaiXe.getHangYeuCau().getMaHang(), 99);
        if (driverRank < requiredRank) {
            throw new RuntimeException("Bằng lái hạng " + tx.getHangGplx().getMaHang()
                    + " không đủ điều kiện điều khiển " + loaiXe.getTenLoaiXe()
                    + " (yêu cầu hạng " + loaiXe.getHangYeuCau().getMaHang() + " trở lên)!");
        }

        boolean isMotorbike = "Xe máy".equalsIgnoreCase(loaiXe.getTenLoaiXe());
        if (!isMotorbike) {
            if (req.getHanDangKiem() == null || !req.getHanDangKiem().isAfter(LocalDate.now())) {
                throw new RuntimeException("Xe tải bắt buộc phải nhập Hạn đăng kiểm còn hiệu lực!");
            }
        }

        Xe xe = Xe.builder()
                .bienSo(bienSo)
                .taiXe(tx)
                .loaiXe(loaiXe)
                .taiTrongKg(req.getTaiTrongKg())
                .kichThuoc(req.getKichThuoc())
                .hanDangKiem(isMotorbike ? null : req.getHanDangKiem())
                .hanBaoHiem(req.getHanBaoHiem())
                .build();

        return toXeDto(xeRepo.save(xe));
    }

    @Transactional
    public void xoaXe(TaiKhoan currentUser, String bienSo) {
        Xe xe = xeRepo.findById(bienSo)
                .orElseThrow(() -> new NoSuchElementException("Không tìm thấy xe " + bienSo));
        if (!xe.getTaiXe().getMaTX().equals(currentUser.getMaTK())) {
            throw new ForbiddenException("Bạn không có quyền xóa xe của tài xế khác!");
        }
        xeRepo.delete(xe);
    }

    public List<Map<String, Object>> getDanhSachGiayTo(Integer maTX) {
        List<GiayTo> list = giayToRepo.findByTaiXe_MaTX(maTX);
        List<Map<String, Object>> res = new ArrayList<>();
        for (GiayTo gt : list) {
            res.add(toGiayToDto(gt));
        }
        return res;
    }

    @Transactional
    public Map<String, Object> themGiayTo(TaiKhoan currentUser, GiayToRequest req) {
        TaiXe tx = taiXeRepo.findById(currentUser.getMaTK())
                .orElseThrow(() -> new RuntimeException("Vui lòng khai báo hồ sơ tài xế trước khi nộp giấy tờ!"));
        Xe xe = null;
        if (req.getBienSo() != null && !req.getBienSo().isBlank()) {
            xe = xeRepo.findById(req.getBienSo().trim().toUpperCase())
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy xe với biển số đã chọn"));
            if (!xe.getTaiXe().getMaTX().equals(tx.getMaTX())) {
                throw new ForbiddenException("Xe không thuộc quyền sở hữu của bạn");
            }
        }
        GiayTo gt = GiayTo.builder()
                .taiXe(tx)
                .xe(xe)
                .loaiGT(req.getLoaiGT())
                .duongDan(req.getDuongDan())
                .build();
        return toGiayToDto(giayToRepo.save(gt));
    }

    @Transactional
    public void xoaGiayTo(TaiKhoan currentUser, Integer maGT) {
        GiayTo gt = giayToRepo.findById(maGT)
                .orElseThrow(() -> new NoSuchElementException("Không tìm thấy giấy tờ"));
        if (!gt.getTaiXe().getMaTX().equals(currentUser.getMaTK())) {
            throw new ForbiddenException("Bạn không có quyền xóa giấy tờ này");
        }
        giayToRepo.delete(gt);
    }

    public Map<String, Object> toTaiXeDto(TaiXe tx) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("daKhaiBao", true);
        m.put("maTX", tx.getMaTX());
        m.put("hoTen", tx.getTaiKhoan().getHoTen());
        m.put("sdt", tx.getTaiKhoan().getSdt());
        m.put("email", tx.getTaiKhoan().getEmail());
        m.put("ngaySinh", tx.getNgaySinh());
        m.put("cccd", tx.getCccd());
        m.put("soGPLX", tx.getSoGPLX());
        m.put("maHang", tx.getHangGplx().getMaHang());
        m.put("tenHang", tx.getHangGplx().getTenhang());
        m.put("ngayHetHanGPLX", tx.getNgayHetHanGPLX());
        m.put("trangThaiDuyet", tx.getTrangThaiDuyet());
        m.put("ngayDuyet", tx.getNgayDuyet());
        m.put("lyDoTuChoi", tx.getLyDoTuChoi());
        return m;
    }

    public Map<String, Object> toXeDto(Xe x) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("bienSo", x.getBienSo());
        m.put("maLoaiXe", x.getLoaiXe().getMaLoaiXe());
        m.put("tenLoaiXe", x.getLoaiXe().getTenLoaiXe());
        m.put("taiTrongKg", x.getTaiTrongKg());
        m.put("kichThuoc", x.getKichThuoc());
        m.put("hanDangKiem", x.getHanDangKiem());
        m.put("hanBaoHiem", x.getHanBaoHiem());
        return m;
    }

    public Map<String, Object> toGiayToDto(GiayTo gt) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("maGT", gt.getMaGT());
        m.put("bienSo", gt.getXe() != null ? gt.getXe().getBienSo() : null);
        m.put("loaiGT", gt.getLoaiGT());
        m.put("duongDan", gt.getDuongDan());
        return m;
    }
}
