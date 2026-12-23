import { useEffect, useState } from 'react';
import { Link, useLocation } from 'react-router-dom';
import { baiDangApi } from '../../api/baiDangApi';
import { profileApi } from '../../api/profileApi';
import RoutePickerMap, { AddressSearch } from '../../components/Map/RoutePickerMap';
import { fieldErrorsFrom, isPhone, isValidName, normalizeSpaces } from '../../utils/validators';
import { formatCoord, parseCoord, searchAddress } from '../../utils/geocoding';
import { estimatePrice, formatVND, suggestVehicleForWeight } from '../../utils/pricing';

export default function CustomerPostsPage() {
  const location = useLocation();
  const draft = location.state?.draft || null;
  const [loaiHangs, setLoaiHangs] = useState([]);
  const [loaiXes, setLoaiXes] = useState([]);
  const [routeInfo, setRouteInfo] = useState(null);
  const [form, setForm] = useState({
    maLoaiHang: draft?.maLoaiHang ? String(draft.maLoaiHang) : '',
    maLoaiXe: draft?.maLoaiXe ? String(draft.maLoaiXe) : '',
    tieuDe: draft?.tieuDe || '',
    diemLay: draft?.diemLay || '',
    diemGiao: draft?.diemGiao || '',
    toaDoLay: draft?.toaDoLay || '10.7769,106.7009',
    toaDoGiao: draft?.toaDoGiao || '10.7327,106.7218',
    khoiLuongKg: draft?.khoiLuongKg ?? '',
    kichThuoc: draft?.kichThuoc || '',
    thoiGianLay: '',
    giaMongMuon: draft?.giaMongMuon ?? '',
    giaoNhanh: !!draft?.giaoNhanh,
    phiDichVuThem: draft?.phiDichVuThem ?? 0,
    nguoiNhan: draft?.nguoiNhan || '',
    sdtNguoiNhan: draft?.sdtNguoiNhan || '',
    ghiChu: draft?.ghiChu || '',
    danhSachAnh: [],
  });
  const [msg, setMsg] = useState('');
  const [err, setErr] = useState('');
  const [fieldErrors, setFieldErrors] = useState({});

  const loadAll = async () => {
    const [lh, lx] = await Promise.all([baiDangApi.getLoaiHang(), baiDangApi.getLoaiXe()]);
    setLoaiHangs(lh || []);
    setLoaiXes(lx || []);
    if (lh?.length && !form.maLoaiHang) {
      // Khởi tạo an toàn: chỉ chọn loại hàng được phép vận chuyển.
      const firstHopLe = lh.find((h) => !h.laHangCam) || lh[0];
      setForm((f) => ({ ...f, maLoaiHang: firstHopLe.maLoaiHang }));
    }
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

  const validateForm = () => {
    const errors = {};
    if (!form.tieuDe.trim()) errors.tieuDe = 'Vui lòng nhập tiêu đề đơn hàng';
    if (!form.diemLay.trim()) errors.diemLay = 'Vui lòng nhập điểm lấy hàng';
    if (!form.diemGiao.trim()) errors.diemGiao = 'Vui lòng nhập điểm giao hàng';
    if (form.diemLay.trim() && form.diemLay.trim().toLowerCase() === form.diemGiao.trim().toLowerCase()) {
      errors.diemGiao = 'Điểm giao phải khác điểm lấy hàng';
    }
    const selectedHang = loaiHangs.find((h) => String(h.maLoaiHang) === String(form.maLoaiHang));
    if (!form.maLoaiHang) {
      errors.maLoaiHang = 'Vui lòng chọn loại hàng';
    } else if (!selectedHang) {
      errors.maLoaiHang = 'Loại hàng không hợp lệ';
    } else if (selectedHang.laHangCam) {
      errors.maLoaiHang = 'Không hỗ trợ vận chuyển hàng cấm (QĐ3)';
    }
    const kg = Number(form.khoiLuongKg);
    if (!Number.isFinite(kg) || kg <= 0 || kg > 50000) {
      errors.khoiLuongKg = 'Khối lượng phải lớn hơn 0 và không quá 50.000 kg';
    }
    if (priceInfo && priceInfo.vuotTaiTrong) {
      errors.khoiLuongKg = `Khối lượng vượt tải trọng tối đa của ${selectedLoaiXe?.tenLoaiXe || 'loại xe đã chọn'} (${priceInfo.taiTrongToiDa} kg)`;
    }
    if (form.giaMongMuon) {
      const gia = Number(form.giaMongMuon);
      if (!Number.isFinite(gia) || gia < 1000) {
        errors.giaMongMuon = 'Giá mong muốn tối thiểu 1.000 đ';
      } else if (priceInfo && (gia < priceInfo.giaMin || gia > priceInfo.giaMax)) {
        errors.giaMongMuon = `Giá phải nằm trong khung hợp lệ ${formatVND(priceInfo.giaMin)} – ${formatVND(priceInfo.giaMax)}`;
      }
    }
    if (form.giaoNhanh) {
      if (!isMotorbikeSelected) {
        errors.phiDichVuThem = 'Giao nhanh 1h chỉ áp dụng cho Xe máy';
      } else {
        const phi = Number(form.phiDichVuThem);
        if (!Number.isFinite(phi) || phi < 10000) {
          errors.phiDichVuThem = 'Phí giao nhanh 1h tối thiểu 10.000 đ';
        }
      }
    }
    if (!form.thoiGianLay) {
      errors.thoiGianLay = 'Vui lòng chọn thời gian lấy hàng';
    } else if (new Date(form.thoiGianLay).getTime() <= Date.now()) {
      errors.thoiGianLay = 'Thời gian lấy hàng phải ở tương lai';
    }
    if (!form.nguoiNhan.trim()) errors.nguoiNhan = 'Vui lòng nhập tên người nhận';
    else if (!isValidName(form.nguoiNhan)) {
      errors.nguoiNhan = 'Tên người nhận chỉ gồm chữ cái và khoảng trắng, dài 2–100 ký tự';
    }
    if (!isPhone(form.sdtNguoiNhan)) errors.sdtNguoiNhan = 'SĐT người nhận phải gồm đúng 10 chữ số';
    return errors;
  };

  const handleCreate = async (e) => {
    e.preventDefault();
    setErr('');
    setMsg('');
    const errors = validateForm();
    setFieldErrors(errors);
    if (Object.keys(errors).length > 0) {
      setErr('Dữ liệu chưa hợp lệ, vui lòng kiểm tra các ô được tô đỏ.');
      return;
    }
    try {
      await baiDangApi.createPost({
        ...form,
        tieuDe: form.tieuDe.trim(),
        nguoiNhan: normalizeSpaces(form.nguoiNhan),
        diemLay: form.diemLay.trim(),
        diemGiao: form.diemGiao.trim(),
        maLoaiHang: Number(form.maLoaiHang),
        maLoaiXe: Number(form.maLoaiXe),
        khoiLuongKg: Number(form.khoiLuongKg),
        giaMongMuon: form.giaMongMuon ? Number(form.giaMongMuon) : null,
        phiDichVuThem: form.giaoNhanh ? Number(form.phiDichVuThem || 0) : 0,
      });
      setMsg('Đăng đơn thành công! Đơn hàng đã hiển thị ngay trên Bản tin để tài xế báo giá.');
      setFieldErrors({});
      setForm((f) => ({
        ...f,
        tieuDe: '',
        diemLay: '',
        diemGiao: '',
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
      }));
      await loadAll();
    } catch (error) {
      setFieldErrors(fieldErrorsFrom(error));
      setErr(error.response?.data?.message || 'Không tạo được bài đăng');
    }
  };

  const inputClass = (name, extra = '') =>
    `border rounded-lg px-3 py-2 text-sm ${extra} ${
      fieldErrors[name] ? 'border-red-400 bg-red-50' : ''
    }`;
  const errorText = (name) =>
    fieldErrors[name] ? <p className="text-xs text-red-600 mt-0.5">{fieldErrors[name]}</p> : null;
  const minThoiGianLay = new Date(Date.now() + 5 * 60 * 1000).toISOString().slice(0, 16);

  const selectedLoaiXe = loaiXes.find((x) => String(x.maLoaiXe) === String(form.maLoaiXe));
  const isMotorbikeSelected = (selectedLoaiXe?.tenLoaiXe || '').toLowerCase() === 'xe máy';

  useEffect(() => {
    if (selectedLoaiXe && !isMotorbikeSelected && form.giaoNhanh) {
      setForm((f) => ({ ...f, giaoNhanh: false, phiDichVuThem: 0 }));
    }
  }, [isMotorbikeSelected, selectedLoaiXe, form.giaoNhanh]);
  const priceInfo = estimatePrice({
    tenLoaiXe: selectedLoaiXe?.tenLoaiXe,
    distanceKm: routeInfo?.distanceKm,
    khoiLuongKg: form.khoiLuongKg,
    giaoNhanh: form.giaoNhanh,
    phiGiaoNhanh: form.phiDichVuThem,
  });
  const vehicleSuggest = priceInfo.vuotTaiTrong ? suggestVehicleForWeight(form.khoiLuongKg) : null;

  // Gõ địa chỉ tay rồi rời ô (nếu chưa chọn từ gợi ý) -> tìm tọa độ để marker nhảy theo.
  const handleAddressBlur = async (field) => {
    const text = (form[field] || '').trim();
    if (text.length < 2) return;
    const coordKey = field === 'diemLay' ? 'toaDoLay' : 'toaDoGiao';
    if (form[coordKey]) return;
    const found = await searchAddress(text, 1);
    if (!found.length) return;
    const coord = formatCoord(found[0].lat, found[0].lng);
    setForm((f) => ({ ...f, [coordKey]: coord }));
  };

  return (
    <div className="space-y-5">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <div>
          <h1 className="text-2xl font-bold text-slate-900">Đặt giao hàng mới</h1>
          <p className="text-sm text-slate-500">Chọn điểm trên bản đồ hoặc nhập địa chỉ, sau đó nhận báo giá từ tài xế.</p>
        </div>
        <Link to="/customer/my-posts" className="px-4 py-2 bg-white border border-slate-200 hover:bg-slate-50 rounded-xl text-sm font-semibold text-brand-dark">
          Đơn đăng của tôi
        </Link>
      </div>

      {msg && (
        <div className="p-3 bg-green-50 text-green-700 rounded-xl text-sm flex flex-wrap items-center gap-2">
          <span>{msg}</span>
          <Link to="/customer/my-posts" className="px-3 py-1 bg-green-600 text-white rounded-lg text-xs font-semibold">
            Xem đơn đăng của tôi →
          </Link>
        </div>
      )}
      {err && <div className="p-3 bg-red-50 text-red-700 rounded-xl text-sm">{err}</div>}

      <div className="grid grid-cols-1 lg:grid-cols-[420px_1fr] gap-5 items-start">
          <form
            onSubmit={handleCreate}
            className="bg-white rounded-2xl border border-slate-200 p-4 space-y-4 lg:max-h-[calc(100vh-190px)] lg:overflow-y-auto thin-scroll"
          >
            {/* Lộ trình */}
            <div className="space-y-3">
              <div className="text-sm font-semibold text-slate-800">Lộ trình</div>
              <div className="flex items-start gap-3">
                <div className="flex flex-col items-center pt-2.5 gap-1">
                  <span className="w-3 h-3 rounded-full bg-brand" />
                  <span className="w-px h-12 border-l border-dashed border-slate-300" />
                  <span className="w-3 h-3 rounded-full bg-emerald-500" />
                </div>
                <div className="flex-1 space-y-2">
                  <div>
                    <AddressSearch
                      label="Điểm lấy hàng (gõ tên đường, tòa nhà, Q1...)"
                      value={form.diemLay}
                      biasCoord={parseCoord(form.toaDoGiao)}
                      onTextChange={(text) => setForm((f) => ({ ...f, diemLay: text, toaDoLay: '' }))}
                      onSelect={(item) =>
                        setForm((f) => ({
                          ...f,
                          diemLay: item.label,
                          toaDoLay: formatCoord(item.lat, item.lng),
                        }))
                      }
                      onBlur={() => handleAddressBlur('diemLay')}
                      inputClassName={inputClass('diemLay', 'w-full')}
                    />
                    {errorText('diemLay')}
                  </div>
                  <div>
                    <AddressSearch
                      label="Điểm giao hàng (gõ tên đường, tòa nhà, Q7...)"
                      value={form.diemGiao}
                      biasCoord={parseCoord(form.toaDoLay)}
                      onTextChange={(text) => setForm((f) => ({ ...f, diemGiao: text, toaDoGiao: '' }))}
                      onSelect={(item) =>
                        setForm((f) => ({
                          ...f,
                          diemGiao: item.label,
                          toaDoGiao: formatCoord(item.lat, item.lng),
                        }))
                      }
                      onBlur={() => handleAddressBlur('diemGiao')}
                      inputClassName={inputClass('diemGiao', 'w-full')}
                    />
                    {errorText('diemGiao')}
                  </div>
                </div>
                <button
                  type="button"
                  title="Đảo chiều điểm lấy và điểm giao"
                  onClick={() =>
                    setForm((f) => ({
                      ...f,
                      diemLay: f.diemGiao,
                      diemGiao: f.diemLay,
                      toaDoLay: f.toaDoGiao,
                      toaDoGiao: f.toaDoLay,
                    }))
                  }
                  className="mt-1 px-2 py-1.5 rounded-lg border border-slate-200 text-slate-600 hover:bg-slate-50"
                >
                  ⇅
                </button>
              </div>
            </div>

            {/* Loại xe */}
            <div className="space-y-2">
              <div className="text-sm font-semibold text-slate-800">Chọn loại xe</div>
              <div className="grid grid-cols-2 gap-2">
                {loaiXes.map((x) => (
                  <button
                    key={x.maLoaiXe}
                    type="button"
                    onClick={() => setForm({ ...form, maLoaiXe: x.maLoaiXe })}
                    className={`text-left rounded-xl border p-3 transition ${
                      String(form.maLoaiXe) === String(x.maLoaiXe)
                        ? 'border-brand bg-brand-soft'
                        : 'border-slate-200 hover:border-slate-300'
                    }`}
                  >
                    <div className="text-sm font-semibold text-slate-800">{x.tenLoaiXe}</div>
                    <div className="text-xs text-slate-500">Tối đa {estimatePrice({ tenLoaiXe: x.tenLoaiXe, distanceKm: routeInfo?.distanceKm, khoiLuongKg: form.khoiLuongKg, giaoNhanh: form.giaoNhanh, phiGiaoNhanh: form.phiDichVuThem }).taiTrongToiDa} kg</div>
                    <div className="text-xs text-brand-dark font-semibold mt-0.5">
                      ~{formatVND(estimatePrice({ tenLoaiXe: x.tenLoaiXe, distanceKm: routeInfo?.distanceKm, khoiLuongKg: form.khoiLuongKg, giaoNhanh: form.giaoNhanh, phiGiaoNhanh: form.phiDichVuThem }).giaDeXuat)}
                    </div>
                  </button>
                ))}
              </div>
            </div>

            {/* Loại hàng */}
            <div className="space-y-2">
              <label htmlFor="loai-hang" className="block text-sm font-semibold text-slate-800">
                Loại hàng <span className="text-red-500">*</span>
              </label>
              <select
                id="loai-hang"
                value={form.maLoaiHang}
                onChange={(e) => setForm({ ...form, maLoaiHang: e.target.value })}
                className={inputClass('maLoaiHang', 'w-full bg-white')}
              >
                {loaiHangs.map((h) => (
                  <option key={h.maLoaiHang} value={h.maLoaiHang} disabled={!!h.laHangCam}>
                    {h.laHangCam ? `${h.tenLoaiHang} — không hỗ trợ` : h.tenLoaiHang}
                  </option>
                ))}
              </select>
              {errorText('maLoaiHang')}
              <p className="text-xs text-slate-500">Không hỗ trợ vận chuyển hàng cấm (QĐ3).</p>
            </div>

            {/* Hàng hóa & Giá */}
            <div className="space-y-2">
              <div className="text-sm font-semibold text-slate-800">Hàng hóa &amp; Giá</div>
              <div className="space-y-2">
                <div>
                  <label htmlFor="bd-tieuDe" className="block text-xs font-medium text-slate-700 mb-1">
                    Tiêu đề đơn hàng <span className="text-red-600">*</span>
                  </label>
                  <input id="bd-tieuDe" placeholder="Ví dụ: Giao thùng hàng điện tử" value={form.tieuDe} onChange={(e) => setForm({ ...form, tieuDe: e.target.value })} className={inputClass('tieuDe', 'w-full')} />
                  {errorText('tieuDe')}
                </div>
                <div className="grid grid-cols-2 gap-2">
                  <div>
                    <label htmlFor="bd-khoiLuong" className="block text-xs font-medium text-slate-700 mb-1">
                      Khối lượng (kg) <span className="text-red-600">*</span>
                    </label>
                    <input id="bd-khoiLuong" type="number" min="0.1" max="50000" step="0.1" placeholder="Ví dụ: 20" value={form.khoiLuongKg} onChange={(e) => setForm({ ...form, khoiLuongKg: e.target.value })} className={inputClass('khoiLuongKg', 'w-full')} />
                    {errorText('khoiLuongKg')}
                  </div>
                  <div>
                    <label htmlFor="bd-giaMongMuon" className="block text-xs font-medium text-slate-700 mb-1">
                      Giá mong muốn (đ)
                    </label>
                    <input id="bd-giaMongMuon" type="number" min="1000" max="100000000" step="1000" placeholder="Không bắt buộc" value={form.giaMongMuon} onChange={(e) => setForm({ ...form, giaMongMuon: e.target.value })} className={inputClass('giaMongMuon', 'w-full')} />
                    {errorText('giaMongMuon')}
                  </div>
                </div>
                <div className="rounded-lg bg-slate-50 border border-slate-200 p-2 text-xs space-y-1">
                  <div className="text-slate-700">
                    Giá đề xuất: <b className="text-brand-dark">{formatVND(priceInfo.giaDeXuat)}</b>
                    {' '}(Khung hợp lệ: {formatVND(priceInfo.giaMin)} – {formatVND(priceInfo.giaMax)})
                  </div>
                  <div className="text-slate-500">
                    Theo {selectedLoaiXe?.tenLoaiXe || 'loại xe'} • {priceInfo.distanceKm} km • {Number(form.khoiLuongKg) > 0 ? `${form.khoiLuongKg} kg` : 'chưa nhập kg'}
                  </div>
                  <button
                    type="button"
                    onClick={() => setForm({ ...form, giaMongMuon: String(priceInfo.giaDeXuat) })}
                    className="px-2 py-1 rounded-md bg-brand hover:bg-brand-dark text-white font-semibold"
                  >
                    Dùng giá đề xuất
                  </button>
                </div>
                {vehicleSuggest && (
                  <div className="rounded-lg bg-amber-50 border border-amber-200 p-2 text-xs text-amber-800">
                    Khối lượng vượt tải trọng {selectedLoaiXe?.tenLoaiXe}.{' '}
                    <button
                      type="button"
                      onClick={() => {
                        const target = loaiXes.find((x) => x.tenLoaiXe === vehicleSuggest.tenLoaiXe);
                        if (target) setForm({ ...form, maLoaiXe: String(target.maLoaiXe) });
                      }}
                      className="underline font-semibold"
                    >
                      Chuyển sang {vehicleSuggest.tenLoaiXe} (tối đa {vehicleSuggest.taiTrongToiDa} kg)
                    </button>
                  </div>
                )}
                <div>
                  <label htmlFor="bd-thoiGianLay" className="block text-xs font-medium text-slate-700 mb-1">
                    Thời gian lấy hàng <span className="text-red-600">*</span>
                  </label>
                  <input id="bd-thoiGianLay" type="datetime-local" min={minThoiGianLay} value={form.thoiGianLay} onChange={(e) => setForm({ ...form, thoiGianLay: e.target.value })} className={inputClass('thoiGianLay', 'w-full')} />
                  {errorText('thoiGianLay')}
                </div>
                <div className="space-y-1.5 text-sm">
                  <div className="flex flex-wrap items-center gap-3">
                    <label className={`flex items-center gap-2 ${!isMotorbikeSelected ? 'opacity-50 cursor-not-allowed' : ''}`}>
                      <input
                        type="checkbox"
                        disabled={!isMotorbikeSelected}
                        checked={form.giaoNhanh}
                        onChange={(e) => {
                          const checked = e.target.checked;
                          setForm((f) => ({
                            ...f,
                            giaoNhanh: checked,
                            phiDichVuThem: checked ? (Number(f.phiDichVuThem) >= 10000 ? f.phiDichVuThem : 25000) : 0,
                          }));
                        }}
                      />
                      <span>Giao nhanh 1h</span>
                      {!isMotorbikeSelected && <span className="text-xs text-slate-500">(Chỉ áp dụng cho Xe máy)</span>}
                    </label>
                    {form.giaoNhanh && isMotorbikeSelected && (
                      <>
                        <label htmlFor="bd-phiGiaoNhanh" className="text-xs text-slate-600">
                          Phí giao nhanh (tối thiểu 10.000đ):
                        </label>
                        <input
                          id="bd-phiGiaoNhanh"
                          type="number"
                          min="10000"
                          step="1000"
                          placeholder="Mặc định 25.000 đ"
                          value={form.phiDichVuThem}
                          onChange={(e) => setForm({ ...form, phiDichVuThem: e.target.value })}
                          className={inputClass('phiDichVuThem', 'w-40 !py-1')}
                        />
                      </>
                    )}
                  </div>
                  {form.giaoNhanh && isMotorbikeSelected && (
                    <p className="text-xs text-amber-800 bg-amber-50 border border-amber-200 rounded-lg px-2.5 py-1.5">
                      Tài xế nhận đơn <b>Giao nhanh 1h</b> bắt buộc cam kết giao trong vòng <b>60 phút</b> kể từ lúc lấy hàng; phụ phí <b>{formatVND(form.phiDichVuThem || 25000)}</b> sẽ cộng vào cước Escrow.
                    </p>
                  )}
                  {errorText('phiDichVuThem')}
                </div>
                <div className="text-sm">
                  <span className="mr-2 text-slate-600">Ảnh hàng hóa ({form.danhSachAnh.length}):</span>
                  <input type="file" accept=".jpg,.jpeg,.png" onChange={handleUploadImg} />
                </div>
              </div>
            </div>

            {/* Người nhận */}
            <div className="space-y-2">
              <div className="text-sm font-semibold text-slate-800">Thông tin người nhận</div>
              <div className="space-y-2">
                <div>
                  <label htmlFor="bd-nguoiNhan" className="block text-xs font-medium text-slate-700 mb-1">
                    Tên người nhận <span className="text-red-600">*</span>
                  </label>
                  <input id="bd-nguoiNhan" placeholder="Ví dụ: Nguyễn Văn An" value={form.nguoiNhan} onChange={(e) => setForm({ ...form, nguoiNhan: e.target.value })} className={inputClass('nguoiNhan', 'w-full')} />
                  {errorText('nguoiNhan')}
                </div>
                <div>
                  <label htmlFor="bd-sdtNguoiNhan" className="block text-xs font-medium text-slate-700 mb-1">
                    SĐT người nhận <span className="text-red-600">*</span>
                  </label>
                  <input id="bd-sdtNguoiNhan" inputMode="numeric" maxLength={10} placeholder="10 chữ số" value={form.sdtNguoiNhan} onChange={(e) => setForm({ ...form, sdtNguoiNhan: e.target.value })} className={inputClass('sdtNguoiNhan', 'w-full')} />
                  {errorText('sdtNguoiNhan')}
                </div>
              </div>
            </div>

            <div className="sticky bottom-0 bg-white pt-2">
              <div className="flex items-center justify-between text-xs text-slate-500 mb-2">
                <span>
                  {routeInfo
                    ? `Tuyến đường: ${routeInfo.distanceKm} km • ~${routeInfo.durationMin} phút`
                    : 'Chọn 2 điểm trên bản đồ để xem tuyến đường'}
                </span>
                <span>
                  Lấy: <b>{form.toaDoLay}</b> • Giao: <b>{form.toaDoGiao}</b>
                </span>
              </div>
              <button className="w-full py-3 bg-brand hover:bg-brand-dark text-white rounded-xl font-semibold text-sm transition">
                Đặt giao hàng
              </button>
            </div>
          </form>

          <div className="bg-white rounded-2xl border border-slate-200 p-3 lg:min-h-[620px]">
            <RoutePickerMap
              toaDoLay={form.toaDoLay}
              toaDoGiao={form.toaDoGiao}
              diemLay={form.diemLay}
              diemGiao={form.diemGiao}
              onChange={(patch) => setForm((f) => ({ ...f, ...patch }))}
              onRouteChange={setRouteInfo}
              heightClass="h-[460px] lg:h-[calc(100vh-210px)] lg:min-h-[560px]"
              showSearch={false}
            />
          </div>
      </div>
    </div>
  );
}
