import { useEffect, useState } from 'react';
import { MapContainer, Marker, Polyline, Popup, TileLayer } from 'react-leaflet';
import { chuyenApi } from '../../api/chuyenApi';

const parseCoord = (str) => {
  if (!str || !str.includes(',')) return null;
  const [lat, lng] = str.split(',').map(Number);
  return Number.isFinite(lat) && Number.isFinite(lng) ? [lat, lng] : null;
};

export default function LiveTrackingMap({ maChuyen, active }) {
  const [gps, setGps] = useState(null);

  useEffect(() => {
    if (!maChuyen) return;
    const load = () => chuyenApi.getLocation(maChuyen).then(setGps).catch(() => {});
    load();
    if (!active) return;
    const timer = setInterval(load, 3000);
    return () => clearInterval(timer);
  }, [maChuyen, active]);

  const p1 = parseCoord(gps?.toaDoLay);
  const p2 = parseCoord(gps?.toaDoGiao);
  const current = gps?.viTriHienTai ? [gps.viTriHienTai.viDo, gps.viTriHienTai.kinhDo] : null;
  const path = (gps?.loTrinh || []).map((pt) => [pt.viDo, pt.kinhDo]);

  return (
    <div className="h-72 rounded-xl overflow-hidden border border-slate-200">
      <MapContainer center={current || p1 || [10.7769, 106.7009]} zoom={13} style={{ height: '100%', width: '100%' }}>
        <TileLayer attribution="&copy; OpenStreetMap" url="https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png" />
        {p1 && <Marker position={p1}><Popup>Điểm lấy hàng</Popup></Marker>}
        {p2 && <Marker position={p2}><Popup>Điểm giao hàng</Popup></Marker>}
        {current && <Marker position={current}><Popup>Vị trí tài xế hiện tại</Popup></Marker>}
        {path.length > 1 && <Polyline positions={path} color="#16a34a" />}
      </MapContainer>
    </div>
  );
}
