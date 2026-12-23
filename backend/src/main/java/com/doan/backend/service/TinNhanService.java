package com.doan.backend.service;

import com.doan.backend.dto.DeXuatGiaRequest;
import com.doan.backend.dto.TinNhanRequest;
import com.doan.backend.entity.*;
import com.doan.backend.exception.ForbiddenException;
import com.doan.backend.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class TinNhanService {
    private final TinNhanRepository tinNhanRepo;
    private final BaiDangRepository baiDangRepo;
    private final BaoGiaRepository baoGiaRepo;
    private final TaiKhoanRepository taiKhoanRepo;
    private final ThongBaoService thongBaoService;

    private void validateParticipant(TaiKhoan currentUser, BaiDang bd, BaoGia bg, Integer doiTacId) {
        Integer me = currentUser.getMaTK();
        Integer chuHangId = bd.getKhachHang().getMaTK();

        if (bg != null) {
            if (!bg.getBaiDang().getMaBD().equals(bd.getMaBD())) {
                throw new RuntimeException("Báo giá không thuộc bài đăng này!");
            }
            Integer taiXeId = bg.getTaiXe().getMaTX();
            boolean validPair = (me.equals(chuHangId) && doiTacId.equals(taiXeId))
                    || (me.equals(taiXeId) && doiTacId.equals(chuHangId));
            if (!validPair) {
                throw new ForbiddenException("Bạn không có quyền tham gia hội thoại của báo giá này!");
            }
        } else {
            if (!me.equals(chuHangId) && !doiTacId.equals(chuHangId)) {
                throw new ForbiddenException("Hội thoại phải diễn ra giữa chủ hàng và tài xế!");
            }
        }
    }

    @Transactional
    public List<Map<String, Object>> getMessages(TaiKhoan currentUser, Integer maBD, Integer maBG, Integer doiTacId) {
        BaiDang bd = baiDangRepo.findById(maBD)
                .orElseThrow(() -> new NoSuchElementException("Không tìm thấy bài đăng #" + maBD));
        BaoGia bg = (maBG != null) ? baoGiaRepo.findById(maBG)
                .orElseThrow(() -> new NoSuchElementException("Không tìm thấy báo giá #" + maBG)) : null;

        validateParticipant(currentUser, bd, bg, doiTacId);

        tinNhanRepo.markConversationAsRead(maBD, maBG, doiTacId, currentUser.getMaTK());

        List<TinNhan> list = tinNhanRepo.findConversation(maBD, maBG, currentUser.getMaTK(), doiTacId);
        List<Map<String, Object>> res = new ArrayList<>();
        for (TinNhan tn : list) {
            res.add(toDto(tn));
        }
        return res;
    }

    public long getUnreadCount(TaiKhoan currentUser) {
        return tinNhanRepo.countByNguoiNhan_MaTKAndDaDocFalse(currentUser.getMaTK());
    }

    @Transactional
    public Map<String, Object> sendMessage(TaiKhoan currentUser, TinNhanRequest req) {
        BaiDang bd = baiDangRepo.findById(req.getMaBD())
                .orElseThrow(() -> new NoSuchElementException("Không tìm thấy bài đăng #" + req.getMaBD()));
        BaoGia bg = (req.getMaBG() != null) ? baoGiaRepo.findById(req.getMaBG())
                .orElseThrow(() -> new NoSuchElementException("Không tìm thấy báo giá #" + req.getMaBG())) : null;
        TaiKhoan nguoiNhan = taiKhoanRepo.findById(req.getMaNguoiNhan())
                .orElseThrow(() -> new NoSuchElementException("Không tìm thấy người nhận"));

        validateParticipant(currentUser, bd, bg, nguoiNhan.getMaTK());

        TaiKhoan nguoiGui = taiKhoanRepo.findById(currentUser.getMaTK()).orElseThrow();
        TinNhan saved = tinNhanRepo.save(TinNhan.builder()
                .baiDang(bd)
                .baoGia(bg)
                .nguoiGui(nguoiGui)
                .nguoiNhan(nguoiNhan)
                .noiDung(req.getNoiDung().trim())
                .thoiGian(LocalDateTime.now())
                .daDoc(false)
                .build());

        thongBaoService.guiThongBao(nguoiNhan.getMaTK(), "TIN_NHAN_MOI",
                nguoiGui.getHoTen() + " đã nhắn tin trong đơn #" + bd.getMaBD());

        return toDto(saved);
    }

    public List<Map<String, Object>> getConversations(TaiKhoan currentUser) {
        List<TinNhan> all = tinNhanRepo.findMyMessages(currentUser.getMaTK());
        Map<String, Map<String, Object>> dedup = new LinkedHashMap<>();
        for (TinNhan tn : all) {
            TaiKhoan partner = tn.getNguoiGui().getMaTK().equals(currentUser.getMaTK()) ? tn.getNguoiNhan() : tn.getNguoiGui();
            Integer maBG = tn.getBaoGia() != null ? tn.getBaoGia().getMaBG() : null;
            String key = tn.getBaiDang().getMaBD() + "_" + maBG + "_" + partner.getMaTK();
            if (!dedup.containsKey(key)) {
                Map<String, Object> conv = new LinkedHashMap<>();
                conv.put("maBD", tn.getBaiDang().getMaBD());
                conv.put("tieuDe", tn.getBaiDang().getTieuDe());
                conv.put("maBG", maBG);
                conv.put("doiTacId", partner.getMaTK());
                conv.put("tenDoiTac", partner.getHoTen());
                conv.put("trangThaiDon", tn.getBaiDang().getTrangThai());
                conv.put("tinNhanCuoi", tn.getNoiDung());
                conv.put("thoiGian", tn.getThoiGian());
                conv.put("soChuaDoc", tinNhanRepo.countUnreadInConversation(
                        tn.getBaiDang().getMaBD(), maBG, partner.getMaTK(), currentUser.getMaTK()));
                dedup.put(key, conv);
            }
        }
        return new ArrayList<>(dedup.values());
    }

    @Transactional
    public Map<String, Object> proposePrice(TaiKhoan currentUser, DeXuatGiaRequest req) {
        if (req.getMaBG() == null) {
            throw new RuntimeException("Điều chỉnh giá chỉ áp dụng trong hội thoại gắn với một báo giá!");
        }
        if (req.getMaBD() == null) {
            throw new RuntimeException("Thiếu mã bài đăng!");
        }
        if (req.getMaNguoiNhan() == null) {
            throw new RuntimeException("Thiếu người nhận đề xuất!");
        }
        if (req.getGiaMoi() == null || req.getGiaMoi().compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("Giá đề xuất phải lớn hơn 0!");
        }
        BaiDang bd = baiDangRepo.findById(req.getMaBD())
                .orElseThrow(() -> new NoSuchElementException("Không tìm thấy bài đăng #" + req.getMaBD()));
        BaoGia bg = baoGiaRepo.findById(req.getMaBG())
                .orElseThrow(() -> new NoSuchElementException("Không tìm thấy báo giá #" + req.getMaBG()));
        TaiKhoan nguoiNhan = taiKhoanRepo.findById(req.getMaNguoiNhan())
                .orElseThrow(() -> new NoSuchElementException("Không tìm thấy người nhận"));
        validateParticipant(currentUser, bd, bg, nguoiNhan.getMaTK());
        if (nguoiNhan.getMaTK().equals(currentUser.getMaTK())) {
            throw new RuntimeException("Không thể tự gửi đề xuất giá cho chính mình!");
        }
        if (!"Đã duyệt".equals(bd.getTrangThai())) {
            throw new RuntimeException("Chỉ được điều chỉnh giá khi bài đăng đang ở trạng thái Đã duyệt!");
        }
        if (!"Còn hiệu lực".equals(bg.getTrangThai())) {
            throw new RuntimeException("Chỉ được điều chỉnh giá khi báo giá còn hiệu lực!");
        }
        if (bg.getGiaBao() != null && req.getGiaMoi().compareTo(bg.getGiaBao()) == 0) {
            throw new RuntimeException("Giá đề xuất phải khác giá báo hiện tại!");
        }
        PricingHelper.kiemTraGia(bd.getLoaiXe(), bd.getToaDoLay(), bd.getToaDoGiao(),
                bd.getKhoiLuongKg(), bd.getGiaoNhanh(), bd.getPhiDichVuThem(), req.getGiaMoi());

        // Vô hiệu hoá các thẻ đề xuất cũ còn đang chờ trong cùng báo giá.
        for (TinNhan old : tinNhanRepo.findByBaoGia_MaBGAndLoaiTinNhanAndTrangThaiDeXuat(
                bg.getMaBG(), "PRICE_OFFER", "Đang chờ")) {
            old.setTrangThaiDeXuat("Đã thay thế");
            tinNhanRepo.save(old);
        }

        TaiKhoan nguoiGui = taiKhoanRepo.findById(currentUser.getMaTK()).orElseThrow();
        String ghiChu = req.getGhiChu() != null ? req.getGhiChu().trim() : "";
        String noiDung = "Đề xuất điều chỉnh giá: " + dinhDangTien(bg.getGiaBao()) + "đ → "
                + dinhDangTien(req.getGiaMoi()) + "đ" + (ghiChu.isEmpty() ? "" : " (" + ghiChu + ")");

        TinNhan saved = tinNhanRepo.save(TinNhan.builder()
                .baiDang(bd)
                .baoGia(bg)
                .nguoiGui(nguoiGui)
                .nguoiNhan(nguoiNhan)
                .noiDung(noiDung)
                .thoiGian(LocalDateTime.now())
                .daDoc(false)
                .loaiTinNhan("PRICE_OFFER")
                .giaDeXuat(req.getGiaMoi())
                .trangThaiDeXuat("Đang chờ")
                .build());

        thongBaoService.guiThongBao(nguoiNhan.getMaTK(), "DE_XUAT_DIEU_CHINH_GIA",
                nguoiGui.getHoTen() + " đề xuất điều chỉnh giá báo đơn #" + bd.getMaBD()
                        + " thành " + dinhDangTien(req.getGiaMoi()) + "đ.");
        return toDto(saved);
    }

    @Transactional
    public Map<String, Object> respondPriceOffer(Integer maTN, TaiKhoan currentUser, String hanhDongRaw) {
        TinNhan tn = tinNhanRepo.findById(maTN)
                .orElseThrow(() -> new NoSuchElementException("Không tìm thấy tin nhắn #" + maTN));
        if (!"PRICE_OFFER".equals(tn.getLoaiTinNhan())) {
            throw new RuntimeException("Tin nhắn này không phải thẻ đề xuất điều chỉnh giá!");
        }
        if (!tn.getNguoiNhan().getMaTK().equals(currentUser.getMaTK())) {
            throw new ForbiddenException("Chỉ đối phương (người nhận đề xuất) mới được phản hồi đề xuất này!");
        }
        String hanhDong = hanhDongRaw == null ? "" : hanhDongRaw.trim().toUpperCase(Locale.ROOT);
        if (!"ACCEPT".equals(hanhDong) && !"REJECT".equals(hanhDong)) {
            throw new RuntimeException("Hành động phải là ACCEPT hoặc REJECT!");
        }
        if (!"Đang chờ".equals(tn.getTrangThaiDeXuat())) {
            throw new RuntimeException("Đề xuất giá này đã được xử lý hoặc đã bị thay thế!");
        }
        BaiDang bd = tn.getBaiDang();
        BaoGia bg = tn.getBaoGia();
        if (bg == null) {
            throw new RuntimeException("Tin nhắn này không gắn với báo giá!");
        }
        if (!"Đã duyệt".equals(bd.getTrangThai())) {
            throw new RuntimeException("Bài đăng không còn ở trạng thái Đã duyệt!");
        }
        if (!"Còn hiệu lực".equals(bg.getTrangThai())) {
            throw new RuntimeException("Báo giá không còn hiệu lực!");
        }

        TaiKhoan nguoiPhanHoi = taiKhoanRepo.findById(currentUser.getMaTK()).orElseThrow();
        if ("ACCEPT".equals(hanhDong)) {
            PricingHelper.kiemTraGia(bd.getLoaiXe(), bd.getToaDoLay(), bd.getToaDoGiao(),
                    bd.getKhoiLuongKg(), bd.getGiaoNhanh(), bd.getPhiDichVuThem(), tn.getGiaDeXuat());
            bg.setGiaBao(tn.getGiaDeXuat());
            baoGiaRepo.save(bg);
            tn.setTrangThaiDeXuat("Đã chấp nhận");
            tinNhanRepo.save(tn);
            tinNhanRepo.save(TinNhan.builder()
                    .baiDang(bd)
                    .baoGia(bg)
                    .nguoiGui(nguoiPhanHoi)
                    .nguoiNhan(tn.getNguoiGui())
                    .noiDung("Đã chốt điều chỉnh giá báo mới: " + dinhDangTien(tn.getGiaDeXuat())
                            + "đ. Khách hàng có thể bấm Chốt tài xế ngay!")
                    .thoiGian(LocalDateTime.now())
                    .daDoc(false)
                    .loaiTinNhan("PRICE_ACCEPTED")
                    .giaDeXuat(tn.getGiaDeXuat())
                    .trangThaiDeXuat("Đã chấp nhận")
                    .build());
            thongBaoService.guiThongBao(tn.getNguoiGui().getMaTK(), "CHAP_NHAN_DIEU_CHINH_GIA",
                    nguoiPhanHoi.getHoTen() + " đã chấp nhận điều chỉnh giá báo đơn #" + bd.getMaBD()
                            + " thành " + dinhDangTien(tn.getGiaDeXuat()) + "đ.");
        } else {
            tn.setTrangThaiDeXuat("Đã từ chối");
            tinNhanRepo.save(tn);
            tinNhanRepo.save(TinNhan.builder()
                    .baiDang(bd)
                    .baoGia(bg)
                    .nguoiGui(nguoiPhanHoi)
                    .nguoiNhan(tn.getNguoiGui())
                    .noiDung("Đã từ chối đề xuất mức giá " + dinhDangTien(tn.getGiaDeXuat())
                            + "đ. Giá báo giữ nguyên: " + dinhDangTien(bg.getGiaBao()) + "đ.")
                    .thoiGian(LocalDateTime.now())
                    .daDoc(false)
                    .loaiTinNhan("PRICE_REJECTED")
                    .giaDeXuat(tn.getGiaDeXuat())
                    .trangThaiDeXuat("Đã từ chối")
                    .build());
            thongBaoService.guiThongBao(tn.getNguoiGui().getMaTK(), "TU_CHOI_DIEU_CHINH_GIA",
                    nguoiPhanHoi.getHoTen() + " đã từ chối điều chỉnh giá báo đơn #" + bd.getMaBD() + ".");
        }

        Map<String, Object> res = new LinkedHashMap<>();
        res.put("tinNhan", toDto(tn));
        res.put("giaBaoMoi", bg.getGiaBao());
        return res;
    }

    private String dinhDangTien(BigDecimal value) {
        if (value == null) return "0";
        return String.format("%,d", value.longValue());
    }

    private Map<String, Object> toDto(TinNhan tn) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("maTN", tn.getMaTN());
        m.put("maBD", tn.getBaiDang().getMaBD());
        m.put("maBG", tn.getBaoGia() != null ? tn.getBaoGia().getMaBG() : null);
        m.put("maNguoiGui", tn.getNguoiGui().getMaTK());
        m.put("tenNguoiGui", tn.getNguoiGui().getHoTen());
        m.put("maNguoiNhan", tn.getNguoiNhan().getMaTK());
        m.put("noiDung", tn.getNoiDung());
        m.put("thoiGian", tn.getThoiGian());
        m.put("daDoc", Boolean.TRUE.equals(tn.getDaDoc()));
        m.put("loaiTinNhan", tn.getLoaiTinNhan() != null ? tn.getLoaiTinNhan() : "TEXT");
        m.put("giaDeXuat", tn.getGiaDeXuat());
        m.put("trangThaiDeXuat", tn.getTrangThaiDeXuat());
        return m;
    }
}
