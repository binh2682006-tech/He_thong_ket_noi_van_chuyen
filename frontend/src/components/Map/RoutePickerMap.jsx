import { useEffect, useRef, useState } from 'react';
import { MapContainer, Marker, Polyline, Popup, TileLayer, useMap, useMapEvents } from 'react-leaflet';
import L from 'leaflet';
import {
  fetchDrivingRoute,
  formatCoord,
  parseCoord,
  reverseGeocode,
  searchAddress,
} from '../../utils/geocoding';

const defaultCenter = [10.7769, 106.7009];

const makeIcon = (color) =>
  L.divIcon({
    className: '',
    html: `<span style="display:block;width:18px;height:18px;border-radius:50%;background:${color};border:3px solid #fff;box-shadow:0 1px 4px rgba(0,0,0,.4)"></span>`,
    iconSize: [18, 18],
    iconAnchor: [9, 9],
  });

const pickupIcon = makeIcon('#15803d');
const dropoffIcon = makeIcon('#ea580c');

function ClickHandler({ mode, onPick }) {
  useMapEvents({
    click(e) {
      onPick(mode, [e.latlng.lat, e.latlng.lng]);
    },
  });
  return null;
}

function FitBounds({ points }) {
  const map = useMap();
  useEffect(() => {
    if (points.length === 2) {
      map.fitBounds(points, { padding: [30, 30], maxZoom: 16 });
    } else if (points.length === 1) {
      map.setView(points[0], 15);
    }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [points[0]?.[0], points[0]?.[1], points[1]?.[0], points[1]?.[1]]);
  return null;
}

export function AddressSearch({
  label,
  value,
  onSelect,
  onTextChange,
  onBlur,
  biasCoord,
  inputClassName = 'w-full border rounded-lg px-3 py-2 text-sm',
}) {
  const [query, setQuery] = useState(value || '');
  const [results, setResults] = useState([]);
  const [open, setOpen] = useState(false);
  const [loading, setLoading] = useState(false);
  const timer = useRef(null);

  useEffect(() => {
    setQuery(value || '');
  }, [value]);

  const handleChange = (text) => {
    setQuery(text);
    onTextChange?.(text);
    clearTimeout(timer.current);
    if (text.trim().length < 2) {
      setResults([]);
      setOpen(false);
      return;
    }
    timer.current = setTimeout(async () => {
      setLoading(true);
      const found = await searchAddress(text, 6, biasCoord);
      setResults(found);
      setOpen(found.length > 0);
      setLoading(false);
    }, 500);
  };

  return (
    <div className="relative">
      <input
        value={query}
        onChange={(e) => handleChange(e.target.value)}
        onFocus={() => results.length > 0 && setOpen(true)}
        onBlur={() => {
          setTimeout(() => setOpen(false), 150);
          onBlur?.();
        }}
        placeholder={label}
        className={inputClassName}
      />
      {loading && <span className="absolute right-3 top-2.5 text-xs text-slate-400">...</span>}
      {open && results.length > 0 && (
        <ul className="absolute z-[1000] left-0 right-0 mt-1 bg-white border border-slate-200 rounded-xl shadow-lg max-h-60 overflow-y-auto divide-y divide-slate-100 text-sm">
          {results.map((r, idx) => (
            <li key={`${r.lat}-${r.lng}-${idx}`}>
              <button
                type="button"
                className="w-full text-left px-3 py-2 hover:bg-emerald-50/70 transition"
                onMouseDown={(e) => {
                  e.preventDefault();
                  onSelect(r);
                  setQuery(r.label);
                  setOpen(false);
                }}
              >
                <div className="font-semibold text-slate-800 text-xs truncate">{r.title || r.label}</div>
                {r.subtitle && <div className="text-[11px] text-slate-500 truncate mt-0.5">{r.subtitle}</div>}
              </button>
            </li>
          ))}
        </ul>
      )}
    </div>
  );
}

export default function RoutePickerMap({
  toaDoLay,
  toaDoGiao,
  diemLay = '',
  diemGiao = '',
  onChange,
  onRouteChange,
  heightClass = 'h-64',
  showSearch = true,
}) {
  const [mode, setMode] = useState('pickup');
  const [route, setRoute] = useState(null);
  const [addressLoading, setAddressLoading] = useState(false);
  const p1 = parseCoord(toaDoLay);
  const p2 = parseCoord(toaDoGiao);
  const points = [p1, p2].filter(Boolean);
  const routeCoords = route?.coordinates?.length ? route.coordinates : points;

  useEffect(() => {
    let cancelled = false;
    if (!p1 || !p2) {
      setRoute(null);
      onRouteChange?.(null);
      return;
    }
    fetchDrivingRoute(p1, p2).then((value) => {
      if (cancelled) return;
      setRoute(value);
      onRouteChange?.(value ? { distanceKm: value.distanceKm, durationMin: value.durationMin } : null);
    });
    return () => {
      cancelled = true;
    };
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [toaDoLay, toaDoGiao]);

  const pickPoint = async (m, latlng) => {
    const coord = formatCoord(latlng[0], latlng[1]);
    const patch = m === 'pickup' ? { toaDoLay: coord } : { toaDoGiao: coord };
    onChange(patch);
    setAddressLoading(true);
    const address = await reverseGeocode(latlng[0], latlng[1]);
    setAddressLoading(false);
    if (address) {
      const addressPatch = m === 'pickup' ? { diemLay: address } : { diemGiao: address };
      onChange({ ...patch, ...addressPatch });
    }
  };

  const pickSuggestion = (m, item) => {
    const coord = formatCoord(item.lat, item.lng);
    if (m === 'pickup') onChange({ toaDoLay: coord, diemLay: item.label });
    else onChange({ toaDoGiao: coord, diemGiao: item.label });
  };

  return (
    <div className="space-y-2">
      {showSearch && (
        <div className="grid grid-cols-1 sm:grid-cols-2 gap-2">
          <AddressSearch
            label="Tìm điểm lấy hàng (hỗ trợ Q1, P., không dấu...)"
            value={diemLay}
            biasCoord={p2 || defaultCenter}
            onSelect={(item) => pickSuggestion('pickup', item)}
          />
          <AddressSearch
            label="Tìm điểm giao hàng (hỗ trợ Q1, P., không dấu...)"
            value={diemGiao}
            biasCoord={p1 || defaultCenter}
            onSelect={(item) => pickSuggestion('dropoff', item)}
          />
        </div>
      )}

      <div className="flex flex-wrap items-center gap-2 text-xs">
        <button
          type="button"
          onClick={() => setMode('pickup')}
          className={`px-3 py-1.5 rounded-lg font-medium border ${
            mode === 'pickup' ? 'bg-brand text-white border-brand' : 'bg-white text-slate-700'
          }`}
        >
          <span className="inline-block w-2.5 h-2.5 rounded-full bg-white/90 mr-1.5 align-middle" />
          Click chọn Điểm lấy
        </button>
        <button
          type="button"
          onClick={() => setMode('dropoff')}
          className={`px-3 py-1.5 rounded-lg font-medium border ${
            mode === 'dropoff' ? 'bg-orange-600 text-white border-orange-600' : 'bg-white text-slate-700'
          }`}
        >
          <span className="inline-block w-2.5 h-2.5 rounded-full bg-orange-500 mr-1.5 align-middle" />
          Click chọn Điểm giao
        </button>
        <button
          type="button"
          onClick={() =>
            onChange({ toaDoLay: toaDoGiao, toaDoGiao: toaDoLay, diemLay: diemGiao, diemGiao: diemLay })
          }
          className="px-3 py-1.5 rounded-lg font-medium border bg-white text-slate-700"
          title="Đảo chiều điểm lấy và điểm giao"
          aria-label="Đảo chiều điểm lấy và điểm giao"
        >
          ⇅ Đảo chiều
        </button>
        {route && (
          <span className="px-3 py-1.5 rounded-full bg-slate-900 text-white font-semibold">
            {route.distanceKm} km • ~{route.durationMin} phút
            {route.isFallback ? ' (ước tính)' : ''}
          </span>
        )}
        {addressLoading && <span className="text-slate-500">Đang lấy địa chỉ...</span>}
      </div>

      <div className={`relative ${heightClass} w-full rounded-xl overflow-hidden border border-slate-200`}>
        {route && (
          <div className="absolute top-3 right-3 z-[1000] px-3 py-2 rounded-lg bg-white/95 shadow-md border border-slate-200 text-xs pointer-events-none">
            <div className="font-bold text-slate-800">
              {route.distanceKm} km <span className="text-slate-400">•</span> ~{route.durationMin} phút
            </div>
            <div className="text-[10px] text-slate-500">
              {route.isFallback ? 'Đường tham khảo (chưa có mạng định tuyến)' : 'Tuyến đường bộ thực tế'}
            </div>
          </div>
        )}
        <MapContainer center={p1 || defaultCenter} zoom={12} style={{ height: '100%', width: '100%' }}>
          <TileLayer
            attribution='&copy; <a href="https://www.openstreetmap.org/copyright" target="_blank" rel="noreferrer">OpenStreetMap</a> contributors'
            url="https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png"
          />
          <ClickHandler mode={mode} onPick={pickPoint} />
          <FitBounds points={points} />
          {p1 && (
            <Marker
              position={p1}
              icon={pickupIcon}
              draggable
              eventHandlers={{ dragend: (e) => pickPoint('pickup', e.target.getLatLng()) }}
            >
              <Popup>Điểm lấy hàng</Popup>
            </Marker>
          )}
          {p2 && (
            <Marker
              position={p2}
              icon={dropoffIcon}
              draggable
              eventHandlers={{ dragend: (e) => pickPoint('dropoff', e.target.getLatLng()) }}
            >
              <Popup>Điểm giao hàng</Popup>
            </Marker>
          )}
          {p1 && p2 && (
            <Polyline
              positions={routeCoords}
              pathOptions={{
                color: '#15803d',
                weight: 5,
                opacity: 0.9,
                dashArray: route?.isFallback ? '8 8' : undefined,
              }}
            />
          )}
        </MapContainer>
      </div>
    </div>
  );
}
