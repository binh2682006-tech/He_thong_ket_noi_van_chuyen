import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { banTinApi } from '../../api/banTinApi';

const formatWeight = (kg) => (Number(kg) >= 1000 ? `${(Number(kg) / 1000).toFixed(2)} Tấn` : `${kg} kg`);

export default function DriverFeedPage() {
  const [items, setItems] = useState([]);
  const [khuVuc, setKhuVuc] = useState('');
  const [giaoNhanh, setGiaoNhanh] = useState(false);
  const [err, setErr] = useState('');

  const loadFeed = async () => {
    setErr('');
    try {
      const params = {};
      if (khuVuc.trim()) params.khuVuc = khuVuc.trim();
      if (giaoNhanh) params.giaoNhanh = true;
      const res = await banTinApi.getFeed(params);
      setItems(res || []);
    } catch (error) {
      setErr(error.response?.data?.message || 'Không tải được bản tin đơn hàng');
    }
  };

  useEffect(() => {
    loadFeed();
  }, [giaoNhanh]);

  return (
    <div className="space-y-5">
      <h1 className="text-2xl font-bold text-slate-800">Bản tin Đơn hàng phù hợp tải trọng (MH07)</h1>

      <div className="flex flex-wrap gap-3 bg-white p-4 rounded-xl border border-slate-200 items-center">
        <input
          placeholder="Lọc theo khu vực (Quận 1, Quận 7...)"
          value={khuVuc}
          onChange={(e) => setKhuVuc(e.target.value)}
          className="border rounded-lg px-3 py-2 text-sm flex-1 min-w-[200px]"
        />
        <label className="flex items-center gap-2 text-sm">
          <input type="checkbox" checked={giaoNhanh} onChange={(e) => setGiaoNhanh(e.target.checked)} />
          Chỉ đơn Giao nhanh
        </label>
        <button onClick={loadFeed} className="px-4 py-2 bg-blue-600 text-white rounded-lg text-sm font-semibold">
          Tìm kiếm
        </button>
      </div>

      {err && (
        <div className="p-4 bg-amber-50 border border-amber-200 rounded-xl text-sm text-amber-800">
          {err}{' '}
          <Link to="/driver/profile" className="underline font-semibold">
            Cập nhật hồ sơ tài xế (MH04)
          </Link>
        </div>
      )}

      <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
        {items.map((p) => (
          <div key={p.maBD} className="bg-white rounded-xl border border-slate-200 p-4 space-y-2 shadow-sm">
            <div className="flex justify-between items-start gap-2">
              <div className="font-bold text-slate-800">#{p.maBD} — {p.tieuDe}</div>
              {p.giaoNhanh && <span className="text-xs bg-amber-100 text-amber-800 px-2 py-0.5 rounded-full">Giao nhanh</span>}
            </div>
            <div className="text-sm text-slate-600">{p.diemLay} → {p.diemGiao}</div>
            <div className="text-xs text-slate-500">
              Khối lượng: <b>{formatWeight(p.khoiLuongKg)}</b> • Loại xe: <b>{p.tenLoaiXe}</b> • Giá mong muốn:{' '}
              <b>{p.giaMongMuon ? `${Number(p.giaMongMuon).toLocaleString()} đ` : 'Thương lượng'}</b>
            </div>
            <div className="pt-2 flex gap-2">
              <Link
                to={`/quotes?maBD=${p.maBD}`}
                className="px-3 py-1.5 bg-blue-600 text-white rounded-lg text-xs font-semibold hover:bg-blue-700"
              >
                Gửi báo giá / Nhận đơn ngay
              </Link>
            </div>
          </div>
        ))}
        {!err && items.length === 0 && (
          <div className="col-span-full text-center py-10 text-slate-400 bg-white rounded-xl border">
            Hiện chưa có đơn hàng phù hợp với tải trọng xe của bạn.
          </div>
        )}
      </div>
    </div>
  );
}
