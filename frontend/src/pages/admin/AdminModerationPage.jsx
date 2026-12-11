import { useEffect, useState } from 'react';
import { adminApi } from '../../api/adminApi';

export default function AdminModerationPage() {
  const [tab, setTab] = useState('drivers');
  const [drivers, setDrivers] = useState([]);
  const [posts, setPosts] = useState([]);
  const [lyDo, setLyDo] = useState('');
  const [msg, setMsg] = useState('');
  const [err, setErr] = useState('');

  const loadData = async () => {
    try {
      const d = await adminApi.getDriversByStatus('Chờ duyệt');
      setDrivers(d || []);
    } catch {
      // ignore
    }
    try {
      const p = await adminApi.getPostsByStatus('Chờ duyệt');
      setPosts(p || []);
    } catch {
      // ignore
    }
  };

  useEffect(() => {
    loadData();
  }, []);

  const reviewDriver = async (maTX, ketQua) => {
    setErr('');
    setMsg('');
    try {
      await adminApi.reviewDriver(maTX, { ketQua, lyDoTuChoi: lyDo });
      setLyDo('');
      setMsg(`Đã ${ketQua.toLowerCase()} hồ sơ tài xế #${maTX}`);
      loadData();
    } catch (error) {
      setErr(error.response?.data?.message || 'Lỗi duyệt tài xế');
    }
  };

  const reviewPost = async (maBD, ketQua) => {
    setErr('');
    setMsg('');
    try {
      await adminApi.reviewPost(maBD, { ketQua, lyDoTuChoi: lyDo });
      setLyDo('');
      setMsg(`Đã ${ketQua.toLowerCase()} bài đăng #${maBD}`);
      loadData();
    } catch (error) {
      setErr(error.response?.data?.message || 'Lỗi duyệt bài đăng');
    }
  };

  return (
    <div className="space-y-5">
      <h1 className="text-2xl font-bold text-slate-800">Kiểm duyệt Tài xế & Bài đăng (MH06)</h1>
      {msg && <div className="p-3 bg-green-50 text-green-700 rounded-lg text-sm">{msg}</div>}
      {err && <div className="p-3 bg-red-50 text-red-700 rounded-lg text-sm">{err}</div>}

      <div className="flex gap-2">
        <button onClick={() => setTab('drivers')} className={`px-4 py-2 rounded-lg text-sm font-semibold ${tab === 'drivers' ? 'bg-blue-600 text-white' : 'bg-white border'}`}>
          Hồ sơ tài xế ({drivers.length})
        </button>
        <button onClick={() => setTab('posts')} className={`px-4 py-2 rounded-lg text-sm font-semibold ${tab === 'posts' ? 'bg-blue-600 text-white' : 'bg-white border'}`}>
          Bài đăng chờ duyệt ({posts.length})
        </button>
      </div>

      <div>
        <input
          placeholder="Lý do từ chối (nhập trước khi bấm Từ chối)..."
          value={lyDo}
          onChange={(e) => setLyDo(e.target.value)}
          className="w-full max-w-lg border rounded-lg px-3 py-2 text-sm bg-white"
        />
      </div>

      {tab === 'drivers' ? (
        <div className="bg-white rounded-xl border border-slate-200 overflow-x-auto">
          <table className="w-full text-sm">
            <thead>
              <tr className="bg-slate-100 text-left">
                <th className="p-3">Mã TX</th>
                <th className="p-3">Họ tên</th>
                <th className="p-3">CCCD / GPLX</th>
                <th className="p-3">Hạng</th>
                <th className="p-3">Thao tác</th>
              </tr>
            </thead>
            <tbody>
              {drivers.map((d) => (
                <tr key={d.maTX} className="border-t">
                  <td className="p-3">#{d.maTX}</td>
                  <td className="p-3 font-medium">{d.hoTen} ({d.sdt})</td>
                  <td className="p-3">{d.cccd} / {d.soGPLX}</td>
                  <td className="p-3">{d.maHang}</td>
                  <td className="p-3 flex gap-2">
                    <button onClick={() => reviewDriver(d.maTX, 'Đã duyệt')} className="px-3 py-1 bg-emerald-600 text-white rounded text-xs">Duyệt</button>
                    <button onClick={() => reviewDriver(d.maTX, 'Từ chối')} className="px-3 py-1 bg-red-600 text-white rounded text-xs">Từ chối</button>
                  </td>
                </tr>
              ))}
              {drivers.length === 0 && (
                <tr><td colSpan={5} className="p-6 text-center text-slate-400">Không có hồ sơ chờ duyệt</td></tr>
              )}
            </tbody>
          </table>
        </div>
      ) : (
        <div className="bg-white rounded-xl border border-slate-200 overflow-x-auto">
          <table className="w-full text-sm">
            <thead>
              <tr className="bg-slate-100 text-left">
                <th className="p-3">Mã BD</th>
                <th className="p-3">Tiêu đề</th>
                <th className="p-3">Tuyến</th>
                <th className="p-3">Khối lượng</th>
                <th className="p-3">Thao tác</th>
              </tr>
            </thead>
            <tbody>
              {posts.map((p) => (
                <tr key={p.maBD} className="border-t">
                  <td className="p-3">#{p.maBD}</td>
                  <td className="p-3 font-medium">{p.tieuDe}</td>
                  <td className="p-3">{p.diemLay} → {p.diemGiao}</td>
                  <td className="p-3">{p.khoiLuongKg} kg</td>
                  <td className="p-3 flex gap-2">
                    <button onClick={() => reviewPost(p.maBD, 'Đã duyệt')} className="px-3 py-1 bg-emerald-600 text-white rounded text-xs">Duyệt</button>
                    <button onClick={() => reviewPost(p.maBD, 'Từ chối')} className="px-3 py-1 bg-red-600 text-white rounded text-xs">Từ chối</button>
                  </td>
                </tr>
              ))}
              {posts.length === 0 && (
                <tr><td colSpan={5} className="p-6 text-center text-slate-400">Không có bài đăng chờ duyệt</td></tr>
              )}
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
}
