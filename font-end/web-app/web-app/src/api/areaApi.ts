import axiosClient from './axiosClient';
import type { ServiceArea, VirtualStop, DashboardStats } from '../types';

export const areaApi = {
  getAreas: () =>
    axiosClient.get<ServiceArea[]>('/areas').then((r) => r.data),

  getStopsByArea: (areaId: number) =>
    axiosClient.get<VirtualStop[]>(`/areas/${areaId}/stops`).then((r) => r.data),

  getAllStops: () =>
    axiosClient.get<VirtualStop[]>('/areas/stops').then((r) => r.data),

  getDashboardStats: () =>
    axiosClient.get<DashboardStats>('/dashboard/stats').then((r) => r.data),
};
