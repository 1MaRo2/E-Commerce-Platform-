import Link from 'next/link';
import { ShoppingBag, Wallet, Zap, Shield } from 'lucide-react';

export default function HomePage() {
  return (
    <div className="container mx-auto px-4 py-8">
      <section className="text-center py-16 md:py-24">
        <h1 className="text-4xl md:text-6xl font-bold text-gray-900 mb-6">
          Welcome to <span className="text-primary-600">MicroMart</span>
        </h1>
        <p className="text-xl text-gray-600 mb-8 max-w-2xl mx-auto">
          Your one-stop shop for products and microtransactions. Buy physical goods, digital items, and top up your wallet for seamless small purchases.
        </p>
        <div className="flex gap-4 justify-center">
          <Link href="/products" className="btn-primary text-lg px-8 py-3">
            Browse Products
          </Link>
          <Link href="/register" className="btn-outline text-lg px-8 py-3">
            Get Started
          </Link>
        </div>
      </section>

      <section className="grid md:grid-cols-4 gap-6 py-12">
        <div className="card p-6 text-center">
          <ShoppingBag className="w-10 h-10 text-primary-600 mx-auto mb-4" />
          <h3 className="text-lg font-semibold mb-2">Shop Products</h3>
          <p className="text-gray-600">Browse and buy physical and digital products</p>
        </div>
        <div className="card p-6 text-center">
          <Wallet className="w-10 h-10 text-primary-600 mx-auto mb-4" />
          <h3 className="text-lg font-semibold mb-2">Wallet System</h3>
          <p className="text-gray-600">Top up your balance for instant microtransactions</p>
        </div>
        <div className="card p-6 text-center">
          <Zap className="w-10 h-10 text-primary-600 mx-auto mb-4" />
          <h3 className="text-lg font-semibold mb-2">Microtransactions</h3>
          <p className="text-gray-600">Buy digital items, tips, and premium features</p>
        </div>
        <div className="card p-6 text-center">
          <Shield className="w-10 h-10 text-primary-600 mx-auto mb-4" />
          <h3 className="text-lg font-semibold mb-2">Secure Payments</h3>
          <p className="text-gray-600">Powered by Stripe for safe transactions</p>
        </div>
      </section>
    </div>
  );
}
