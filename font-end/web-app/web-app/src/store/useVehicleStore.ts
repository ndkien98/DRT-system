import { create } from 'zustand';
import type { Vehicle } from '../types';
import { vehicleApi } from '../api/vehicleApi';

interface VehicleStore {
  vehicles: Vehicle[];
  loading: boolean;
  fetchVehicles: () => Promise<void>;
  updateVehicleLocation: (id: number, lat: number, lng: number) => void;
}

export const useVehicleStore = create<VehicleStore>((set) => ({
  vehicles: [],
  loading: false,

  fetchVehicles: async () => {
    set({ loading: true });
    try {
      const vehicles = await vehicleApi.getAll();
      set({ vehicles, loading: false });
    } catch {
      set({ loading: false });
    }
  },

  updateVehicleLocation: (id, lat, lng) => {
    set((s) => ({
      vehicles: s.vehicles.map((v) =>
        v.id === id ? { ...v, lat, lng } : v
      ),
    }));
  },
}));
