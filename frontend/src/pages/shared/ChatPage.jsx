import { useEffect, useRef, useState } from 'react';
import { Link, useNavigate, useSearchParams } from 'react-router-dom';
import { tinNhanApi } from '../../api/tinNhanApi';
import { baiDangApi } from '../../api/baiDangApi';
import { baoGiaApi } from '../../api/baoGiaApi';
import { useAuth } from '../../context/AuthContext';
import { formatDateTime } from '../../utils/format';
import { formatVND } from '../../utils/pricing';
import ConfirmModal from '../../components/UI/ConfirmModal';

const STATUS_STYLE = {
  'Chờ duyệt': 'bg-amber-100 text-amber-800',
  'Đã duyệt': 'bg-emerald-100 text-emerald-800',
  'Đã chọn tài xế': 'bg-sky-100 text-sky-800',
  'Hoàn thành': 'bg-slate-200 text-slate-700',
  'Đã hủy': 'bg-red-100 text-red-700',
};

const QUOTE_STYLE = {
  'Còn hiệu lực': 'bg-emerald-100 text-emerald-800',
  'Được chọn': 'bg-sky-100 text-sky-800',
  'Hết hạn': 'bg-slate-200 text-slate-600',
  'Rút lại': 'bg-red-100 text-red-700',
};

const OFFER_STATUS_STYLE = {
  'Đang chờ': 'bg-amber-100 text-amber-800',
  'Đã chấp nhận': 'bg-emerald-100 text-emerald-800',
  'Đã từ chối': 'bg-red-100 text-red-700',
  'Đã thay thế': 'bg-slate-200 text-slate-600',
};

const priceSig = (list) =>
  (list || [])
    .filter((m) => m.loaiTinNhan && m.loaiTinNhan.startsWith('PRICE_'))
    .map((m) => `${m.maTN}:${m.trangThaiDeXuat || ''}`)
    .join('|');

export default function ChatPage() {
  const { user } = useAuth();
  const navigate = useNavigate();
  const [params] = useSearchParams();
  const [conversations, setConversations] = useState([]);
  const [active, setActive] = useState(() => {
    const maBD = params.get('maBD');
    const maBG = params.get('maBG');
    const doiTacId = params.get('doiTacId');
    return maBD && doiTacId ? { maBD: Number(maBD), maBG: maBG ? Number(maBG) : null, doiTacId: Number(doiTacId) } : null;
  });
  const [messages, setMessages] = useState([]);
  const [text, setText] = useState('');
  const [postInfo, setPostInfo] = useState(null);
  const [quoteInfo, setQuoteInfo] = useState(null);
  const [cardErr, setCardErr] = useState('');
  const [choosing, setChoosing] = useState(false);
  const [openChoose, setOpenChoose] = useState(false);
  const [openOffer, setOpenOffer] = useState(false);
  const [offerForm, setOfferForm] = useState({ giaMoi: '', ghiChu: '' });
  const [offerErr, setOfferErr] = useState('');
  const [sendingOffer, setSendingOffer] = useState(false);
  const [respondingId, setRespondingId] = useState(null);
  const sigRef = useRef(null);

  const activeConv = active
    ? conversations.find((c) => c.maBD === active.maBD && c.doiTacId === active.doiTacId)
    : null;

  useEffect(() => {
    tinNhanApi.getConversations().then((list) => setConversations(list || [])).catch(() => {});
  }, []);

  useEffect(() => {
    if (!active) return;
    sigRef.current = null;
    setOpenOffer(false);
    setOfferErr('');
    const load = () => {
      tinNhanApi
        .getMessages(active)
        .then((res) => {
          const list = res || [];
          setMessages(list);
          setConversations((prev) =>
            prev.map((c) =>
              c.maBD === active.maBD && c.doiTacId === active.doiTacId && (c.maBG || null) === (active.maBG || null)
                ? { ...c, soChuaDoc: 0 }
                : c
            )
          );
          window.dispatchEvent(new Event('chat-unread-changed'));
          // Polling 3s: khi đối phương phản hồi thẻ đề xuất giá -> tự cập nhật báo giá đầu khung chat
          const sig = priceSig(list);
          if (sigRef.current !== null && sigRef.current !== sig && active.maBG) {
            baoGiaApi
              .listByPost(active.maBD)
              .then((quotes) => {
                const found = (quotes || []).find((q) => q.maBG === Number(active.maBG));
                if (found) setQuoteInfo(found);
              })
              .catch(() => {});
          }
          sigRef.current = sig;
        })
        .catch(() => {});
    };
    load();
    const t = setInterval(load, 3000);
    return () => clearInterval(t);
  }, [active]);

  // Tải chi tiết đơn + báo giá kể cả khi hội thoại mới chưa có tin nhắn.
  useEffect(() => {
    if (!active?.maBD) {
      setPostInfo(null);
      setQuoteInfo(null);
      return;
    }
    let cancelled = false;
    setCardErr('');
    const maBG = active.maBG || activeConv?.maBG;
    Promise.all([
      baiDangApi.getPostDetail(active.maBD).catch(() => null),
      baoGiaApi.listByPost(active.maBD).catch(() => []),
    ]).then(([post, quotes]) => {
      if (cancelled) return;
      setPostInfo(post);
      const list = quotes || [];
      let mine = maBG ? list.find((q) => q.maBG === Number(maBG)) : null;
      if (!mine && user?.maNhom === 2) mine = list.find((q) => q.maTX === user.maTK) || null;
      if (!mine && user?.maNhom === 1) {
        mine = list.find((q) => q.maTX === active.doiTacId)
          || list.find((q) => q.trangThai === 'Được chọn')
          || null;
      }
      setQuoteInfo(mine);
    });
    return () => {
      cancelled = true;
    };
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [active?.maBD, active?.maBG, activeConv?.maBG, user?.maTK, user?.maNhom]);

  const refreshMessages = async () => {
    if (!active) return;
    const [updated, convs] = await Promise.all([
      tinNhanApi.getMessages(active),
      tinNhanApi.getConversations(),
    ]);
    const list = updated || [];
    setMessages(list);
    setConversations(convs || []);
    sigRef.current = priceSig(list);
  };

  const refreshQuotes = async () => {
    if (!active?.maBD) return;
    try {
      const quotes = await baoGiaApi.listByPost(active.maBD);
      const list = quotes || [];
      const bgId = active.maBG || activeConv?.maBG;
      let mine = bgId ? list.find((q) => q.maBG === Number(bgId)) : null;
      if (!mine && user?.maNhom === 2) mine = list.find((q) => q.maTX === user.maTK) || null;
      if (!mine && user?.maNhom === 1) {
        mine = list.find((q) => q.maTX === active.doiTacId)
          || list.find((q) => q.trangThai === 'Được chọn')
          || null;
      }
      setQuoteInfo(mine);
    } catch {
      // ignore
    }
  };

  const handleSend = async (e) => {
    e.preventDefault();
    if (!text.trim() || !active) return;
    await tinNhanApi.send({
      maBD: active.maBD,
      maBG: active.maBG,
      maNguoiNhan: active.doiTacId,
      noiDung: text.trim(),
    });
    setText('');
    await refreshMessages();
  };

  const handlePropose = async (e) => {
    e.preventDefault();
    if (!quoteInfo || !active) return;
    setOfferErr('');
    const gia = Number(offerForm.giaMoi);
    if (!Number.isFinite(gia) || gia <= 0) {
      setOfferErr('Vui lòng nhập giá đề xuất hợp lệ');
      return;
    }
    if (gia === Number(quoteInfo.giaBao)) {
      setOfferErr('Giá đề xuất phải khác giá hiện tại');
      return;
    }
    if (postInfo?.giaMin && (gia < Number(postInfo.giaMin) || (postInfo.giaMax && gia > Number(postInfo.giaMax)))) {
      setOfferErr(`Giá phải nằm trong khung hợp lệ ${formatVND(postInfo.giaMin)} – ${formatVND(postInfo.giaMax)}`);
      return;
    }
    setSendingOffer(true);
    try {
      await tinNhanApi.proposePrice({
        maBD: active.maBD,
        maBG: quoteInfo.maBG,
        maNguoiNhan: active.doiTacId,
        giaMoi: gia,
        ghiChu: offerForm.ghiChu.trim(),
      });
      setOfferForm({ giaMoi: '', ghiChu: '' });
      setOpenOffer(false);
      await refreshMessages();
      await refreshQuotes();
    } catch (error) {
      setOfferErr(error.response?.data?.message || 'Không gửi được đề xuất giá');
    } finally {
      setSendingOffer(false);
    }
  };

  const handleRespondOffer = async (m, hanhDong) => {
    setCardErr('');
    setRespondingId(m.maTN);
    try {
      await tinNhanApi.respondPriceOffer(m.maTN, hanhDong);
      await refreshMessages();
      await refreshQuotes();
    } catch (error) {
      setCardErr(error.response?.data?.message || 'Không phản hồi được đề xuất giá');
    } finally {
      setRespondingId(null);
    }
  };

  const handleChoose = async () => {
    if (!quoteInfo) return;
    setOpenChoose(false);
    setChoosing(true);
    setCardErr('');
    try {
      const res = await baoGiaApi.chooseDriver(quoteInfo.maBG);
      navigate(`/customer/escrow?maChuyen=${res.maChuyen}`);
    } catch (error) {
      setCardErr(error.response?.data?.message || 'Không chốt được tài xế');
    } finally {
      setChoosing(false);
    }
  };

  const maChuyen = postInfo?.maChuyen
    || (quoteInfo && conversations.find((c) => c.maBD === quoteInfo.maBD)?.maChuyen);

  return (
    <div className="space-y-4">
      <h1 className="text-2xl font-bold text-slate-800">Chat thương lượng 1-1</h1>
      <div className="grid grid-cols-1 md:grid-cols-3 gap-4 h-[560px]">
        <div className="bg-white rounded-xl border border-slate-200 overflow-y-auto divide-y">
          {conversations.map((c, idx) => (
            <button
              key={idx}
              onClick={() => setActive({ maBD: c.maBD, maBG: c.maBG, doiTacId: c.doiTacId })}
              className={`w-full text-left p-3 hover:bg-slate-50 ${
                active && active.maBD === c.maBD && active.doiTacId === c.doiTacId ? 'bg-brand-soft/60' : ''
              }`}
            >
              <div className="flex items-center justify-between gap-2">
                <div className={`text-sm truncate ${c.soChuaDoc > 0 ? 'font-bold text-slate-900' : 'font-semibold'}`}>
                  {c.tenDoiTac} — Đơn #{c.maBD}
                </div>
                {c.soChuaDoc > 0 && (
                  <span className="inline-flex items-center justify-center min-w-[20px] h-5 px-1.5 rounded-full bg-red-600 text-white text-[10px] font-bold shrink-0">
                    {c.soChuaDoc > 99 ? '99+' : c.soChuaDoc}
                  </span>
                )}
              </div>
              <div className="text-xs text-slate-600 truncate">{c.tieuDe}</div>
              <div className="flex items-center gap-2 mt-1">
                {c.trangThaiDon && (
                  <span className={`text-[10px] px-2 py-0.5 rounded-full font-semibold ${STATUS_STYLE[c.trangThaiDon] || 'bg-slate-100 text-slate-700'}`}>
                    {c.trangThaiDon}
                  </span>
                )}
                <span className="text-[10px] text-slate-400">{formatDateTime(c.thoiGian)}</span>
              </div>
              <div className={`text-xs truncate mt-1 ${c.soChuaDoc > 0 ? 'font-semibold text-slate-900' : 'text-slate-500'}`}>
                {c.tinNhanCuoi}
              </div>
            </button>
          ))}
          {conversations.length === 0 && <div className="p-4 text-sm text-slate-400">Chưa có hội thoại nào</div>}
        </div>

        <div className="md:col-span-2 bg-white rounded-xl border border-slate-200 flex flex-col min-h-0">
          {active && (
            <div className="p-3 border-b space-y-2">
              <div className="flex flex-wrap items-center gap-2 text-sm">
                <span className="font-semibold">{activeConv?.tenDoiTac || (quoteInfo ? quoteInfo.tenTaiXe : 'Hội thoại mới')}</span>
                <span className="text-slate-500">Đơn #{active.maBD}{postInfo ? ` — ${postInfo.tieuDe}` : ''}</span>
                {postInfo?.trangThai && (
                  <span className={`text-xs px-2 py-0.5 rounded-full font-semibold ${STATUS_STYLE[postInfo.trangThai] || 'bg-slate-100 text-slate-700'}`}>
                    {postInfo.trangThai}
                  </span>
                )}
              </div>

              {(postInfo || quoteInfo) && (
                <div className="rounded-xl border border-slate-200 bg-slate-50 p-3 space-y-2">
                  {postInfo && (
                    <>
                      <div className="text-sm text-slate-700 flex items-center gap-2 flex-wrap">
                        <span className="w-2 h-2 rounded-full bg-brand inline-block" />
                        <span className="truncate max-w-[220px]">{postInfo.diemLay}</span>
                        <span className="text-slate-400">→</span>
                        <span className="w-2 h-2 rounded-full bg-emerald-500 inline-block" />
                        <span className="truncate max-w-[220px]">{postInfo.diemGiao}</span>
                      </div>
                      <div className="text-xs text-slate-500">
                        {postInfo.khoiLuongKg} kg • {postInfo.tenLoaiXe} • {postInfo.tenLoaiHang}
                        {' • '}Giá mong muốn: <b className="text-slate-700">{formatVND(postInfo.giaMongMuon)}</b>
                      </div>
                    </>
                  )}
                  {quoteInfo && (
                    <div className="text-xs text-slate-600 flex flex-wrap items-center gap-2">
                      <span>Báo giá của <b>{quoteInfo.tenTaiXe}</b>:</span>
                      <b className="text-brand-dark text-base">{formatVND(quoteInfo.giaBao)}</b>
                      <span className={`px-2 py-0.5 rounded-full font-semibold ${QUOTE_STYLE[quoteInfo.trangThai] || 'bg-slate-100 text-slate-700'}`}>
                        {quoteInfo.trangThai}
                      </span>
                      <span className="text-slate-500">{quoteInfo.bienSo} ({quoteInfo.tenLoaiXe})</span>
                    </div>
                  )}
                  {cardErr && <div className="text-xs text-red-600">{cardErr}</div>}
                  <div className="flex flex-wrap gap-2">
                    {user?.maNhom === 1 && quoteInfo && postInfo?.trangThai === 'Đã duyệt' && quoteInfo.trangThai === 'Còn hiệu lực' && (
                      quoteInfo.taiXeDangBan ? (
                        <span className="px-3 py-1.5 bg-amber-100 text-amber-800 rounded-lg text-xs font-semibold">
                          Tài xế đang bận chuyến khác
                        </span>
                      ) : (
                        <button
                          type="button"
                          onClick={() => setOpenChoose(true)}
                          disabled={choosing}
                          className="px-3 py-1.5 bg-brand hover:bg-brand-dark text-white rounded-lg text-xs font-semibold disabled:opacity-50"
                        >
                          {choosing ? 'Đang chốt...' : 'Chốt tài xế này'}
                        </button>
                      )
                    )}
                    {postInfo?.trangThai === 'Đã duyệt' && quoteInfo?.trangThai === 'Còn hiệu lực' && (
                      <button
                        type="button"
                        onClick={() => {
                          setOpenOffer((v) => !v);
                          setOfferErr('');
                          setOfferForm({ giaMoi: '', ghiChu: '' });
                        }}
                        className="px-3 py-1.5 bg-amber-500 hover:bg-amber-600 text-white rounded-lg text-xs font-semibold"
                      >
                        {openOffer ? 'Đóng điều chỉnh giá' : 'Điều chỉnh giá'}
                      </button>
                    )}
                    <Link to={`/quotes?maBD=${active.maBD}`} className="px-3 py-1.5 bg-white border border-slate-200 text-slate-700 rounded-lg text-xs font-semibold">
                      Xem báo giá đơn
                    </Link>
                    {maChuyen && (
                      <Link to={`/trips?maChuyen=${maChuyen}`} className="px-3 py-1.5 bg-brand-soft text-brand-dark rounded-lg text-xs font-semibold">
                        Theo dõi chuyến
                      </Link>
                    )}
                  </div>
                  {openOffer && postInfo?.trangThai === 'Đã duyệt' && quoteInfo?.trangThai === 'Còn hiệu lực' && (
                    <form onSubmit={handlePropose} className="rounded-xl border border-amber-300 bg-amber-50 p-3 space-y-2">
                      <div className="text-xs text-slate-700">
                        Giá hiện tại: <b>{formatVND(quoteInfo.giaBao)}</b>
                        {postInfo?.giaMin && postInfo?.giaMax ? (
                          <> • Khung hợp lệ: <b>{formatVND(postInfo.giaMin)} – {formatVND(postInfo.giaMax)}</b></>
                        ) : null}
                      </div>
                      {offerErr && <div className="text-xs text-red-600">{offerErr}</div>}
                      <input
                        required
                        type="number"
                        min="1000"
                        step="1000"
                        placeholder="Giá đề xuất mới (đ)"
                        value={offerForm.giaMoi}
                        onChange={(e) => setOfferForm({ ...offerForm, giaMoi: e.target.value })}
                        className="w-full border rounded-lg px-3 py-2 text-sm bg-white"
                      />
                      <input
                        placeholder="Ghi chú lý do (VD: Hỗ trợ thêm phí bốc xếp lên lầu 2)"
                        value={offerForm.ghiChu}
                        onChange={(e) => setOfferForm({ ...offerForm, ghiChu: e.target.value })}
                        className="w-full border rounded-lg px-3 py-2 text-sm bg-white"
                      />
                      <div className="flex gap-2">
                        <button type="button" onClick={() => setOpenOffer(false)} className="px-3 py-1.5 border rounded-lg text-xs font-semibold bg-white">
                          Hủy
                        </button>
                        <button type="submit" disabled={sendingOffer} className="px-3 py-1.5 bg-brand hover:bg-brand-dark text-white rounded-lg text-xs font-semibold disabled:opacity-50">
                          {sendingOffer ? 'Đang gửi...' : 'Gửi đề xuất vào chat'}
                        </button>
                      </div>
                    </form>
                  )}
                </div>
              )}
            </div>
          )}

          <div className="flex-1 p-4 overflow-y-auto space-y-2">
            {messages.map((m) => {
              const isMe = m.maNguoiGui === user?.maTK;
              if (m.loaiTinNhan === 'PRICE_OFFER') {
                const canRespond = m.trangThaiDeXuat === 'Đang chờ' && m.maNguoiNhan === user?.maTK;
                return (
                  <div key={m.maTN} className={`flex ${isMe ? 'justify-end' : 'justify-start'}`}>
                    <div className="max-w-xs w-full px-3 py-2.5 rounded-xl text-sm bg-amber-50 border border-amber-300 text-slate-800 space-y-1.5">
                      <div className="flex items-center justify-between gap-2">
                        <span className="text-[11px] font-semibold uppercase tracking-wide text-amber-700">
                          Đề xuất điều chỉnh giá
                        </span>
                        <span className={`text-[10px] px-2 py-0.5 rounded-full font-semibold ${OFFER_STATUS_STYLE[m.trangThaiDeXuat] || 'bg-slate-100 text-slate-600'}`}>
                          {m.trangThaiDeXuat}
                        </span>
                      </div>
                      <div className="text-lg font-bold text-brand-dark">{formatVND(m.giaDeXuat)}</div>
                      <div className="text-xs text-slate-600 break-words">{m.noiDung}</div>
                      <div className="text-[11px] text-slate-400">
                        {m.tenNguoiGui} • {formatDateTime(m.thoiGian)}
                      </div>
                      {canRespond && (
                        <div className="flex gap-2 pt-1">
                          <button
                            type="button"
                            disabled={respondingId === m.maTN}
                            onClick={() => handleRespondOffer(m, 'ACCEPT')}
                            className="flex-1 px-2.5 py-1.5 bg-emerald-600 hover:bg-emerald-700 text-white rounded-lg text-xs font-semibold disabled:opacity-50"
                          >
                            {respondingId === m.maTN ? 'Đang xử lý...' : 'Chấp nhận giá này'}
                          </button>
                          <button
                            type="button"
                            disabled={respondingId === m.maTN}
                            onClick={() => handleRespondOffer(m, 'REJECT')}
                            className="flex-1 px-2.5 py-1.5 bg-red-100 hover:bg-red-200 text-red-700 rounded-lg text-xs font-semibold disabled:opacity-50"
                          >
                            Từ chối
                          </button>
                        </div>
                      )}
                    </div>
                  </div>
                );
              }
              if (m.loaiTinNhan === 'PRICE_ACCEPTED' || m.loaiTinNhan === 'PRICE_REJECTED') {
                return (
                  <div key={m.maTN} className="flex justify-center">
                    <div
                      className={`max-w-md px-3 py-2 rounded-xl text-xs text-center ${
                        m.loaiTinNhan === 'PRICE_ACCEPTED'
                          ? 'bg-emerald-50 border border-emerald-200 text-emerald-800'
                          : 'bg-red-50 border border-red-200 text-red-700'
                      }`}
                    >
                      {m.noiDung}
                    </div>
                  </div>
                );
              }
              return (
                <div key={m.maTN} className={`flex ${isMe ? 'justify-end' : 'justify-start'}`}>
                  <div className={`max-w-xs px-3 py-2 rounded-xl text-sm ${isMe ? 'bg-brand text-white' : 'bg-slate-100 text-slate-800'}`}>
                    {m.noiDung}
                  </div>
                </div>
              );
            })}
            {active && messages.length === 0 && (
              <div className="text-center text-sm text-slate-400 pt-6">Chưa có tin nhắn. Hãy gửi lời chào để thương lượng.</div>
            )}
          </div>
          <form onSubmit={handleSend} className="p-3 border-t flex gap-2">
            <input
              value={text}
              onChange={(e) => setText(e.target.value)}
              aria-label="Nội dung tin nhắn"
              placeholder="Nhập tin nhắn thương lượng..."
              className="flex-1 border rounded-lg px-3 py-2 text-sm"
            />
            <button className="px-4 py-2 bg-brand text-white rounded-lg text-sm font-semibold">Gửi</button>
          </form>
        </div>
      </div>

      <ConfirmModal
        open={openChoose}
        title="Chốt tài xế này?"
        description={
          quoteInfo
            ? `Chốt ${quoteInfo.tenTaiXe} với giá ${Number(quoteInfo.giaBao).toLocaleString()} đ? Các báo giá khác sẽ không còn hiệu lực.`
            : ''
        }
        confirmLabel="Chốt tài xế"
        loading={choosing}
        onConfirm={handleChoose}
        onCancel={() => setOpenChoose(false)}
      />
    </div>
  );
}
