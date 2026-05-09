'use client';

import { useState, useEffect } from 'react';
import { useParams, useRouter } from 'next/navigation';
import api from '@/lib/api';
import { useAuthStore } from '@/store/authStore';
import { useCartStore } from '@/store/cartStore';
import type { Product } from '@/types';
import { ShoppingCart, ArrowLeft, Heart } from 'lucide-react';
import Link from 'next/link';
import { ReviewSection } from '@/components/product/ReviewSection';
import { Recommendations } from '@/components/product/Recommendations';

export default function ProductDetailPage() {
  const params = useParams();
  const router = useRouter();
  const { isAuthenticated } = useAuthStore();
  const { addToCart } = useCartStore();

  const [product, setProduct] = useState<Product | null>(null);
  const [loading, setLoading] = useState(true);
  const [quantity, setQuantity] = useState(1);
  const [addingToCart, setAddingToCart] = useState(false);
  const [inWishlist, setInWishlist] = useState(false);

  useEffect(() => {
    fetchProduct();
    if (isAuthenticated) {
      checkWishlist();
    }
  }, [params.id, isAuthenticated]);

  const fetchProduct = async () => {
    try {
      const response = await api.get(`/products/${params.id}`);
      setProduct(response.data);
    } catch (error) {
      console.error('Failed to fetch product:', error);
    } finally {
      setLoading(false);
    }
  };

  const checkWishlist = async () => {
    try {
      const response = await api.get(`/wishlist/check/${params.id}`);
      setInWishlist(response.data.inWishlist);
    } catch (error) {
      console.error('Failed to check wishlist:', error);
    }
  };

  const toggleWishlist = async () => {
    if (!isAuthenticated) {
      router.push(`/login?callbackUrl=/products/${params.id}`);
      return;
    }
    try {
      if (inWishlist) {
        await api.delete(`/wishlist/${params.id}`);
      } else {
        await api.post(`/wishlist/${params.id}`);
      }
      setInWishlist(!inWishlist);
    } catch (error) {
      console.error('Failed to toggle wishlist:', error);
    }
  };

  const handleAddToCart = async () => {
    if (!isAuthenticated) {
      router.push(`/login?callbackUrl=/products/${params.id}`);
      return;
    }

    setAddingToCart(true);
    try {
      await addToCart(Number(params.id), quantity);
    } catch (error) {
      console.error('Failed to add to cart:', error);
    } finally {
      setAddingToCart(false);
    }
  };

  if (loading) {
    return <div className="container mx-auto px-4 py-8 text-center">Loading...</div>;
  }

  if (!product) {
    return (
      <div className="container mx-auto px-4 py-8 text-center">
        Product not found
      </div>
    );
  }

  return (
    <div className="container mx-auto px-4 py-8">
      <Link href="/products" className="flex items-center gap-2 text-gray-600 hover:text-primary-600 mb-6">
        <ArrowLeft className="w-4 h-4" /> Back to Products
      </Link>

      <div className="grid md:grid-cols-2 gap-8">
        <div className="card">
          <div className="aspect-square bg-gray-100 flex items-center justify-center">
            {product.images?.[0] ? (
              <img
                src={product.images[0]}
                alt={product.name}
                className="w-full h-full object-cover"
              />
            ) : (
              <div className="text-gray-400 text-lg">No image available</div>
            )}
          </div>
        </div>

        <div>
          <div className="flex items-center justify-between mb-2">
            <h1 className="text-3xl font-bold text-gray-900">{product.name}</h1>
            <button
              onClick={toggleWishlist}
              className={`p-2 rounded-full border transition-colors ${
                inWishlist
                  ? 'border-red-300 bg-red-50 text-red-500'
                  : 'border-gray-300 hover:border-red-300 text-gray-400'
              }`}
            >
              <Heart className={`w-5 h-5 ${inWishlist ? 'fill-red-500' : ''}`} />
            </button>
          </div>

          {product.isDigital && (
            <span className="inline-block bg-purple-100 text-purple-700 px-3 py-1 rounded-full text-sm mb-4">
              Digital Product
            </span>
          )}

          <p className="text-3xl font-bold text-primary-600 mb-6">
            ${product.price.toFixed(2)}
          </p>

          <p className="text-gray-600 mb-6">{product.description}</p>

          {product.category && (
            <p className="text-sm text-gray-500 mb-4">
              Category: <span className="text-gray-700">{product.category.name}</span>
            </p>
          )}

          {product.seller && (
            <Link
              href={`/store/${product.seller.storeName}`}
              className="flex items-center gap-2 text-sm text-primary-600 hover:text-primary-700 mb-4"
            >
              <span>Store: {product.seller.storeName}</span>
              {product.seller.verified && (
                <span className="bg-blue-100 text-blue-700 px-1.5 py-0.5 rounded text-xs">Verified</span>
              )}
            </Link>
          )}

          <p className="text-sm mb-6">
            Stock:{' '}
            <span className={product.stock > 0 ? 'text-green-600' : 'text-red-600'}>
              {product.stock > 0 ? `${product.stock} available` : 'Out of stock'}
            </span>
          </p>

          <div className="flex items-center gap-4 mb-6">
            <label className="text-gray-700 font-medium">Quantity:</label>
            <div className="flex items-center gap-2">
              <button
                onClick={() => setQuantity(Math.max(1, quantity - 1))}
                className="w-10 h-10 rounded-lg bg-gray-200 hover:bg-gray-300 flex items-center justify-center"
              >
                -
              </button>
              <span className="w-12 text-center">{quantity}</span>
              <button
                onClick={() => setQuantity(Math.min(product.stock, quantity + 1))}
                className="w-10 h-10 rounded-lg bg-gray-200 hover:bg-gray-300 flex items-center justify-center"
              >
                +
              </button>
            </div>
          </div>

          <button
            onClick={handleAddToCart}
            disabled={product.stock === 0 || addingToCart}
            className="btn-primary w-full py-3 flex items-center justify-center gap-2 disabled:opacity-50"
          >
            <ShoppingCart className="w-5 h-5" />
            {addingToCart ? 'Adding...' : 'Add to Cart'}
          </button>
        </div>
      </div>

      <ReviewSection productId={Number(params.id)} />
      <Recommendations productId={Number(params.id)} />
    </div>
  );
}
