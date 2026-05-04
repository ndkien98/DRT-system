import { create } from 'zustand';
import type { Booking } from '../types';
import { bookingApi } from '../api/bookingApi';

interface BookingStore {
  bookings: Booking[];
  currentBooking: Booking | null;
  loading: boolean;
  error: string | null;
  fetchBookings: (status?: string) => Promise<void>;
  createBooking: (data: { passengerId: number; pickupLat: number; pickupLng: number; dropoffLat: number; dropoffLng: number }) => Promise<Booking>;
  confirmBooking: (id: number) => Promise<void>;
  cancelBooking: (id: number) => Promise<void>;
  setCurrentBooking: (booking: Booking | null) => void;
  clearError: () => void;
}

export const useBookingStore = create<BookingStore>((set, get) => ({
  bookings: [],
  currentBooking: null,
  loading: false,
  error: null,

  fetchBookings: async (status) => {
    set({ loading: true, error: null });
    try {
      const bookings = await bookingApi.getAll(status);
      set({ bookings, loading: false });
    } catch (e: any) {
      set({ error: e.response?.data?.message || e.message, loading: false });
    }
  },

  createBooking: async (data) => {
    set({ loading: true, error: null });
    try {
      const booking = await bookingApi.create(data);
      set((s) => ({
        bookings: [booking, ...s.bookings],
        currentBooking: booking,
        loading: false,
      }));
      return booking;
    } catch (e: any) {
      const msg = e.response?.data?.message || e.message;
      set({ error: msg, loading: false });
      throw new Error(msg);
    }
  },

  confirmBooking: async (id) => {
    try {
      const updated = await bookingApi.confirm(id);
      set((s) => ({
        bookings: s.bookings.map((b) => (b.id === id ? updated : b)),
        currentBooking: s.currentBooking?.id === id ? updated : s.currentBooking,
      }));
    } catch (e: any) {
      set({ error: e.response?.data?.message || e.message });
    }
  },

  cancelBooking: async (id) => {
    try {
      const updated = await bookingApi.cancel(id);
      set((s) => ({
        bookings: s.bookings.map((b) => (b.id === id ? updated : b)),
        currentBooking: s.currentBooking?.id === id ? updated : s.currentBooking,
      }));
    } catch (e: any) {
      set({ error: e.response?.data?.message || e.message });
    }
  },

  setCurrentBooking: (booking) => set({ currentBooking: booking }),
  clearError: () => set({ error: null }),
}));
