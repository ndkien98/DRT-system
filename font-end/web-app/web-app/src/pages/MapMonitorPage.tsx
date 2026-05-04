import { useEffect, useState } from 'react';
import DrtMap from '../components/map/DrtMap';
import { useVehicleStore } from '../store/useVehicleStore';
import { areaApi } from '../api/areaApi';
import type { VirtualStop } from '../types';

export default function MapMonitorPage() {
  const { vehicles, fetchVehicles } = useVehicleStore();
  const [stops, setStops] = useState<VirtualStop[]>([]);

  useEffect(() => {
    areaApi.getAllStops().then(setStops).catch(() => {});
    fetchVehicles();

    // Auto-refresh every 5s
    const interval = setInterval(fetchVehicles, 5000);
    return () => clearInterval(interval);
  }, []);

  return (
    <div className="map-fullpage">
      {/* Floating info bar */}
      <div style={{
        position: 'absolute', top: 16, left: 16, right: 16, zIndex: 1000,
        display: 'flex', gap: 12,
      }}>
        <div style={{
          background: 'rgba(30, 33, 48, 0.9)', backdropFilter: 'blur(12px)',
          border: '1px solid var(--border)', borderRadius: 'var(--radius-md)',
          padding: '10px 20px', display: 'flex', gap: 20, alignItems: 'center',
          fontSize: 13,
        }}>
          <span style={{ fontWeight: 700 }}>🗺️ Giám sát Realtime</span>
          <span style={{ color: 'var(--success)' }}>
            🟢 {vehicles.filter(v => v.status === 'IDLE').length} rảnh
          </span>
          <span style={{ color: 'var(--info)' }}>
            🔵 {vehicles.filter(v => v.status === 'EN_ROUTE').length} đang chạy
          </span>
          <span style={{ color: 'var(--text-muted)' }}>
            📍 {stops.length} điểm dừng
          </span>
        </div>
      </div>

      <DrtMap vehicles={vehicles} stops={stops} interactive={false} />
    </div>
  );
}
