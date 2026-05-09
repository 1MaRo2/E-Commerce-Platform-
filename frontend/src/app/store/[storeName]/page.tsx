'use client';

import { useState, useEffect } from 'react';
import { useParams, useRouter } from 'next/navigation';
import Link from 'next/link';
import api from '@/lib/api';
import type { Product } from '@/types';
import { Store, Star, ShoppingCart, Heart } from 'lucide-react';
import { useCartStore } from '@/store/cartStore';

interface SellerProfile {
  id: number;
  storeName: string;
  description: string;
  logoUrl: string;
  verified: boolean;
  totalSales: number;
}

export default function SellerStorefrontPage() {
  const params = useParams();
  const router = useRouter();
  const { addToCart } = useCartStore();
  const storeName = params.storeName as string;

  const [seller, setSeller] = useState<SellerProfile | null>(null);
  const [products, setProducts] = useState<Product[]>([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    fetchSeller();
  }, [storeName]);

  const fetchSeller = async () => {
    try {
      const [sellerRes, productsRes] = await Promise.all([
        api.get(`/sellers/store/${storeName}`),
        api.get(`/sellers/${params.storeName}/products`),
      ]);
      setSeller(sellerRes.data);
      setProducts(productsRes.data.content || productsRes.data);
    } catch (error) {
      router.push('/products');
    } finally {
      setLoading(false);
    }
  };

  if (loading) {
    return <div className="container mx-auto px-4 py-16 text-center">Loading store...</div>;
  }

  if (!seller) {
    return <div className="container mx-auto px-4 py-16 text-center">Store not found</div>;
  }

  return (
    <div className="container mx-auto px-4 py-8">
      <div className="card mb-8 overflow-hidden">
        <div className="h-48 bg-gradient-to-r from-primary-600 to-primary-800">
          {seller.logoUrl && (
            <img src={seller.logoUrl} alt={seller.storeName} className="h-full w-full object-cover" />
          )}
        </div>
        <div className="p-6">
          <div className="flex items-center gap-4">
            <div className="w-20 h-20 bg-gray-200 rounded-full flex items-center justify-center -mt-16 border-4 border-white">
              <Store className="w-10 h-10 text-gray-400" />
            </div>
            <div>
              <div className="flex items-center gap-2">
                <h1 className="text-2xl font-bold">{seller.storeName}</h1>
                {seller.verified && (
                  <span className="bg-blue-100 text-blue-700 px-2 py-0.5 rounded-full text-xs font-medium">
                    Verified
                  </span>
                )}
              </div>
              {seller.description && (
                <p className="text-gray-600 mt-1">{seller.description}</p>
              )}
              <div className="flex items-center gap-4 mt-2 text-sm text-gray-500">
                <span>{products.length} products</span>
              </div>
            </div>
          </div>
        </div>
      </div>

      <h2 className="text-xl font-bold mb-6">Products from {seller.storeName}</h2>

      {products.length === 0 ? (
        <p className="text-gray-500 text-center py-8">No products yet</p>
      ) : (
        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-6">
          {products.map((product) => (
            <Link
              href={`/products/${product.id}`}
              key={product.id}
              className="card hover:shadow-lg transition-shadow"
            >
              <div className="aspect-square bg-gray-100 flex items-center justify-center">
                {product.images?.[0] ? (
                  <img
                    src={product.images[0]}
                    alt={product.name}
                    className="w-full h-full object-cover"
                  />
                ) : (
                  <div className="text-gray-400">No image</div>
                )}
              </div>
              <div className="p-4">
                <h3 className="font-semibold text-gray-900 truncate">{product.name}</h3>
                {product.averageRating !== null && product.averageRating > 0 && (
                  <div className="flex items-center gap-1 mt-1">
                    <Star className="w-3 h-3 fill-yellow-400 text-yellow-400" />
                    <span className="text-sm text-gray-600">{product.averageRating.toFixed(1)}</span>
                  </div>
                )}
                <div className="flex items-center justify-between mt-2">
                  <span className="text-lg font-bold text-primary-600">
                    ${product.price.toFixed(2)}
                  </span>
                </div>
              </div>
            </Link>
          ))}
        </div>
      )}
    </div>
  );
}
