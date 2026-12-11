import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { baiDangApi } from '../../api/baiDangApi';
import { profileApi } from '../../api/profileApi';
import RoutePickerMap from '../../components/Map/RoutePickerMap';

export default function CustomerPostsPage() {
  const [posts, setPosts] = useState([]);
  const [loaiHangs, setLoaiHangs] = useState([]);
  const [loaiXes, setLoaiXes] = useState([]);
  const [form, setForm] = useState({
    maLoaiHang: '',
    maLoaiXe: '',
    tieuDe: '',
    diemLay: '',
    diemGiao: '',
    toaDoLay: '10.7769,106.7009',
    toaDoGiao: '10.7327,106.7218',
    khoiLuongKg: '',
    kichThuoc: '',
    thoiGianLay: '',
    giaMongMuon: '',
    giaoNhanh: false,
    phiDichVuThem: 0,
    nguoiNhan: '',
    sdtNguoiNhan: '',
    ghiChu: '',
    danhSachAnh: [],
  });
  const [msg, setMsg] = useState('');
  const [err, setErr] = useState('');

  const loadAll = async () => {
    const [p, lh, lx] = await Promise.all([
      baiDangApi.getMyPosts(),
      baiDangApi.getLoaiHang(),
      baiDangApi.getLoaiXe(),
    ]);
    setPosts(p || []);
    setLoaiHangs(lh || []);
    setLoaiXes(lx || []);
    if (lh?.length && !form.maLoaiHang) setForm((f) => ({ ...f, maLoaiHang: lh[0].maLoaiHang }));
    if (lx?.length && !form.maLoaiXe) setForm((f) => ({ ...f, maLoaiXe: lx[0].maLoaiXe }));
  };

  useEffect(() => {
    loadAll().catch(() => {});
  }, []);

  const handleUploadImg = async (e) => {
    const file = e.target.files?.[0];
    if (!file) return;
    try {
      const res = await profileApi.uploadFile(file, 'posts');
      setForm((f) => ({ ...f, danhSachAnh: [...f.danhSachAnh, res.url] }));
    } catch (error) {
      setErr(error.response?.data?.message || 'Lỗi tải ảnh');
    }
  };

  const handleCreate = async (e) => {
    e.preventDefault();
    setErr('');
    setMsg('');
    try {
      await baiDangApi.createPost({
        ...form,
        maLoaiHang: Number(form.maLoaiHang),
        maLoaiXe: Number(form.maLoaiXe),
        khoiLuongKg: Number(form.khoiLuongKg),
        giaMongMuon: form.giaMongMuon ? Number(form.giaMongMuon) : null,
        phiDichVuThem: form.giaoNhanh ? Number(form.phiDichVuThem || 0) : 0,
      });
      setMsg('Tạo bài đăng thành công (đang chờ Admin duyệt).');
      await loadAll();
    } catch (error) {
      setErr(error.response?.data?.message || 'Không tạo được bài đăng');
    }
  };

  const handleCancel = async (maBD) => {
    try {
      await baiDangApi.cancelPost(maBD);
      await loadAll();
    } catch (error) {
      setErr(error.response?.data?.message || 'Không hủy được bài đăng');
    }
  };

  return (
    <div className="space-y-6">
      <h1 className="text-2xl font-bold text-slate-800">Bài đăng vận chuyển (MH05)</h1>
      {msg && <div className="p-3 bg-green-50 text-green-700 rounded-lg text-sm">{msg}</div>}
      {err && <div className="p-3 bg-red-50 text-red-700 rounded-lg text-sm">{err}</div>}

      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6 bg-white p-5 rounded-xl border border-slate-200">
        <form onSubmit={handleCreate} className="space-y-3">
          <h2 className="font-semibold text-lg">Tạo bài đăng mới</h2>
          <input required placeholder="Tiêu đề đơn hàng" value={form.tieuDe} onChange={(e) => setForm({ ...form, tieuDe: e.target.value })} className="w-full border rounded-lg px-3 py-2 text-sm" />
          <div className="grid grid-cols-2 gap-3">
            <select value={form.maLoaiHang} onChange={(e) => setForm({ ...form, maLoaiHang: e.target.value })} className="border rounded-lg px-3 py-2 text-sm">
              {loaiHangs.map((h) => (
                <option key={h.maLoaiHang} value={h.maLoaiHang}>{h.tenLoaiHang}</option>
              ))}
            </select>
            <select value={form.maLoaiXe} onChange={(e) => setForm({ ...form, maLoaiXe: e.target.value })} className="border rounded-lg px-3 py-2 text-sm">
              {loaiXes.map((x) => (
                <option key={x.maLoaiXe} value={x.maLoaiXe}>{x.tenLoaiXe}</option>
              ))}
            </select>
          </div>
          <div className="grid grid-cols-2 gap-3">
            <input required placeholder="Điểm lấy hàng" value={form.diemLay} onChange={(e) => setForm({ ...form, diemLay: e.target.value })} className="border rounded-lg px-3 py-2 text-sm" />
            <input required placeholder="Điểm giao hàng" value={form.diemGiao} onChange={(e) => setForm({ ...form, diemGiao: e.target.value })} className="border rounded-lg px-3 py-2 text-sm" />
          </div>
          <div className="grid grid-cols-3 gap-3">
            <input required type="number" placeholder="Khối lượng (kg)" value={form.khoiLuongKg} onChange={(e) => setForm({ ...form, khoiLuongKg: e.target.value })} className="border rounded-lg px-3 py-2 text-sm" />
            <input type="number" placeholder="Giá mong muốn (đ)" value={form.giaMongMuon} onChange={(e) => setForm({ ...form, giaMongMuon: e.target.value })} className="border rounded-lg px-3 py-2 text-sm" />
            <input required type="datetime-local" value={form.thoiGianLay} onChange={(e) => setForm({ ...form, thoiGianLay: e.target.value })} className="border rounded-lg px-3 py-2 text-sm" />
          </div>
          <div className="grid grid-cols-2 gap-3">
            <input required placeholder="Tên người nhận" value={form.nguoiNhan} onChange={(e) => setForm({ ...form, nguoiNhan: e.target.value })} className="border rounded-lg px-3 py-2 text-sm" />
            <input required placeholder="SĐT người nhận (10 số)" value={form.sdtNguoiNhan} onChange={(e) => setForm({ ...form, sdtNguoiNhan: e.target.value })} className="border rounded-lg px-3 py-2 text-sm" />
          </div>
          <div className="flex items-center gap-4 text-sm">
            <label className="flex items-center gap-2">
              <input type="checkbox" checked={form.giaoNhanh} onChange={(e) => setForm({ ...form, giaoNhanh: e.target.checked })} />
              Giao nhanh 1h
            </label>
            {form.giaoNhanh && (
              <input type="number" placeholder="Phí giao nhanh (đ)" value={form.phiDichVuThem} onChange={(e) => setForm({ ...form, phiDichVuThem: e.target.value })} className="border rounded-lg px-3 py-1 text-sm w-44" />
            )}
          </div>
          <div className="text-sm">
            <span className="mr-2 text-slate-600">Ảnh hàng hóa ({form.danhSachAnh.length}):</span>
            <input type="file" accept=".jpg,.jpeg,.png" onChange={handleUploadImg} />
          </div>
          <button className="w-full py-2.5 bg-blue-600 text-white rounded-xl font-semibold text-sm hover:bg-blue-700">
            Đăng bài vận chuyển
          </button>
        </form>

        <div>
          <h2 className="font-semibold text-lg mb-2">Chọn tọa độ tuyến đường (Leaflet)</h2>
          <RoutePickerMap
            toaDoLay={form.toaDoLay}
            toaDoGiao={form.toaDoGiao}
            onChange={({ toaDoLay, toaDoGiao }) => setForm((f) => ({ ...f, toaDoLay, toaDoGiao }))}
          />
          <div className="text-xs text-slate-500 mt-2">
            Tọa độ lấy: <b>{form.toaDoLay}</b> | Tọa độ giao: <b>{form.toaDoGiao}</b>
          </div>
        </div>
      </div>

      <div className="bg-white rounded-xl border border-slate-200 p-5 space-y-3">
        <h2 className="font-semibold text-lg">Danh sách bài đăng của tôi ({posts.length})</h2>
        <div className="space-y-3">
          {posts.map((p) => (
            <div key={p.maBD} className="border rounded-xl p-4 flex flex-wrap justify-between gap-3 items-center">
              <div>
                <div className="font-semibold text-slate-800">
                  #{p.maBD} — {p.tieuDe}{' '}
                  {p.giaoNhanh && <span className="text-xs bg-amber-100 text-amber-800 px-2 py-0.5 rounded-full">Giao nhanh</span>}
                </div>
                <div className="text-sm text-slate-600">{p.diemLay} → {p.diemGiao} • {p.khoiLuongKg} kg • {p.tenLoaiXe}</div>
                <div className="text-xs text-slate-500 mt-1">Trạng thái: <b>{p.trangThai}</b></div>
              </div>
              <div className="flex gap-2">
                <Link to={`/quotes?maBD=${p.maBD}`} className="px-3 py-1.5 bg-blue-50 text-blue-700 rounded-lg text-xs font-semibold">
                  Xem báo giá
                </Link>
                {(p.trangThai === 'Chờ duyệt' || p.trangThai === 'Đã duyệt') && (
                  <button onClick={() => handleCancel(p.maBD)} className="px-3 py-1.5 bg-red-50 text-red-600 rounded-lg text-xs font-semibold">
                    Hủy bài
                  </button>
                )}
              </div>
            </div>
          ))}
        </div>
      </div>
    </div>
  );
}
