import { useEffect, useState } from 'react';
import { MapContainer, Marker, Polyline, Popup, TileLayer, useMap } from 'react-leaflet';
import L from 'leaflet';
import { chuyenApi } from '../../api/chuyenApi';
import { fetchDrivingRoute, parseCoord } from '../../utils/geocoding';

const makeIcon = (color) =>
  L.divIcon({
    className: '',
    html: `<span style="display:block;width:18px;height:18px;border-radius:50%;background:${color};border:3px solid #fff;box-shadow:0 1px 4px rgba(0,0,0,.4)"></span>`,
    iconSize: [18, 18],
    iconAnchor: [9, 9],
  });

const pickupIcon = makeIcon('#15803d');
const dropoffIcon = makeIcon('#ea580c');
const driverIcon = makeIcon('#0284c7');

function FitBounds({ points }) {
  const map = useMap();
  useEffect(() => {
    if (points.length > 1) {
      map.fitBounds(points, { padding: [30, 30], maxZoom: 16 });
    }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [points.length, points.map((p) => p.join(',')).join(';')]);
  return null;
}

export default function LiveTrackingMap({ maChuyen, active }) {
  const [gps, setGps] = useState(null);
  const [plannedRoute, setPlannedRoute] = useState(null);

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
  const points = [p1, p2, current].filter(Boolean);

  useEffect(() => {
    let cancelled = false;
    if (!p1 || !p2) {
      setPlannedRoute(null);
      return;
    }
    fetchDrivingRoute(p1, p2).then((value) => {
      if (!cancelled) setPlannedRoute(value);
    });
    return () => {
      cancelled = true;
    };
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [gps?.toaDoLay, gps?.toaDoGiao]);

  return (
    <div className="h-72 rounded-xl overflow-hidden border border-slate-200">
      <MapContainer
        center={current || p1 || [10.7769, 106.7009]}
        zoom={13}
        style={{ height: '100%', width: '100%' }}
      >
        <TileLayer
          attribution='&copy; <a href="https://www.openstreetmap.org/copyright" target="_blank" rel="noreferrer">OpenStreetMap</a> contributors'
          url="https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png"
        />
        <FitBounds points={points} />
        {p1 && (
          <Marker position={p1} icon={pickupIcon}>
            <Popup>Điểm lấy hàng</Popup>
          </Marker>
        )}
        {p2 && (
          <Marker position={p2} icon={dropoffIcon}>
            <Popup>Điểm giao hàng</Popup>
          </Marker>
        )}
        {current && (
          <Marker position={current} icon={driverIcon}>
            <Popup>Vị trí tài xế hiện tại</Popup>
          </Marker>
        )}
        {p1 && p2 && (
          <Polyline
            positions={plannedRoute?.coordinates?.length ? plannedRoute.coordinates : [p1, p2]}
            pathOptions={{ color: '#15803d', weight: 4, opacity: 0.7, dashArray: '8 8' }}
          />
        )}
        {path.length > 1 && <Polyline positions={path} pathOptions={{ color: '#16a34a', weight: 4 }} />}
      </MapContainer>
    </div>
  );
}
