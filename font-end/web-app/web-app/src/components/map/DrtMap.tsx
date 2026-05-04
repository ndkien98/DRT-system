import { useEffect } from 'react';
import { MapContainer, TileLayer, useMapEvents } from 'react-leaflet';
import 'leaflet/dist/leaflet.css';
import { MAP_CENTER, MAP_ZOOM } from '../../utils/constants';
import { useMapStore } from '../../store/useMapStore';
import { getMapAdapter } from './mapAdapter';
import VehicleMarker from './VehicleMarker';
import StopMarker from './StopMarker';
import type { Vehicle, VirtualStop, Booking } from '../../types';

interface DrtMapProps {
  vehicles?: Vehicle[];
  stops?: VirtualStop[];
  booking?: Booking | null;
  showStops?: boolean;
  interactive?: boolean;
}

/**
 * Click handler component — lắng nghe click trên map để chọn pickup/dropoff.
 */
function MapClickHandler() {
  const { selectingMode, setPickupPoint, setDropoffPoint } = useMapStore();

  useMapEvents({
    click(e) {
      if (!selectingMode) return;
      const point = { lat: e.latlng.lat, lng: e.latlng.lng };
      if (selectingMode === 'pickup') {
        setPickupPoint(point);
      } else {
        setDropoffPoint(point);
      }
    },
  });

  return null;
}

export default function DrtMap({
  vehicles = [],
  stops = [],
  booking,
  showStops = true,
  interactive = true,
}: DrtMapProps) {
  const { pickupPoint, dropoffPoint, selectingMode } = useMapStore();
  const adapter = getMapAdapter();
  const tileConfig = adapter.getTileConfig();

  return (
    <div className="map-container" style={{ cursor: selectingMode ? 'crosshair' : 'grab' }}>
      <MapContainer
        center={[MAP_CENTER.lat, MAP_CENTER.lng]}
        zoom={MAP_ZOOM}
        style={{ width: '100%', height: '100%' }}
        zoomControl={true}
      >
        <TileLayer
          url={tileConfig.url}
          attribution={tileConfig.attribution}
          maxZoom={tileConfig.maxZoom}
        />

        {interactive && <MapClickHandler />}

        {/* Virtual Stops */}
        {showStops && stops.map((stop) => (
          <StopMarker key={stop.id} stop={stop} />
        ))}

        {/* Vehicles */}
        {vehicles.map((v) =>
          v.lat && v.lng ? (
            <VehicleMarker key={v.id} vehicle={v} />
          ) : null
        )}

        {/* Pickup marker */}
        {pickupPoint && (
          <StopMarker
            stop={{ id: -1, name: 'Điểm đón', lat: pickupPoint.lat, lng: pickupPoint.lng, areaId: 0 }}
            type="pickup"
          />
        )}

        {/* Dropoff marker */}
        {dropoffPoint && (
          <StopMarker
            stop={{ id: -2, name: 'Điểm trả', lat: dropoffPoint.lat, lng: dropoffPoint.lng, areaId: 0 }}
            type="dropoff"
          />
        )}
      </MapContainer>
    </div>
  );
}
