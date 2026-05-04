import { Marker, Popup } from 'react-leaflet';
import L from 'leaflet';
import type { VirtualStop } from '../../types';

interface StopMarkerProps {
  stop: VirtualStop;
  type?: 'stop' | 'pickup' | 'dropoff';
}

function createStopIcon(type: string) {
  const colors: Record<string, { bg: string; border: string; emoji: string }> = {
    stop: { bg: '#6366f1', border: '#818cf8', emoji: '📍' },
    pickup: { bg: '#10b981', border: '#34d399', emoji: '🟢' },
    dropoff: { bg: '#ef4444', border: '#f87171', emoji: '🔴' },
  };
  const c = colors[type] || colors.stop;

  return L.divIcon({
    className: 'stop-marker',
    html: `
      <div style="
        width: ${type === 'stop' ? '24px' : '32px'};
        height: ${type === 'stop' ? '24px' : '32px'};
        background: ${c.bg};
        border: 2px solid ${c.border};
        border-radius: 50%;
        display: flex; align-items: center; justify-content: center;
        font-size: ${type === 'stop' ? '10px' : '14px'};
        box-shadow: 0 2px 6px rgba(0,0,0,0.3);
      ">${c.emoji}</div>
    `,
    iconSize: [type === 'stop' ? 24 : 32, type === 'stop' ? 24 : 32],
    iconAnchor: [type === 'stop' ? 12 : 16, type === 'stop' ? 12 : 16],
    popupAnchor: [0, -14],
  });
}

export default function StopMarker({ stop, type = 'stop' }: StopMarkerProps) {
  return (
    <Marker position={[stop.lat, stop.lng]} icon={createStopIcon(type)}>
      <Popup>
        <div style={{ minWidth: 120 }}>
          <strong>{stop.name}</strong>
          <div style={{ fontSize: 11, color: '#94a3b8', marginTop: 2 }}>
            {stop.lat.toFixed(5)}, {stop.lng.toFixed(5)}
          </div>
        </div>
      </Popup>
    </Marker>
  );
}
