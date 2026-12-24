import { useEffect, useRef, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { Bell } from 'lucide-react';
import { thongBaoApi } from '../api/thongBaoApi';
import { useAuth } from '../context/AuthContext';

// Trang đích theo loại sự kiện của thông báo.
const ROUTES = {
  HO_SO_TAI_XE_CHO_DUYET: '/admin/moderation',
  DUYET_TAI_XE: '/driver/profile',
  TU_CHOI_TAI_XE: '/driver/profile',
  DUYET_BAI_DANG: '/customer/my-posts',
  BAO_GIA_MOI: '/customer/my-posts',
  TIN_NHAN_MOI: '/chat',
  CHON_TAI_XE: '/trips',
  CAP_NHAT_CHUYEN: '/trips',
  HOAN_THANH_CHUYEN: '/trips',
  HUY_CHUYEN: '/trips',
  KHIEU_NAI: '/disputes',
  KHIEU_NAI_MOI: '/disputes',
  XU_LY_KHIEU_NAI: '/disputes',
  KET_QUA_KHIEU_NAI: '/disputes',
  DUYET_GIAY_TO: '/driver/profile',
  TU_CHOI_GIAY_TO: '/driver/profile',
  GOI_Y_TANG_GIA: '/customer/my-posts',
  TU_HUY_BAI_DANG: '/customer/my-posts',
  TU_CHOI_BAI_DANG: '/customer/my-posts',
  GO_BAI_VI_PHAM: '/customer/my-posts',
  TANG_GIA_BAI_DANG: '/driver/feed',
  DE_XUAT_DIEU_CHINH_GIA: '/chat',
  CHAP_NHAN_DIEU_CHINH_GIA: '/chat',
  TU_CHOI_DIEU_CHINH_GIA: '/chat',
  BAO_GIA_HET_HAN: '/quotes',
};

export default function NotificationBell() {
  const { user } = useAuth();
  const navigate = useNavigate();
  const [unread, setUnread] = useState(0);
  const [open, setOpen] = useState(false);
  const [items, setItems] = useState([]);
  const boxRef = useRef(null);

  const fetchUnread = async () => {
    try {
      const res = await thongBaoApi.getUnreadCount();
      setUnread(res.unreadCount || 0);
    } catch {
      // ignore
    }
  };

  useEffect(() => {
    fetchUnread();
    const timer = setInterval(fetchUnread, 5000);
    return () => clearInterval(timer);
  }, []);

  // Đóng dropdown khi bấm ra ngoài hoặc nhấn Esc.
  useEffect(() => {
    if (!open) return undefined;
    const onMouseDown = (e) => {
      if (boxRef.current && !boxRef.current.contains(e.target)) setOpen(false);
    };
    const onKey = (e) => {
      if (e.key === 'Escape') setOpen(false);
    };
    document.addEventListener('mousedown', onMouseDown);
    document.addEventListener('keydown', onKey);
    return () => {
      document.removeEventListener('mousedown', onMouseDown);
      document.removeEventListener('keydown', onKey);
    };
  }, [open]);

  const toggleOpen = async () => {
    const next = !open;
    setOpen(next);
    if (next) {
      try {
        const list = await thongBaoApi.getNotifications();
        setItems(list || []);
      } catch {
        // ignore
      }
    }
  };

  const targetOf = (tb) => {
    if (
      tb.loaiSuKien === 'THANH_TOAN' ||
      tb.loaiSuKien === 'GIAI_NGAN' ||
      tb.loaiSuKien === 'GIAI_NGAN_VI' ||
      tb.loaiSuKien === 'PHI_HUY' ||
      tb.loaiSuKien === 'TRUY_THU_VI' ||
      tb.loaiSuKien === 'PHAT_GIAO_TRE' ||
      tb.loaiSuKien === 'HOAN_TIEN_GIAO_TRE' ||
      tb.loaiSuKien === 'RUT_TIEN'
    ) {
      return user?.maNhom === 2 ? '/driver/wallet' : '/customer/escrow';
    }
    return ROUTES[tb.loaiSuKien] || null;
  };

  const handleRead = async (tb) => {
    if (!tb.daDoc) {
      try {
        await thongBaoApi.markAsRead(tb.maTB);
        setItems((prev) => prev.map((x) => (x.maTB === tb.maTB ? { ...x, daDoc: true } : x)));
        setUnread((c) => Math.max(0, c - 1));
      } catch {
        // ignore
      }
    }
    setOpen(false);
    const target = targetOf(tb);
    if (target) navigate(target);
  };

  const handleReadAll = async () => {
    await thongBaoApi.markAllAsRead();
    setItems((prev) => prev.map((x) => ({ ...x, daDoc: true })));
    setUnread(0);
  };

  return (
    <div className="relative" ref={boxRef}>
      <button
        onClick={toggleOpen}
        className="relative p-2 text-slate-600 hover:bg-slate-100 rounded-full"
        title="Thông báo"
        aria-label={unread > 0 ? `Thông báo, ${unread} chưa đọc` : 'Thông báo'}
        aria-expanded={open}
      >
        <Bell className="w-5 h-5" />
        {unread > 0 && (
          <span className="absolute -top-0.5 -right-0.5 bg-red-600 text-white text-[10px] font-bold px-1.5 py-0.5 rounded-full">
            {unread > 99 ? '99+' : unread}
          </span>
        )}
      </button>

      {open && (
        <div className="absolute right-0 mt-2 w-80 bg-white rounded-xl shadow-xl border border-slate-200 z-50 overflow-hidden">
          <div className="px-4 py-2.5 border-b border-slate-200 flex items-center justify-between">
            <span className="font-semibold text-sm text-slate-800">Thông báo</span>
            <button onClick={handleReadAll} className="text-xs text-brand hover:underline">
              Đọc tất cả
            </button>
          </div>
          <div className="max-h-80 overflow-y-auto divide-y divide-slate-100">
            {items.length === 0 ? (
              <div className="p-4 text-center text-sm text-slate-400">Chưa có thông báo nào</div>
            ) : (
              items.map((tb) => (
                <button
                  key={tb.maTB}
                  onClick={() => handleRead(tb)}
                  className={`w-full text-left px-4 py-3 text-sm hover:bg-slate-50 ${
                    tb.daDoc ? 'text-slate-500' : 'bg-brand-soft/60 text-slate-800 font-medium'
                  }`}
                >
                  <div>{tb.noiDung}</div>
                  <div className="text-[11px] text-slate-400 mt-1">{tb.loaiSuKien}</div>
                </button>
              ))
            )}
          </div>
        </div>
      )}
    </div>
  );
}
