import { useEffect, useState } from 'react';
import { MapPin, Navigation, Loader, CheckCircle, XCircle } from 'lucide-react';
import DrtMap from '../components/map/DrtMap';
import { useMapStore } from '../store/useMapStore';
import { useBookingStore } from '../store/useBookingStore';
import { useVehicleStore } from '../store/useVehicleStore';
import { areaApi } from '../api/areaApi';
import type { VirtualStop } from '../types';
import toast, { Toaster } from 'react-hot-toast';
import dayjs from 'dayjs';

export default function PassengerPage() {
  const [stops, setStops] = useState<VirtualStop[]>([]);
  const [selectedPassenger, setSelectedPassenger] = useState(1);
  const { pickupPoint, dropoffPoint, selectingMode, setSelectingMode, resetPoints } = useMapStore();
  const { currentBooking, loading, error, createBooking, confirmBooking, cancelBooking, clearError } = useBookingStore();
  const { vehicles, fetchVehicles } = useVehicleStore();

  useEffect(() => {
    areaApi.getAllStops().then(setStops).catch(() => {});
    fetchVehicles();
  }, []);

  useEffect(() => {
    if (error) {
      toast.error(error);
      clearError();
    }
  }, [error]);

  const handleSubmit = async () => {
    if (!pickupPoint || !dropoffPoint) {
      toast.error('Vui lòng chọn điểm đón và điểm trả trên bản đồ');
      return;
    }
    try {
      await createBooking({
        passengerId: selectedPassenger,
        pickupLat: pickupPoint.lat,
        pickupLng: pickupPoint.lng,
        dropoffLat: dropoffPoint.lat,
        dropoffLng: dropoffPoint.lng,
      });
      toast.success('Đặt chuyến thành công!');
    } catch {
      // error handled by store
    }
  };

  const handleConfirm = async () => {
    if (!currentBooking) return;
    await confirmBooking(currentBooking.id);
    toast.success('Đã xác nhận chuyến đi!');
  };

  const handleCancel = async () => {
    if (!currentBooking) return;
    await cancelBooking(currentBooking.id);
    resetPoints();
    toast('Đã huỷ chuyến', { icon: '❌' });
  };

  const handleNewBooking = () => {
    resetPoints();
    useBookingStore.setState({ currentBooking: null });
  };

  return (
    <div className="passenger-page">
      <Toaster position="top-right" toastOptions={{
        style: { background: '#1e2130', color: '#f1f5f9', border: '1px solid #2a2d3e' },
      }} />

      {/* Sidebar */}
      <div className="passenger-sidebar">
        <h2 style={{ marginBottom: 4, fontSize: 20, fontWeight: 700 }}>
          🚌 Đặt chuyến
        </h2>
        <p style={{ fontSize: 13, color: 'var(--text-muted)', marginBottom: 20 }}>
          Chọn điểm đón và trả trên bản đồ
        </p>

        {!currentBooking ? (
          <div className="booking-form">
            {/* Passenger Select */}
            <div className="form-group">
              <label className="form-label">Hành khách</label>
              <select
                className="form-select"
                value={selectedPassenger}
                onChange={(e) => setSelectedPassenger(Number(e.target.value))}
              >
                {[1, 2, 3, 4, 5].map((id) => (
                  <option key={id} value={id}>Hành khách #{id}</option>
                ))}
              </select>
            </div>

            {/* Pickup Point */}
            <div
              className={`point-selector ${selectingMode === 'pickup' ? 'active' : ''}`}
              onClick={() => setSelectingMode('pickup')}
            >
              <div className="dot pickup" />
              <div className="point-text">
                <div className="point-label">Điểm đón</div>
                <div className="point-value">
                  {pickupPoint
                    ? `${pickupPoint.lat.toFixed(5)}, ${pickupPoint.lng.toFixed(5)}`
                    : 'Click vào bản đồ để chọn...'}
                </div>
              </div>
              <MapPin size={16} color="var(--success)" />
            </div>

            {/* Dropoff Point */}
            <div
              className={`point-selector ${selectingMode === 'dropoff' ? 'active' : ''}`}
              onClick={() => setSelectingMode('dropoff')}
            >
              <div className="dot dropoff" />
              <div className="point-text">
                <div className="point-label">Điểm trả</div>
                <div className="point-value">
                  {dropoffPoint
                    ? `${dropoffPoint.lat.toFixed(5)}, ${dropoffPoint.lng.toFixed(5)}`
                    : 'Click vào bản đồ để chọn...'}
                </div>
              </div>
              <Navigation size={16} color="var(--danger)" />
            </div>

            {/* Actions */}
            <button
              className="btn btn-primary"
              style={{ width: '100%', marginTop: 8 }}
              onClick={handleSubmit}
              disabled={!pickupPoint || !dropoffPoint || loading}
            >
              {loading ? <Loader size={16} className="loading-pulse" /> : null}
              {loading ? 'Đang xử lý...' : 'Đặt chuyến ngay'}
            </button>

            {pickupPoint || dropoffPoint ? (
              <button className="btn btn-secondary btn-sm" style={{ width: '100%' }} onClick={resetPoints}>
                Xoá điểm đã chọn
              </button>
            ) : null}
          </div>
        ) : (
          /* Booking Result */
          <div className="booking-result">
            <div className="result-header">
              <CheckCircle size={20} color="var(--success)" />
              Chuyến #{currentBooking.id}
            </div>

            <div className="eta-row">
              <span className="eta-label">Trạng thái</span>
              <span className={`badge badge-${currentBooking.status.toLowerCase().replace('_', '-')}`}>
                {currentBooking.status}
              </span>
            </div>
            <div className="eta-row">
              <span className="eta-label">Xe</span>
              <span className="eta-value">{currentBooking.vehiclePlate || '-'}</span>
            </div>
            <div className="eta-row">
              <span className="eta-label">Điểm đón</span>
              <span className="eta-value">{currentBooking.pickupStopName || 'N/A'}</span>
            </div>
            <div className="eta-row">
              <span className="eta-label">Điểm trả</span>
              <span className="eta-value">{currentBooking.dropoffStopName || 'N/A'}</span>
            </div>
            <div className="eta-row">
              <span className="eta-label">ETA Đón</span>
              <span className="eta-value" style={{ color: 'var(--success)' }}>
                {currentBooking.etaPickup ? dayjs(currentBooking.etaPickup).format('HH:mm:ss') : '-'}
              </span>
            </div>
            <div className="eta-row">
              <span className="eta-label">ETA Trả</span>
              <span className="eta-value" style={{ color: 'var(--info)' }}>
                {currentBooking.etaDropoff ? dayjs(currentBooking.etaDropoff).format('HH:mm:ss') : '-'}
              </span>
            </div>

            <div style={{ display: 'flex', gap: 10, marginTop: 16 }}>
              {currentBooking.status === 'PENDING' && (
                <button className="btn btn-success btn-sm" style={{ flex: 1 }} onClick={handleConfirm}>
                  <CheckCircle size={14} /> Xác nhận
                </button>
              )}
              {['PENDING', 'CONFIRMED'].includes(currentBooking.status) && (
                <button className="btn btn-danger btn-sm" style={{ flex: 1 }} onClick={handleCancel}>
                  <XCircle size={14} /> Huỷ
                </button>
              )}
            </div>

            <button className="btn btn-secondary btn-sm" style={{ width: '100%', marginTop: 10 }} onClick={handleNewBooking}>
              Đặt chuyến mới
            </button>
          </div>
        )}

        {/* Instruction hint */}
        <div style={{
          marginTop: 'auto', padding: 14, background: 'var(--accent-glow)',
          borderRadius: 'var(--radius-md)', fontSize: 12, color: 'var(--text-secondary)',
        }}>
          💡 <strong>Hướng dẫn:</strong> Click "Điểm đón" rồi click lên bản đồ để chọn vị trí.
          Tương tự cho "Điểm trả".
        </div>
      </div>

      {/* Map */}
      <div className="passenger-map">
        <DrtMap vehicles={vehicles} stops={stops} booking={currentBooking} />
      </div>
    </div>
  );
}
