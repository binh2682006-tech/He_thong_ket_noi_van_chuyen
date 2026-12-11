import { useState } from 'react';
import { MapContainer, Marker, Polyline, Popup, TileLayer, useMapEvents } from 'react-leaflet';
import L from 'leaflet';

delete L.Icon.Default.prototype._getIconUrl;
L.Icon.Default.mergeOptions({
  iconRetinaUrl: 'https://unpkg.com/leaflet@1.9.4/dist/images/marker-icon-2x.png',
  iconUrl: 'https://unpkg.com/leaflet@1.9.4/dist/images/marker-icon.png',
  shadowUrl: 'https://unpkg.com/leaflet@1.9.4/dist/images/marker-shadow.png',
});

function ClickHandler({ mode, onPick }) {
  useMapEvents({
    click(e) {
      const coord = `${e.latlng.lat.toFixed(6)},${e.latlng.lng.toFixed(6)}`;
      onPick(mode, coord);
    },
  });
  return null;
}

const parseCoord = (str) => {
  if (!str || !str.includes(',')) return null;
  const [lat, lng] = str.split(',').map(Number);
  return Number.isFinite(lat) && Number.isFinite(lng) ? [lat, lng] : null;
};

export default function RoutePickerMap({ toaDoLay, toaDoGiao, onChange }) {
  const [mode, setMode] = useState('pickup');
  const p1 = parseCoord(toaDoLay);
  const p2 = parseCoord(toaDoGiao);

  return (
    <div className="space-y-2">
      <div className="flex gap-2 text-xs">
        <button
          type="button"
          onClick={() => setMode('pickup')}
          className={`px-3 py-1.5 rounded-lg font-medium border ${
            mode === 'pickup' ? 'bg-blue-600 text-white border-blue-600' : 'bg-white text-slate-700'
          }`}
        >
          Click chọn Điểm lấy
        </button>
        <button
          type="button"
          onClick={() => setMode('dropoff')}
          className={`px-3 py-1.5 rounded-lg font-medium border ${
            mode === 'dropoff' ? 'bg-emerald-600 text-white border-emerald-600' : 'bg-white text-slate-700'
          }`}
        >
          Click chọn Điểm giao
        </button>
      </div>
      <div className="h-64 rounded-xl overflow-hidden border border-slate-200">
        <MapContainer center={[10.7769, 106.7009]} zoom={12} style={{ height: '100%', width: '100%' }}>
          <TileLayer
            attribution="&copy; OpenStreetMap"
            url="https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png"
          />
          <ClickHandler
            mode={mode}
            onPick={(m, coord) => {
              if (m === 'pickup') onChange({ toaDoLay: coord, toaDoGiao });
              else onChange({ toaDoLay, toaDoGiao: coord });
            }}
          />
          {p1 && <Marker position={p1}><Popup>Điểm lấy hàng</Popup></Marker>}
          {p2 && <Marker position={p2}><Popup>Điểm giao hàng</Popup></Marker>}
          {p1 && p2 && <Polyline positions={[p1, p2]} color="#2563eb" />}
        </MapContainer>
      </div>
    </div>
  );
}
