// Quy tắc giá dùng chung cho Frontend, khớp với PricingHelper (Backend).
export const VEHICLE_PRICING = [
  { tenLoaiXe: 'Xe máy', taiTrongToiDa: 50, giaMoCua: 15000, donGiaKm: 5000, nguongKg: 15, phuPhiKg: 500 },
  { tenLoaiXe: 'Xe bán tải', taiTrongToiDa: 500, giaMoCua: 60000, donGiaKm: 12000, nguongKg: 100, phuPhiKg: 300 },
  { tenLoaiXe: 'Xe tải nhỏ', taiTrongToiDa: 1000, giaMoCua: 100000, donGiaKm: 15000, nguongKg: 200, phuPhiKg: 250 },
  { tenLoaiXe: 'Xe tải thùng', taiTrongToiDa: 3500, giaMoCua: 180000, donGiaKm: 22000, nguongKg: 500, phuPhiKg: 200 },
  { tenLoaiXe: 'Xe tải lớn', taiTrongToiDa: 10000, giaMoCua: 300000, donGiaKm: 30000, nguongKg: 1000, phuPhiKg: 150 },
];

const MAC_DINH = VEHICLE_PRICING.find((v) => v.tenLoaiXe === 'Xe tải nhỏ');

export const DEFAULT_DISTANCE_KM = 12;

export function getVehiclePricing(tenLoaiXe) {
  if (!tenLoaiXe) return MAC_DINH;
  return VEHICLE_PRICING.find((v) => v.tenLoaiXe === tenLoaiXe) || MAC_DINH;
}

export function formatVND(value) {
  const n = Number(value);
  if (!Number.isFinite(n)) return '—';
  return `${n.toLocaleString('vi-VN')} đ`;
}

const roundToThousand = (value) => Math.round(value / 1000) * 1000;

// Tính giá đề xuất và khung hợp lệ [min, max].
export function estimatePrice({
  tenLoaiXe,
  distanceKm,
  khoiLuongKg,
  giaoNhanh = false,
  phiGiaoNhanh = 0,
}) {
  const cfg = getVehiclePricing(tenLoaiXe);
  const km = Number.isFinite(Number(distanceKm)) ? Math.max(0, Number(distanceKm)) : DEFAULT_DISTANCE_KM;
  const kg = Number(khoiLuongKg) > 0 ? Number(khoiLuongKg) : 0;
  const phuPhiKg = Math.max(0, kg - cfg.nguongKg) * cfg.phuPhiKg;
  const phiNhanh = giaoNhanh ? Number(phiGiaoNhanh) || 0 : 0;
  const raw = cfg.giaMoCua + km * cfg.donGiaKm + phuPhiKg + phiNhanh;

  const giaDeXuat = roundToThousand(raw);
  const giaMin = roundToThousand(Math.max(cfg.giaMoCua, giaDeXuat * 0.7));
  const giaMax = roundToThousand(giaDeXuat * 2);

  return {
    giaDeXuat,
    giaMin,
    giaMax,
    taiTrongToiDa: cfg.taiTrongToiDa,
    vuotTaiTrong: kg > cfg.taiTrongToiDa,
    distanceKm: km,
  };
}

// Gợi ý loại xe nhỏ nhất còn chở được khối lượng.
export function suggestVehicleForWeight(khoiLuongKg) {
  const kg = Number(khoiLuongKg) || 0;
  return VEHICLE_PRICING.find((v) => kg <= v.taiTrongToiDa) || null;
}
