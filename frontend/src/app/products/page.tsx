import { Suspense } from 'react';
import ProductList from './ProductList';

export default function ProductsPage() {
  return (
    <div className="container mx-auto px-4 py-8">
      <h1 className="text-3xl font-bold mb-8">All Products</h1>
      <Suspense fallback={<div className="text-center py-12">Loading products...</div>}>
        <ProductList />
      </Suspense>
    </div>
  );
}
