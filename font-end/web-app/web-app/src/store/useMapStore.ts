import { create } from 'zustand';
import type { Coordinate, VirtualStop } from '../types';

interface MapStore {
  pickupPoint: Coordinate | null;
  dropoffPoint: Coordinate | null;
  selectingMode: 'pickup' | 'dropoff' | null;
  stops: VirtualStop[];
  setPickupPoint: (point: Coordinate | null) => void;
  setDropoffPoint: (point: Coordinate | null) => void;
  setSelectingMode: (mode: 'pickup' | 'dropoff' | null) => void;
  setStops: (stops: VirtualStop[]) => void;
  resetPoints: () => void;
}

export const useMapStore = create<MapStore>((set) => ({
  pickupPoint: null,
  dropoffPoint: null,
  selectingMode: null,
  stops: [],

  setPickupPoint: (point) => set({ pickupPoint: point, selectingMode: null }),
  setDropoffPoint: (point) => set({ dropoffPoint: point, selectingMode: null }),
  setSelectingMode: (mode) => set({ selectingMode: mode }),
  setStops: (stops) => set({ stops }),
  resetPoints: () => set({ pickupPoint: null, dropoffPoint: null, selectingMode: null }),
}));
