import { create } from 'zustand';
import api from '@/lib/api';
import type { Cart, CartItem } from '@/types';
import { parseError, getErrorMessage } from '@/lib/errorHandler';

interface CartState {
  cart: Cart | null;
  isLoading: boolean;
  error: string | null;
  getCart: () => Promise<void>;
  addToCart: (productId: number, quantity: number) => Promise<void>;
  updateQuantity: (itemId: number, quantity: number) => Promise<void>;
  removeFromCart: (itemId: number) => Promise<void>;
  clearCart: () => Promise<void>;
  clearError: () => void;
}

export const useCartStore = create<CartState>((set, get) => ({
  cart: null,
  isLoading: false,
  error: null,

  getCart: async () => {
    set({ isLoading: true, error: null });
    try {
      const response = await api.get('/cart');
      set({ cart: response.data, isLoading: false });
    } catch (error) {
      const message = getErrorMessage(error);
      set({ error: message, isLoading: false });
    }
  },

  addToCart: async (productId, quantity) => {
    set({ error: null });
    try {
      const response = await api.post('/cart/items', { productId, quantity });
      set({ cart: response.data });
    } catch (error) {
      const message = getErrorMessage(error);
      set({ error: message });
      throw error;
    }
  },

  updateQuantity: async (itemId, quantity) => {
    set({ error: null });
    try {
      const response = await api.put(`/cart/items/${itemId}`, null, { params: { quantity } });
      set({ cart: response.data });
    } catch (error) {
      const message = getErrorMessage(error);
      set({ error: message });
      throw error;
    }
  },

  removeFromCart: async (itemId) => {
    set({ error: null });
    try {
      const response = await api.delete(`/cart/items/${itemId}`);
      set({ cart: response.data });
    } catch (error) {
      const message = getErrorMessage(error);
      set({ error: message });
      throw error;
    }
  },

  clearCart: async () => {
    set({ error: null });
    try {
      await api.delete('/cart');
      set({ cart: null });
    } catch (error) {
      const message = getErrorMessage(error);
      set({ error: message });
      throw error;
    }
  },

  clearError: () => set({ error: null }),
}));
