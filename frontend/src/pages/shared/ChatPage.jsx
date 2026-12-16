import { useEffect, useState } from 'react';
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

  const activeConv = active
    ? conversations.find((c) => c.maBD === active.maBD && c.doiTacId === active.doiTacId)
    : null;

  useEffect(() => {
    tinNhanApi.getConversations().then((list) => setConversations(list || [])).catch(() => {});
  }, []);

  useEffect(() => {
    if (!active) return;
    const load = () => {
      tinNhanApi
        .getMessages(active)
        .then((res) => {
          setMessages(res || []);
          setConversations((prev) =>
            prev.map((c) =>
              c.maBD === active.maBD && c.doiTacId === active.doiTacId && (c.maBG || null) === (active.maBG || null)
                ? { ...c, soChuaDoc: 0 }
                : c
            )
          );
          window.dispatchEvent(new Event('chat-unread-changed'));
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
    const [updated, convs] = await Promise.all([
      tinNhanApi.getMessages(active),
      tinNhanApi.getConversations(),
    ]);
    setMessages(updated || []);
    setConversations(convs || []);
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
                    <Link to={`/quotes?maBD=${active.maBD}`} className="px-3 py-1.5 bg-white border border-slate-200 text-slate-700 rounded-lg text-xs font-semibold">
                      Xem báo giá đơn
                    </Link>
                    {maChuyen && (
                      <Link to={`/trips?maChuyen=${maChuyen}`} className="px-3 py-1.5 bg-brand-soft text-brand-dark rounded-lg text-xs font-semibold">
                        Theo dõi chuyến
                      </Link>
                    )}
                  </div>
                </div>
              )}
            </div>
          )}

          <div className="flex-1 p-4 overflow-y-auto space-y-2">
            {messages.map((m) => {
              const isMe = m.maNguoiGui === user?.maTK;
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
