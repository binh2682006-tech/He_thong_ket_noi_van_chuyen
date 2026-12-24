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
import java.time.LocalDateTime;
import java.time.Period;
import java.util.*;

@Service
@RequiredArgsConstructor
public class TaiXeService {
    private final TaiXeRepository taiXeRepo;
    private final XeRepository xeRepo;
    private final GiayToRepository giayToRepo;
    private final BaoGiaRepository baoGiaRepo;
    private final TaiKhoanRepository taiKhoanRepo;
    private final HangGplxRepository hangGplxRepo;
    private final LoaiXeRepository loaiXeRepo;
    private final ThamSoService thamSoService;
    private final ThongBaoService thongBaoService;

    private void notifyAdmins(String noiDung) {
        for (TaiKhoan admin : taiKhoanRepo.findByNhomNguoiDung_MaNhom(3)) {
            thongBaoService.guiThongBao(admin.getMaTK(), "HO_SO_TAI_XE_CHO_DUYET", noiDung);
        }
    }

    private static final Map<String, Integer> LICENSE_RANK = Map.of(
            "A1", 1,
            "A2", 2,
            "B2", 3,
            "C", 4
    );

    @Transactional(readOnly = true)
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
        // Chặn hạ hạng GPLX thấp hơn yêu cầu của phương tiện hiện đang đăng ký
        int newDriverRank = LICENSE_RANK.getOrDefault(hang.getMaHang(), 0);
        for (Xe existingXe : xeRepo.findByTaiXe_MaTX(maTX)) {
            String reqHang = existingXe.getLoaiXe().getHangYeuCau().getMaHang();
            int reqRank = LICENSE_RANK.getOrDefault(reqHang, 99);
            if (newDriverRank < reqRank) {
                throw new RuntimeException("Không thể hạ hạng GPLX xuống " + hang.getMaHang()
                        + " vì bạn đang đăng ký xe " + existingXe.getBienSo()
                        + " (" + existingXe.getLoaiXe().getTenLoaiXe() + ", yêu cầu hạng " + reqHang + ")!");
            }
        }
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
        notifyAdmins("Tài xế " + managedTk.getHoTen() + " (#" + maTX + ") vừa cập nhật hồ sơ CCCD/GPLX (hạng "
                + hang.getMaHang() + ") — đang chờ duyệt.");
        return toTaiXeDto(saved);
    }

    @Transactional(readOnly = true)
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

        Xe savedXe = xeRepo.save(xe);
        // Nếu tài xế chưa từng được duyệt thì giữ/chuyển Chờ duyệt; nếu đã duyệt rồi thì giữ nguyên quyền chạy xe cũ
        // (xe mới sẽ bị chặn ở BaoGiaService cho đến khi giấy tờ xe mới được Admin duyệt).
        if (!"Đã duyệt".equals(tx.getTrangThaiDuyet())) {
            tx.setTrangThaiDuyet("Chờ duyệt");
            tx.setLyDoTuChoi(null);
            taiXeRepo.save(tx);
        }
        notifyAdmins("Tài xế " + tx.getTaiKhoan().getHoTen() + " (#" + tx.getMaTX() + ") vừa thêm xe "
                + bienSo + " (" + loaiXe.getTenLoaiXe() + ") kèm giấy tờ — đang chờ duyệt.");

        return toXeDto(savedXe);
    }

    @Transactional
    public Map<String, Object> capNhatXe(TaiKhoan currentUser, String bienSoRaw, XeRequest req) {
        String bienSo = bienSoRaw.trim().toUpperCase();
        Xe xe = xeRepo.findById(bienSo)
                .orElseThrow(() -> new NoSuchElementException("Không tìm thấy xe " + bienSo));
        TaiXe tx = xe.getTaiXe();
        if (!tx.getMaTX().equals(currentUser.getMaTK())) {
            throw new ForbiddenException("Bạn không có quyền cập nhật xe của tài xế khác!");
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
        if (req.getHanBaoHiem() == null || !req.getHanBaoHiem().isAfter(LocalDate.now())) {
            throw new RuntimeException("Hạn bảo hiểm xe phải còn hiệu lực!");
        }

        xe.setLoaiXe(loaiXe);
        xe.setTaiTrongKg(req.getTaiTrongKg());
        xe.setKichThuoc(req.getKichThuoc());
        xe.setHanDangKiem(isMotorbike ? null : req.getHanDangKiem());
        xe.setHanBaoHiem(req.getHanBaoHiem());

        Xe saved = xeRepo.save(xe);
        notifyAdmins("Tài xế " + tx.getTaiKhoan().getHoTen() + " (#" + tx.getMaTX()
                + ") vừa cập nhật thông tin / gia hạn giấy tờ cho xe " + bienSo + ".");
        return toXeDto(saved);
    }

    @Transactional
    public void xoaXe(TaiKhoan currentUser, String bienSoRaw) {
        String bienSo = bienSoRaw.trim().toUpperCase();
        Xe xe = xeRepo.findById(bienSo)
                .orElseThrow(() -> new NoSuchElementException("Không tìm thấy xe " + bienSo));
        if (!xe.getTaiXe().getMaTX().equals(currentUser.getMaTK())) {
            throw new ForbiddenException("Bạn không có quyền xóa xe của tài xế khác!");
        }
        if (baoGiaRepo.existsByXe_BienSo(bienSo)) {
            throw new RuntimeException("Không thể xóa xe " + bienSo + " vì đã có báo giá hoặc chuyến hàng liên kết!");
        }
        giayToRepo.deleteByXe_BienSo(bienSo);
        xeRepo.delete(xe);
    }

    @Transactional(readOnly = true)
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
        final String loaiGT = req.getLoaiGT().trim();
        final Xe targetXe = xe;
        final String targetBienSo = (targetXe != null) ? targetXe.getBienSo() : null;

        // Nếu đã có giấy tờ cùng loại & cùng biển số thì cập nhật lại tệp và đặt trạng thái Chờ duyệt.
        // Riêng GPLX cá nhân (VD: nâng hạng "GPLX hạng A1" -> "GPLX hạng B2") cập nhật đè bản ghi GPLX cũ để tránh trùng 2 dòng.
        boolean isPersonalGplx = (targetBienSo == null) && loaiGT.toLowerCase(Locale.ROOT).startsWith("gplx");
        GiayTo gt = giayToRepo.findByTaiXe_MaTX(tx.getMaTX()).stream()
                .filter(existing -> {
                    String existingBs = existing.getXe() != null ? existing.getXe().getBienSo() : null;
                    if (!Objects.equals(existingBs, targetBienSo)) return false;
                    if (isPersonalGplx && existing.getLoaiGT().toLowerCase(Locale.ROOT).startsWith("gplx")) {
                        return true;
                    }
                    return existing.getLoaiGT().equalsIgnoreCase(loaiGT);
                })
                .findFirst()
                .orElseGet(() -> GiayTo.builder().taiXe(tx).xe(targetXe).loaiGT(loaiGT).build());

        gt.setLoaiGT(loaiGT);
        gt.setDuongDan(req.getDuongDan());
        gt.setTrangThai("Chờ duyệt");
        gt.setNgayTaiLen(LocalDateTime.now());

        GiayTo savedGt = giayToRepo.save(gt);
        // Không khóa hồ sơ tài xế đang "Đã duyệt" khi chỉ bổ sung giấy tờ xe/cá nhân lẻ;
        // nếu hồ sơ đang ở trạng thái Từ chối thì chuyển lại Chờ duyệt để Admin xét lại.
        if (!"Đã duyệt".equals(tx.getTrangThaiDuyet())) {
            tx.setTrangThaiDuyet("Chờ duyệt");
            tx.setLyDoTuChoi(null);
            taiXeRepo.save(tx);
        }
        if (!Boolean.TRUE.equals(req.getBoQuaThongBao())) {
            notifyAdmins("Tài xế " + tx.getTaiKhoan().getHoTen() + " (#" + tx.getMaTX() + ") vừa tải giấy tờ \""
                    + loaiGT + "\"" + (targetBienSo != null ? " (xe " + targetBienSo + ")" : "") + " — đang chờ duyệt.");
        }

        return toGiayToDto(savedGt);
    }

    @Transactional
    public void xoaGiayTo(TaiKhoan currentUser, Integer maGT) {
        GiayTo gt = giayToRepo.findById(maGT)
                .orElseThrow(() -> new NoSuchElementException("Không tìm thấy giấy tờ"));
        if (!gt.getTaiXe().getMaTX().equals(currentUser.getMaTK())) {
            throw new ForbiddenException("Bạn không có quyền xóa giấy tờ này");
        }
        if ("Đã duyệt".equals(gt.getTrangThai()) && "Đã duyệt".equals(gt.getTaiXe().getTrangThaiDuyet())) {
            throw new RuntimeException("Không thể xóa giấy tờ đã được phê duyệt! Vui lòng tải ảnh cập nhật mới thay thế để Admin duyệt lại.");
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

    /**
     * Trả về danh sách các giấy tờ xe bắt buộc còn thiếu hoặc chưa ở trạng thái "Đã duyệt".
     * - Xe máy: bắt buộc Cà-vẹt xe + Bảo hiểm.
     * - Xe khác (bán tải / tải): bắt buộc Cà-vẹt xe + Bảo hiểm + Đăng kiểm.
     */
    public List<String> getGiayToThieuDaDuyet(Xe xe) {
        List<String> thieu = new ArrayList<>();
        List<GiayTo> docs = giayToRepo.findByXe_BienSo(xe.getBienSo());
        boolean hasApprovedCaVet = docs.stream().anyMatch(g ->
                "Đã duyệt".equals(g.getTrangThai())
                        && g.getLoaiGT() != null && g.getLoaiGT().toLowerCase(Locale.ROOT).contains("cà-vẹt"));
        boolean hasApprovedBaoHiem = docs.stream().anyMatch(g ->
                "Đã duyệt".equals(g.getTrangThai())
                        && g.getLoaiGT() != null && g.getLoaiGT().toLowerCase(Locale.ROOT).contains("bảo hiểm"));
        boolean isMotorbike = xe.getLoaiXe() != null && "Xe máy".equalsIgnoreCase(xe.getLoaiXe().getTenLoaiXe());
        boolean hasApprovedDangKiem = docs.stream().anyMatch(g ->
                "Đã duyệt".equals(g.getTrangThai())
                        && g.getLoaiGT() != null && g.getLoaiGT().toLowerCase(Locale.ROOT).contains("đăng kiểm"));
        if (!hasApprovedCaVet) thieu.add("Cà-vẹt xe");
        if (!hasApprovedBaoHiem) thieu.add("Bảo hiểm");
        if (!isMotorbike && !hasApprovedDangKiem) thieu.add("Đăng kiểm");
        return thieu;
    }

    /** Kiểm tra xe có đủ điều kiện hoạt động (GPLX còn hạn, bảo hiểm/đăng kiểm còn hạn và đủ giấy tờ "Đã duyệt"). */
    public boolean isXeDuDieuKienHoatDong(Xe xe) {
        if (xe == null || xe.getTaiXe() == null) return false;
        LocalDate today = LocalDate.now();
        TaiXe tx = xe.getTaiXe();
        if (tx.getNgayHetHanGPLX() == null || !tx.getNgayHetHanGPLX().isAfter(today)) return false;
        if (xe.getHanBaoHiem() == null || !xe.getHanBaoHiem().isAfter(today)) return false;
        boolean isMotorbike = xe.getLoaiXe() != null && "Xe máy".equalsIgnoreCase(xe.getLoaiXe().getTenLoaiXe());
        if (!isMotorbike && (xe.getHanDangKiem() == null || !xe.getHanDangKiem().isAfter(today))) return false;
        return getGiayToThieuDaDuyet(xe).isEmpty();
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
        String status = (gt.getTrangThai() != null && !gt.getTrangThai().isBlank())
                ? gt.getTrangThai()
                : (gt.getTaiXe() != null ? gt.getTaiXe().getTrangThaiDuyet() : "Chờ duyệt");
        m.put("trangThai", status);
        m.put("ngayTaiLen", gt.getNgayTaiLen());
        return m;
    }
}
