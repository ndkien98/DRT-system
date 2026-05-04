import axiosClient from './axiosClient';
import type { Vehicle, VehicleLocationUpdate } from '../types';

export const vehicleApi = {
  getAll: () =>
    axiosClient.get<Vehicle[]>('/vehicles').then((r) => r.data),

  getById: (id: number) =>
    axiosClient.get<Vehicle>(`/vehicles/${id}`).then((r) => r.data),

  updateLocation: (id: number, data: VehicleLocationUpdate) =>
    axiosClient.put<Vehicle>(`/vehicles/${id}/location`, data).then((r) => r.data),

  updateStatus: (id: number, status: string) =>
    axiosClient.put<Vehicle>(`/vehicles/${id}/status`, null, { params: { status } }).then((r) => r.data),
};
