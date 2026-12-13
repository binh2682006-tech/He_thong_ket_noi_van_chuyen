// Tiện ích bản đồ: đổi tọa độ <-> địa chỉ và tính khoảng cách.
// Dùng OpenStreetMap Nominatim (miễn phí) và OSRM (định tuyến) khi có mạng.
const NOMINATIM_BASE = 'https://nominatim.openstreetmap.org';
const OSRM_BASE = 'https://router.project-osrm.org';

export function parseCoord(str) {
  if (!str || !str.includes(',')) return null;
  const [lat, lng] = str.split(',').map(Number);
  return Number.isFinite(lat) && Number.isFinite(lng) ? [lat, lng] : null;
}

export function formatCoord(lat, lng) {
  return `${Number(lat).toFixed(6)},${Number(lng).toFixed(6)}`;
}

// Tọa độ -> địa chỉ (Reverse Geocoding). Trả về chuỗi rỗng nếu lỗi.
export async function reverseGeocode(lat, lng) {
  try {
    const url =
      `${NOMINATIM_BASE}/reverse?format=jsonv2&lat=${lat}&lon=${lng}` +
      '&accept-language=vi&zoom=18&addressdetails=1';
    const res = await fetch(url, { headers: { Accept: 'application/json' } });
    if (!res.ok) return '';
    const data = await res.json();
    return data?.display_name || '';
  } catch {
    return '';
  }
}

// Gõ địa chỉ -> danh sách gợi ý (Forward Geocoding), giới hạn trong Việt Nam.
export async function searchAddress(query, limit = 5) {
  const q = (query || '').trim();
  if (q.length < 3) return [];
  try {
    const url =
      `${NOMINATIM_BASE}/search?format=jsonv2&q=${encodeURIComponent(q)}` +
      `&countrycodes=vn&accept-language=vi&limit=${limit}`;
    const res = await fetch(url, { headers: { Accept: 'application/json' } });
    if (!res.ok) return [];
    const data = await res.json();
    return (data || []).map((item) => ({
      label: item.display_name,
      lat: Number(item.lat),
      lng: Number(item.lon),
    }));
  } catch {
    return [];
  }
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
