'use client';

import { useState, useEffect } from 'react';
import Link from 'next/link';
import api from '@/lib/api';
import { useAuthStore } from '@/store/authStore';
import type { WishlistItem, PageResponse } from '@/types';
import { Heart, ShoppingCart, Trash2 } from 'lucide-react';
import { useCartStore } from '@/store/cartStore';

export default function WishlistPage() {
  const { isAuthenticated } = useAuthStore();
  const { addToCart } = useCartStore();
  const [items, setItems] = useState<WishlistItem[]>([]);
  const [loading, setLoading] = useState(true);
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);

  useEffect(() => {
    if (isAuthenticated) {
      fetchWishlist();
    }
  }, [isAuthenticated, page]);

  const fetchWishlist = async () => {
    try {
      const response = await api.get(`/wishlist?page=${page}&size=20`);
      const data: PageResponse<WishlistItem> = response.data;
      setItems(data.content);
      setTotalPages(data.totalPages);
    } catch (error) {
      console.error('Failed to fetch wishlist:', error);
    } finally {
      setLoading(false);
    }
  };

  const removeItem = async (productId: number) => {
    try {
      await api.delete(`/wishlist/${productId}`);
      fetchWishlist();
    } catch (error) {
      console.error('Failed to remove from wishlist:', error);
    }
  };

  const addToCartFromWishlist = async (productId: number) => {
    try {
      await addToCart(productId, 1);
    } catch (error) {
      console.error('Failed to add to cart:', error);
    }
  };

  if (!isAuthenticated) {
    return (
      <div className="container mx-auto px-4 py-16 text-center">
        <Heart className="w-16 h-16 mx-auto text-gray-400 mb-4" />
        <h2 className="text-2xl font-bold mb-2">Please sign in to view your wishlist</h2>
        <Link href="/login" className="btn-primary inline-block mt-4">
          Sign In
        </Link>
      </div>
    );
  }

  if (loading) {
    return <div className="container mx-auto px-4 py-16 text-center">Loading wishlist...</div>;
  }

  return (
    <div className="container mx-auto px-4 py-8">
      <h1 className="text-3xl font-bold mb-8">My Wishlist</h1>

      {items.length === 0 ? (
        <div className="text-center py-12">
          <Heart className="w-16 h-16 mx-auto text-gray-400 mb-4" />
          <p className="text-gray-600 mb-6">Your wishlist is empty. Save items you love!</p>
          <Link href="/products" className="btn-primary inline-block">
            Browse Products
          </Link>
        </div>
      ) : (
        <>
          <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-6">
            {items.map((item) => (
              <div key={item.id} className="card hover:shadow-lg transition-shadow">
                <Link href={`/products/${item.product.id}`} className="block">
                  <div className="aspect-square bg-gray-100 flex items-center justify-center">
                    {item.product.images?.[0] ? (
                      <img
                        src={item.product.images[0]}
                        alt={item.product.name}
                        className="w-full h-full object-cover"
                      />
                    ) : (
                      <div className="text-gray-400">No image</div>
                    )}
                  </div>
                </Link>
                <div className="p-4">
                  <Link href={`/products/${item.product.id}`}>
                    <h3 className="font-semibold text-gray-900 truncate hover:text-primary-600">
                      {item.product.name}
                    </h3>
                  </Link>
                  <p className="text-lg font-bold text-primary-600 mt-2">
                    ${item.product.price.toFixed(2)}
                  </p>
                  <div className="flex gap-2 mt-3">
                    <button
                      onClick={() => addToCartFromWishlist(item.product.id)}
                      className="btn-primary flex-1 flex items-center justify-center gap-1 text-sm py-2"
                    >
                      <ShoppingCart className="w-4 h-4" />
                      Add to Cart
                    </button>
                    <button
                      onClick={() => removeItem(item.product.id)}
                      className="text-red-500 hover:text-red-700 p-2 border border-gray-300 rounded-lg"
                    >
                      <Trash2 className="w-4 h-4" />
                    </button>
                  </div>
                </div>
              </div>
            ))}
          </div>

          <div className="flex justify-center gap-2 mt-8">
            <button
              onClick={() => setPage(Math.max(0, page - 1))}
              disabled={page === 0}
              className="btn-secondary disabled:opacity-50"
            >
              Previous
            </button>
            <span className="px-4 py-2 text-gray-600">
              Page {page + 1} of {totalPages}
            </span>
            <button
              onClick={() => setPage(Math.min(totalPages - 1, page + 1))}
              disabled={page >= totalPages - 1}
              className="btn-secondary disabled:opacity-50"
            >
              Next
            </button>
          </div>
        </>
      )}
    </div>
  );
}
