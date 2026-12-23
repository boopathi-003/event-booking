export type BookingStatus = 'PENDING' | 'CONFIRMED' | 'CANCELLED' | 'EXPIRED';

// Same shape as BookingResponse.java in the backend
export interface Booking {
  id: number;
  event: { id: number; name: string; startsAt: string; venueName: string; city: string };
  customerEmail: string;
  quantity: number;
  totalPrice: number;
  status: BookingStatus;
  createdAt: string;
  holdSecondsLeft: number | null; // null unless PENDING
}

export const STATUS_LABELS: Record<BookingStatus, string> = {
  PENDING: 'Waiting for you',
  CONFIRMED: 'Confirmed',
  CANCELLED: 'Cancelled',
  EXPIRED: 'Expired',
};
