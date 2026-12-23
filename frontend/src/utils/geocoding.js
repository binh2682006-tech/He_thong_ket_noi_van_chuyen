// Tiện ích bản đồ: đổi tọa độ <-> địa chỉ và tính khoảng cách.
// Dùng Photon (Komoot) ưu tiên gợi ý thông minh tiếng Việt + Nominatim (OpenStreetMap) dự phòng + OSRM định tuyến.
const PHOTON_BASE = 'https://photon.komoot.io';
const NOMINATIM_BASE = 'https://nominatim.openstreetmap.org';
const OSRM_BASE = 'https://router.project-osrm.org';
const DEFAULT_BIAS = [10.7769, 106.7009]; // TP.HCM làm tâm ưu tiên tìm kiếm gần

const searchCache = new Map();
const reverseCache = new Map();

export function parseCoord(str) {
  if (!str || !str.includes(',')) return null;
  const [lat, lng] = str.split(',').map(Number);
  return Number.isFinite(lat) && Number.isFinite(lng) ? [lat, lng] : null;
}

export function formatCoord(lat, lng) {
  return `${Number(lat).toFixed(6)},${Number(lng).toFixed(6)}`;
}

// Chuẩn hóa các từ viết tắt địa chỉ phổ biến ở Việt Nam trước khi tìm kiếm.
export function normalizeVietnameseAddress(raw) {
  let s = (raw || '').trim();
  if (!s) return '';
  s = s
    .replace(/\bQ\.?\s*(\d{1,2})\b/gi, 'Quận $1')
    .replace(/\bP\.?\s*(\d{1,2})\b/gi, 'Phường $1')
    .replace(/\bP\.\s*([^\d,]+)/gi, 'Phường $1')
    .replace(/\bĐ\.\s*/gi, 'Đường ')
    .replace(/\bTP\.?\s*HCM\b/gi, 'Thành phố Hồ Chí Minh')
    .replace(/\bHCM\b/gi, 'Thành phố Hồ Chí Minh')
    .replace(/\bTP\.?\s*HN\b/gi, 'Hà Nội')
    .replace(/\bHN\b/gi, 'Hà Nội')
    .replace(/\s+/g, ' ')
    .trim();
  return s;
}

// Tọa độ -> địa chỉ (Reverse Geocoding). Trả về chuỗi rỗng nếu lỗi.
export async function reverseGeocode(lat, lng) {
  const key = `${Number(lat).toFixed(5)},${Number(lng).toFixed(5)}`;
  if (reverseCache.has(key)) return reverseCache.get(key);
  try {
    const url =
      `${NOMINATIM_BASE}/reverse?format=jsonv2&lat=${lat}&lon=${lng}` +
      '&accept-language=vi&zoom=18&addressdetails=1';
    const res = await fetch(url, { headers: { Accept: 'application/json' } });
    if (!res.ok) return '';
    const data = await res.json();
    const label = data?.display_name || '';
    if (label) reverseCache.set(key, label);
    return label;
  } catch {
    return '';
  }
}

function formatPhotonFeature(f) {
  const p = f?.properties || {};
  const [lng, lat] = f?.geometry?.coordinates || [];
  if (!Number.isFinite(lat) || !Number.isFinite(lng)) return null;

  const streetPart = [p.housenumber, p.street].filter(Boolean).join(' ').trim();
  const title = p.name || streetPart || p.district || p.city || 'Vị trí trên bản đồ';
  const subParts = [
    p.name && streetPart ? streetPart : '',
    p.locality || p.suburb || '',
    p.district && p.district !== title ? p.district : '',
    p.city && p.city !== title ? p.city : '',
    p.state && p.state !== p.city ? p.state : '',
  ].filter(Boolean);
  const subtitle = [...new Set(subParts)].join(', ');
  const label = subtitle ? `${title}, ${subtitle}` : title;
  return { label, title, subtitle, lat: Number(lat), lng: Number(lng) };
}

function formatNominatimItem(item) {
  const full = item.display_name || '';
  const parts = full.split(',').map((s) => s.trim()).filter(Boolean);
  const title = parts[0] || full;
  const subtitle = parts.slice(1, 5).join(', ');
  return {
    label: full,
    title,
    subtitle,
    lat: Number(item.lat),
    lng: Number(item.lon),
  };
}

// Gõ địa chỉ -> danh sách gợi ý thông minh (Photon ưu tiên theo vị trí + chuẩn hóa viết tắt VN + Nominatim dự phòng).
export async function searchAddress(query, limit = 6, biasCoord = null) {
  const normalized = normalizeVietnameseAddress(query);
  if (normalized.length < 2) return [];

  const bias = Array.isArray(biasCoord) && biasCoord.length === 2 ? biasCoord : DEFAULT_BIAS;
  const cacheKey = `${normalized.toLowerCase()}|${limit}|${bias[0].toFixed(2)},${bias[1].toFixed(2)}`;
  if (searchCache.has(cacheKey)) return searchCache.get(cacheKey);

  let results = [];

  // 1. Thử Photon (chịu lỗi gõ không dấu, tìm theo tên địa danh/đường nhanh và ưu tiên quanh biasCoord)
  try {
    const pUrl =
      `${PHOTON_BASE}/api/?q=${encodeURIComponent(normalized)}` +
      `&limit=${limit}&lat=${bias[0]}&lon=${bias[1]}&bbox=102.1,8.1,109.5,23.4`;
    const pRes = await fetch(pUrl, { headers: { Accept: 'application/json' } });
    if (pRes.ok) {
      const pData = await pRes.json();
      results = (pData?.features || [])
        .map(formatPhotonFeature)
        .filter((x) => x && x.lat >= 8 && x.lat <= 24 && x.lng >= 102 && x.lng <= 110);
    }
  } catch {
    // fall through to Nominatim
  }

  // 2. Dự phòng Nominatim khi Photon không trả kết quả
  if (results.length === 0) {
    try {
      const nUrl =
        `${NOMINATIM_BASE}/search?format=jsonv2&q=${encodeURIComponent(normalized)}` +
        `&countrycodes=vn&accept-language=vi&limit=${limit}`;
      const nRes = await fetch(nUrl, { headers: { Accept: 'application/json' } });
      if (nRes.ok) {
        const nData = await nRes.json();
        results = (nData || []).map(formatNominatimItem);
      }
    } catch {
      results = [];
    }
  }

  // Khử trùng lắp theo nhãn + tọa độ gần nhau
  const dedup = [];
  const seen = new Set();
  for (const r of results) {
    const k = `${r.title.toLowerCase()}|${r.lat.toFixed(4)},${r.lng.toFixed(4)}`;
    if (!seen.has(k)) {
      seen.add(k);
      dedup.push(r);
    }
  }

  if (dedup.length > 0) searchCache.set(cacheKey, dedup);
  return dedup;
}

// Khoảng cách Haversine (km).
function haversineKm(a, b) {
  const R = 6371;
  const toRad = (d) => (d * Math.PI) / 180;
  const dLat = toRad(b[0] - a[0]);
  const dLng = toRad(b[1] - a[1]);
  const h =
    Math.sin(dLat / 2) ** 2 +
    Math.cos(toRad(a[0])) * Math.cos(toRad(b[0])) * Math.sin(dLng / 2) ** 2;
  return 2 * R * Math.asin(Math.sqrt(h));
}

// Cache tuyến đường theo cặp tọa độ để không gọi OSRM lặp lại.
const routeCache = new Map();
const routeKey = (a, b) =>
  `${a[0].toFixed(5)},${a[1].toFixed(5)};${b[0].toFixed(5)},${b[1].toFixed(5)}`;

// Lấy lộ trình đường bộ thực tế (OSRM). Timeout 5s, lỗi thì trả đường thẳng ước tính.
export async function fetchDrivingRoute(p1, p2) {
  if (!p1 || !p2) return null;
  const key = routeKey(p1, p2);
  if (routeCache.has(key)) return routeCache.get(key);

  const fallbackKm = Math.round(haversineKm(p1, p2) * 1.25 * 10) / 10;
  const fallback = {
    coordinates: [p1, p2],
    distanceKm: fallbackKm,
    durationMin: Math.max(1, Math.round((fallbackKm / 30) * 60)),
    isFallback: true,
  };

  const controller = new AbortController();
  const timer = setTimeout(() => controller.abort(), 5000);
  try {
    const url =
      `${OSRM_BASE}/route/v1/driving/${p1[1]},${p1[0]};${p2[1]},${p2[0]}` +
      '?overview=full&geometries=geojson';
    const res = await fetch(url, { signal: controller.signal });
    if (!res.ok) return fallback;
    const data = await res.json();
    const route = data?.routes?.[0];
    const coords = route?.geometry?.coordinates;
    if (!Array.isArray(coords) || coords.length < 2) return fallback;

    const result = {
      coordinates: coords.map(([lng, lat]) => [lat, lng]),
      distanceKm: Math.round((route.distance / 1000) * 10) / 10,
      durationMin: Math.max(1, Math.round(route.duration / 60)),
      isFallback: false,
    };
    routeCache.set(key, result);
    return result;
  } catch {
    return fallback;
  } finally {
    clearTimeout(timer);
  }
}

// Khoảng cách đường đi theo OSRM (km); mất mạng thì dùng Haversine x 1.25.
export async function calcDistanceKm(a, b) {
  if (!a || !b) return null;
  try {
    const url = `${OSRM_BASE}/route/v1/driving/${a[1]},${a[0]};${b[1]},${b[0]}?overview=false`;
    const res = await fetch(url);
    if (res.ok) {
      const data = await res.json();
      const meters = data?.routes?.[0]?.distance;
      if (Number.isFinite(meters)) return Math.round((meters / 1000) * 10) / 10;
    }
  } catch {
    // fall through
  }
  return Math.round(haversineKm(a, b) * 1.25 * 10) / 10;
}
