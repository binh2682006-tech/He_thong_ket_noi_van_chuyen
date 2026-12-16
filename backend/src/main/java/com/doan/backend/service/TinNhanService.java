package com.doan.backend.service;

import com.doan.backend.dto.TinNhanRequest;
import com.doan.backend.entity.*;
import com.doan.backend.exception.ForbiddenException;
import com.doan.backend.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
        return m;
    }
}
