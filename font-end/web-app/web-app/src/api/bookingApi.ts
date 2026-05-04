import axiosClient from './axiosClient';
import type { Booking, BookingRequest } from '../types';

export const bookingApi = {
  create: (data: BookingRequest) =>
    axiosClient.post<Booking>('/bookings', data).then((r) => r.data),

  getById: (id: number) =>
    axiosClient.get<Booking>(`/bookings/${id}`).then((r) => r.data),

  getAll: (status?: string) =>
    axiosClient
      .get<Booking[]>('/bookings', { params: status ? { status } : {} })
      .then((r) => r.data),

  confirm: (id: number) =>
    axiosClient.put<Booking>(`/bookings/${id}/confirm`).then((r) => r.data),

  cancel: (id: number) =>
    axiosClient.put<Booking>(`/bookings/${id}/cancel`).then((r) => r.data),
};
