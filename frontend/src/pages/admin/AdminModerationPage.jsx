import { useEffect, useState } from 'react';
import { adminApi } from '../../api/adminApi';
import ConfirmModal from '../../components/UI/ConfirmModal';

export default function AdminModerationPage() {
  const [tab, setTab] = useState('drivers');
  const [drivers, setDrivers] = useState([]);
  const [posts, setPosts] = useState([]);
  const [msg, setMsg] = useState('');
  const [err, setErr] = useState('');
  const [rejecting, setRejecting] = useState(null);
  const [lyDo, setLyDo] = useState('');
  const [lyDoErr, setLyDoErr] = useState('');
  const [search, setSearch] = useState('');
  const [pendingApprove, setPendingApprove] = useState(null);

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

  const approve = (type, id) => {
    if (type === 'driver') reviewDriver(id, 'Đã duyệt');
    else reviewPost(id, 'Đã duyệt');
  };

  const openReject = (type, id) => {
    setRejecting({ type, id });
    setLyDo('');
    setLyDoErr('');
  };

  const confirmReject = () => {
    if (lyDo.trim().length < 5) {
      setLyDoErr('Lý do từ chối phải có ít nhất 5 ký tự');
      return;
    }
    if (rejecting.type === 'driver') reviewDriver(rejecting.id, 'Từ chối');
    else reviewPost(rejecting.id, 'Từ chối');
    setRejecting(null);
  };

  const kw = search.trim().toLowerCase();
  const filteredDrivers = drivers.filter(
    (d) => !kw || (d.hoTen || '').toLowerCase().includes(kw) || (d.sdt || '').includes(kw)
  );
  const filteredPosts = posts.filter(
    (p) => !kw || (p.tieuDe || '').toLowerCase().includes(kw) || (p.diemLay || '').toLowerCase().includes(kw)
  );

  return (
    <div className="space-y-5">
      <h1 className="text-2xl font-bold text-slate-800">Kiểm duyệt Tài xế & Bài đăng</h1>
      {msg && <div className="p-3 bg-green-50 text-green-700 rounded-lg text-sm">{msg}</div>}
      {err && <div className="p-3 bg-red-50 text-red-700 rounded-lg text-sm">{err}</div>}

      <div className="flex gap-2">
        <button onClick={() => setTab('drivers')} className={`px-4 py-2 rounded-lg text-sm font-semibold ${tab === 'drivers' ? 'bg-brand text-white' : 'bg-white border'}`}>
          Hồ sơ tài xế ({drivers.length})
        </button>
        <button onClick={() => setTab('posts')} className={`px-4 py-2 rounded-lg text-sm font-semibold ${tab === 'posts' ? 'bg-brand text-white' : 'bg-white border'}`}>
          Bài đăng chờ duyệt ({posts.length})
        </button>
      </div>

      <div className="flex flex-wrap gap-2 items-center">
        <input
          aria-label="Tìm theo tên tài xế, số điện thoại hoặc tiêu đề bài đăng"
          placeholder="Tìm theo tên tài xế / SĐT / tiêu đề bài đăng"
          value={search}
          onChange={(e) => setSearch(e.target.value)}
          className="border rounded-lg px-3 py-2 text-sm bg-white w-full max-w-lg"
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
              {filteredDrivers.map((d) => (
                <tr key={d.maTX} className="border-t">
                  <td className="p-3">#{d.maTX}</td>
                  <td className="p-3 font-medium">{d.hoTen} ({d.sdt})</td>
                  <td className="p-3">{d.cccd} / {d.soGPLX}</td>
                  <td className="p-3">{d.maHang}</td>
                  <td className="p-3 flex gap-2">
                    <button
                      onClick={() => setPendingApprove({ type: 'driver', id: d.maTX, name: d.hoTen })}
                      className="px-3 py-1 bg-emerald-600 text-white rounded text-xs"
                    >
                      Duyệt
                    </button>
                    <button onClick={() => openReject('driver', d.maTX)} className="px-3 py-1 bg-red-600 text-white rounded text-xs">Từ chối</button>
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
              {filteredPosts.map((p) => (
                <tr key={p.maBD} className="border-t">
                  <td className="p-3">#{p.maBD}</td>
                  <td className="p-3 font-medium">{p.tieuDe}</td>
                  <td className="p-3">{p.diemLay} → {p.diemGiao}</td>
                  <td className="p-3">{p.khoiLuongKg} kg</td>
                  <td className="p-3 flex gap-2">
                    <button
                      onClick={() => setPendingApprove({ type: 'post', id: p.maBD, name: p.tieuDe })}
                      className="px-3 py-1 bg-emerald-600 text-white rounded text-xs"
                    >
                      Duyệt
                    </button>
                    <button onClick={() => openReject('post', p.maBD)} className="px-3 py-1 bg-red-600 text-white rounded text-xs">Từ chối</button>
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

      {rejecting && (
        <div className="fixed inset-0 z-50 bg-black/40 flex items-center justify-center p-4" onClick={() => setRejecting(null)}>
          <div onClick={(e) => e.stopPropagation()} className="w-full max-w-sm bg-white rounded-2xl p-5 space-y-3">
            <div className="font-bold text-slate-900">
              Từ chối {rejecting.type === 'driver' ? 'hồ sơ tài xế' : 'bài đăng'} #{rejecting.id}
            </div>
            <textarea
              rows={3}
              value={lyDo}
              onChange={(e) => setLyDo(e.target.value)}
              placeholder="Nhập lý do từ chối (tối thiểu 5 ký tự)"
              className={`w-full border rounded-lg px-3 py-2 text-sm ${lyDoErr ? 'border-red-400 bg-red-50' : ''}`}
            />
            {lyDoErr && <p className="text-xs text-red-600">{lyDoErr}</p>}
            <div className="flex gap-2 pt-1">
              <button onClick={() => setRejecting(null)} className="flex-1 py-2 border rounded-lg text-sm font-semibold">
                Hủy
              </button>
              <button onClick={confirmReject} className="flex-1 py-2 bg-red-600 text-white rounded-lg text-sm font-semibold">
                Xác nhận từ chối
              </button>
            </div>
          </div>
        </div>
      )}

      <ConfirmModal
        open={!!pendingApprove}
        title="Duyệt mục này?"
        description={
          pendingApprove
            ? `${pendingApprove.type === 'driver' ? 'Hồ sơ tài xế' : 'Bài đăng'}: ${pendingApprove.name || `#${pendingApprove.id}`}`
            : ''
        }
        confirmLabel="Duyệt"
        onConfirm={() => {
          const item = pendingApprove;
          setPendingApprove(null);
          if (item) approve(item.type, item.id);
        }}
        onCancel={() => setPendingApprove(null)}
      />
    </div>
  );
}
