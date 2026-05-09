'use client';

import Link from 'next/link';
import { usePathname } from 'next/navigation';
import { useAuthStore } from '@/store/authStore';
import { ShoppingCart, User, Wallet, LogOut, Menu, X, Package, Heart } from 'lucide-react';
import { useState, useEffect } from 'react';
import { NotificationBell } from './NotificationBell';
import { CurrencySelector } from './CurrencySelector';
import { ThemeToggle } from '@/components/theme/ThemeToggle';

export function Navbar() {
  const { user, isAuthenticated, logout } = useAuthStore();
  const pathname = usePathname();
  const [mobileMenuOpen, setMobileMenuOpen] = useState(false);

  useEffect(() => {
    setMobileMenuOpen(false);
  }, [pathname]);

  return (
    <nav className="bg-white dark:bg-gray-900 border-b border-gray-200 dark:border-gray-800 sticky top-0 z-50">
      <div className="container mx-auto px-4">
        <div className="flex items-center justify-between h-16">
          <Link href="/" className="text-xl font-bold text-primary-600 dark:text-primary-400">
            MicroMart
          </Link>

          <div className="hidden md:flex items-center gap-6">
            <Link href="/products" className="text-gray-700 dark:text-gray-300 hover:text-primary-600 dark:hover:text-primary-400 transition-colors">
              Products
            </Link>

            {isAuthenticated && (
              <>
                <Link href="/wishlist" className="text-gray-700 dark:text-gray-300 hover:text-primary-600 dark:hover:text-primary-400 transition-colors flex items-center gap-1">
                  <Heart className="w-4 h-4" />
                  Wishlist
                </Link>
                <Link href="/orders" className="text-gray-700 dark:text-gray-300 hover:text-primary-600 dark:hover:text-primary-400 transition-colors flex items-center gap-1">
                  <Package className="w-4 h-4" />
                  Orders
                </Link>
                <Link href="/wallet" className="text-gray-700 dark:text-gray-300 hover:text-primary-600 dark:hover:text-primary-400 transition-colors flex items-center gap-1">
                  <Wallet className="w-4 h-4" />
                  Wallet
                </Link>
              </>
            )}

            <Link href="/cart" className="text-gray-700 dark:text-gray-300 hover:text-primary-600 dark:hover:text-primary-400 transition-colors relative">
              <ShoppingCart className="w-5 h-5" />
            </Link>

            <NotificationBell />
            <CurrencySelector />
            <ThemeToggle />
          </div>

          <div className="hidden md:flex items-center gap-4">
            {isAuthenticated ? (
              <div className="flex items-center gap-4">
                {user?.role === 'ADMIN' && (
                  <Link href="/admin" className="text-gray-700 dark:text-gray-300 hover:text-primary-600 dark:hover:text-primary-400">
                    Admin
                  </Link>
                )}
                {user?.role === 'SELLER' && (
                  <Link href="/seller" className="text-gray-700 dark:text-gray-300 hover:text-primary-600 dark:hover:text-primary-400">
                    Seller
                  </Link>
                )}
                <Link href="/profile" className="flex items-center gap-2 text-gray-700 dark:text-gray-300 hover:text-primary-600 dark:hover:text-primary-400">
                  <User className="w-4 h-4" />
                  {user?.firstName || user?.email}
                </Link>
                <button onClick={logout} className="flex items-center gap-1 text-gray-600 dark:text-gray-400 hover:text-red-600 dark:hover:text-red-400">
                  <LogOut className="w-4 h-4" />
                  Logout
                </button>
              </div>
            ) : (
              <div className="flex items-center gap-2">
                <Link href="/login" className="btn-outline dark:border-gray-600 dark:text-gray-300">Login</Link>
                <Link href="/register" className="btn-primary">Register</Link>
              </div>
            )}
          </div>

          <button
            className="md:hidden p-2 text-gray-700 dark:text-gray-300"
            onClick={() => setMobileMenuOpen(!mobileMenuOpen)}
          >
            {mobileMenuOpen ? <X /> : <Menu />}
          </button>
        </div>

        {mobileMenuOpen && (
          <div className="md:hidden py-4 border-t border-gray-200 dark:border-gray-800">
            <div className="flex flex-col gap-3">
              <Link href="/products" className="text-gray-700 dark:text-gray-300 hover:text-primary-600 dark:hover:text-primary-400 py-2">
                Products
              </Link>
              {isAuthenticated && (
                <>
                  <Link href="/wishlist" className="text-gray-700 dark:text-gray-300 hover:text-primary-600 dark:hover:text-primary-400 py-2 flex items-center gap-2">
                    <Heart className="w-4 h-4" /> Wishlist
                  </Link>
                  <Link href="/orders" className="text-gray-700 dark:text-gray-300 hover:text-primary-600 dark:hover:text-primary-400 py-2 flex items-center gap-2">
                    <Package className="w-4 h-4" /> Orders
                  </Link>
                  <Link href="/wallet" className="text-gray-700 dark:text-gray-300 hover:text-primary-600 dark:hover:text-primary-400 py-2 flex items-center gap-2">
                    <Wallet className="w-4 h-4" /> Wallet
                  </Link>
                </>
              )}
              <Link href="/cart" className="text-gray-700 dark:text-gray-300 hover:text-primary-600 dark:hover:text-primary-400 py-2 flex items-center gap-2">
                <ShoppingCart className="w-4 h-4" /> Cart
              </Link>
              <div className="flex items-center gap-2 py-2">
                <ThemeToggle />
                <span className="text-sm text-gray-500 dark:text-gray-400">Theme</span>
              </div>
              {isAuthenticated ? (
                <>
                  {user?.role === 'ADMIN' && (
                    <Link href="/admin" className="text-gray-700 dark:text-gray-300 hover:text-primary-600 dark:hover:text-primary-400 py-2">Admin</Link>
                  )}
                  {user?.role === 'SELLER' && (
                    <Link href="/seller" className="text-gray-700 dark:text-gray-300 hover:text-primary-600 dark:hover:text-primary-400 py-2">Seller</Link>
                  )}
                  <button onClick={logout} className="text-red-600 dark:text-red-400 py-2 text-left">Logout</button>
                </>
              ) : (
                <div className="flex gap-2 pt-2">
                  <Link href="/login" className="btn-outline dark:border-gray-600 dark:text-gray-300 flex-1 text-center">Login</Link>
                  <Link href="/register" className="btn-primary flex-1 text-center">Register</Link>
                </div>
              )}
            </div>
          </div>
        )}
      </div>
    </nav>
  );
}
