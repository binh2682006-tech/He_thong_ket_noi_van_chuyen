import { useEffect, useState } from 'react';
import { Link, useNavigate, useSearchParams } from 'react-router-dom';
import { baiDangApi } from '../../api/baiDangApi';
import { baoGiaApi } from '../../api/baoGiaApi';
import { taiXeApi } from '../../api/taiXeApi';
import { useAuth } from '../../context/AuthContext';

export default function QuoteComparePage() {
  const { user } = useAuth();
  const [params] = useSearchParams();
  const navigate = useNavigate();
  const maBD = params.get('maBD');
  const [post, setPost] = useState(null);
  const [quotes, setQuotes] = useState([]);
  const [myVehicles, setMyVehicles] = useState([]);
  const [form, setForm] = useState({ bienSo: '', giaBao: '', tgLayDuKien: '', tgGiaoDuKien: '', ghiChu: '' });
  const [msg, setMsg] = useState('');
  const [err, setErr] = useState('');

  const loadAll = async () => {
    if (!maBD) return;
    const [p, qs] = await Promise.all([baiDangApi.getPostDetail(maBD), baoGiaApi.listByPost(maBD)]);
    setPost(p);
    setQuotes(qs || []);
    if (user?.maNhom === 2) {
      const xes = await taiXeApi.getXeList();
      setMyVehicles(xes || []);
      if (xes?.length && !form.bienSo) setForm((f) => ({ ...f, bienSo: xes[0].bienSo }));
    }
  };

  useEffect(() => {
    loadAll().catch(() => {});
  }, [maBD]);

  const handleQuote = async (e) => {
    e.preventDefault();
    setErr('');
    setMsg('');
    try {
      await baoGiaApi.createQuote({
        maBD: Number(maBD),
        bienSo: form.bienSo,
        giaBao: Number(form.giaBao),
        tgLayDuKien: form.tgLayDuKien,
        tgGiaoDuKien: form.tgGiaoDuKien,
        ghiChu: form.ghiChu,
      });
      setMsg('Gửi báo giá thành công!');
      await loadAll();
    } catch (error) {
      setErr(error.response?.data?.message || 'Lỗi gửi báo giá');
    }
  };

  const handleQuickAccept = async () => {
    setErr('');
    try {
      await baoGiaApi.quickAccept({ maBD: Number(maBD), bienSo: form.bienSo });
      setMsg('Nhận đơn nhanh thành công!');
      await loadAll();
    } catch (error) {
      setErr(error.response?.data?.message || 'Không nhận đơn nhanh được');
    }
  };

  const handleChoose = async (maBG) => {
    setErr('');
    try {
      const res = await baoGiaApi.chooseDriver(maBG);
      navigate(`/customer/escrow?maChuyen=${res.maChuyen}`);
    } catch (error) {
      setErr(error.response?.data?.message || 'Lỗi chọn tài xế');
    }
  };

  return (
    <div className="space-y-5">
      <h1 className="text-2xl font-bold text-slate-800">Báo giá & Chọn tài xế (MH08)</h1>
      {msg && <div className="p-3 bg-green-50 text-green-700 rounded-lg text-sm">{msg}</div>}
      {err && <div className="p-3 bg-red-50 text-red-700 rounded-lg text-sm">{err}</div>}

      {post && (
        <div className="bg-white p-4 rounded-xl border border-slate-200 text-sm space-y-1">
          <div className="font-bold text-base">#{post.maBD} — {post.tieuDe}</div>
          <div>{post.diemLay} → {post.diemGiao} • {post.khoiLuongKg} kg • Trạng thái: <b>{post.trangThai}</b></div>
        </div>
      )}

      {user?.maNhom === 2 && post?.trangThai === 'Đã duyệt' && (
        <form onSubmit={handleQuote} className="bg-white p-5 rounded-xl border border-slate-200 grid grid-cols-1 md:grid-cols-3 gap-3">
          <select value={form.bienSo} onChange={(e) => setForm({ ...form, bienSo: e.target.value })} className="border rounded-lg px-3 py-2 text-sm">
            {myVehicles.map((x) => (
              <option key={x.bienSo} value={x.bienSo}>{x.bienSo} ({x.tenLoaiXe} - {x.taiTrongKg}kg)</option>
            ))}
          </select>
          <input required type="number" placeholder="Giá báo (đ)" value={form.giaBao} onChange={(e) => setForm({ ...form, giaBao: e.target.value })} className="border rounded-lg px-3 py-2 text-sm" />
          <input placeholder="Ghi chú" value={form.ghiChu} onChange={(e) => setForm({ ...form, ghiChu: e.target.value })} className="border rounded-lg px-3 py-2 text-sm" />
          <input required type="datetime-local" value={form.tgLayDuKien} onChange={(e) => setForm({ ...form, tgLayDuKien: e.target.value })} className="border rounded-lg px-3 py-2 text-sm" />
          <input required type="datetime-local" value={form.tgGiaoDuKien} onChange={(e) => setForm({ ...form, tgGiaoDuKien: e.target.value })} className="border rounded-lg px-3 py-2 text-sm" />
          <div className="flex gap-2">
            <button className="flex-1 py-2 bg-blue-600 text-white rounded-lg text-sm font-semibold">Gửi báo giá</button>
            {post.giaMongMuon && (
              <button type="button" onClick={handleQuickAccept} className="px-3 py-2 bg-emerald-600 text-white rounded-lg text-sm font-semibold">
                Nhận ngay
              </button>
            )}
          </div>
        </form>
      )}

      <div className="bg-white rounded-xl border border-slate-200 overflow-x-auto">
        <table className="w-full text-sm">
          <thead>
            <tr className="bg-slate-100 text-left">
              <th className="p-3">Tài xế</th>
              <th className="p-3">Xe</th>
              <th className="p-3">Giá báo</th>
              <th className="p-3">Trạng thái</th>
              <th className="p-3">Thao tác</th>
            </tr>
          </thead>
          <tbody>
            {quotes.map((q) => (
              <tr key={q.maBG} className="border-t">
                <td className="p-3 font-medium">{q.tenTaiXe} ({q.sdtTaiXe})</td>
                <td className="p-3">{q.bienSo} ({q.tenLoaiXe})</td>
                <td className="p-3 font-bold text-blue-700">{Number(q.giaBao).toLocaleString()} đ</td>
                <td className="p-3">{q.trangThai}</td>
                <td className="p-3 flex gap-2">
                  {user?.maNhom === 1 && q.trangThai === 'Còn hiệu lực' && (
                    <>
                      <Link
                        to={`/chat?maBD=${post.maBD}&maBG=${q.maBG}&doiTacId=${q.maTX}`}
                        className="px-3 py-1 bg-slate-100 text-slate-700 rounded text-xs font-medium"
                      >
                        Chat 1-1
                      </Link>
                      <button onClick={() => handleChoose(q.maBG)} className="px-3 py-1 bg-emerald-600 text-white rounded text-xs font-semibold">
                        Chọn tài xế
                      </button>
                    </>
                  )}
                  {user?.maNhom === 2 && q.maTX === user.maTK && q.trangThai === 'Còn hiệu lực' && (
                    <button onClick={() => baoGiaApi.withdrawQuote(q.maBG).then(loadAll)} className="px-3 py-1 bg-red-50 text-red-600 rounded text-xs">
                      Rút lại
                    </button>
                  )}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
}
