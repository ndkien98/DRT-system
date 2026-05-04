/**
 * Map Provider Adapter Pattern
 * 
 * Interface trừu tượng cho map provider.
 * V1: OpenStreetMap (Leaflet)
 * Tương lai: Google Maps, Mapbox — chỉ cần implement adapter mới,
 * không thay đổi components sử dụng map.
 */

export interface MapTileConfig {
  url: string;
  attribution: string;
  maxZoom: number;
}

export interface MapProviderAdapter {
  name: string;
  getTileConfig(): MapTileConfig;
}

/**
 * V1: OpenStreetMap adapter (miễn phí, không cần API key)
 */
export class OpenStreetMapAdapter implements MapProviderAdapter {
  name = 'OpenStreetMap';

  getTileConfig(): MapTileConfig {
    return {
      url: 'https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png',
      attribution: '&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a> contributors',
      maxZoom: 19,
    };
  }
}

/**
 * Placeholder: Google Maps adapter (cần API key)
 */
export class GoogleMapsAdapter implements MapProviderAdapter {
  private apiKey: string;
  name = 'Google Maps';

  constructor(apiKey: string) {
    this.apiKey = apiKey;
  }

  getTileConfig(): MapTileConfig {
    return {
      url: `https://mt1.google.com/vt/lyrs=m&x={x}&y={y}&z={z}&key=${this.apiKey}`,
      attribution: '&copy; Google Maps',
      maxZoom: 21,
    };
  }
}

/**
 * Placeholder: Mapbox adapter (cần API key)
 */
export class MapboxAdapter implements MapProviderAdapter {
  private apiKey: string;
  name = 'Mapbox';

  constructor(apiKey: string) {
    this.apiKey = apiKey;
  }

  getTileConfig(): MapTileConfig {
    return {
      url: `https://api.mapbox.com/styles/v1/mapbox/streets-v12/tiles/{z}/{x}/{y}?access_token=${this.apiKey}`,
      attribution: '&copy; <a href="https://www.mapbox.com/">Mapbox</a>',
      maxZoom: 22,
    };
  }
}

// ===== Factory: Chọn adapter hiện tại =====
// Chỉ cần thay đổi dòng này khi muốn switch provider
let currentAdapter: MapProviderAdapter = new OpenStreetMapAdapter();

export function getMapAdapter(): MapProviderAdapter {
  return currentAdapter;
}

export function setMapAdapter(adapter: MapProviderAdapter): void {
  currentAdapter = adapter;
}
