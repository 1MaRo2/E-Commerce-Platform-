'use client';

import { useState, useEffect } from 'react';
import { useRouter } from 'next/navigation';
import api from '@/lib/api';
import { useAuthStore } from '@/store/authStore';
import { User, Mail, Wallet, Shield, Package, Heart, Store, ArrowRight, Save } from 'lucide-react';
import Link from 'next/link';

export default function ProfilePage() {
  const router = useRouter();
  const { user, setUser } = useAuthStore();
  const [isEditing, setIsEditing] = useState(false);
  const [firstName, setFirstName] = useState(user?.firstName || '');
  const [lastName, setLastName] = useState(user?.lastName || '');
  const [hasSellerProfile, setHasSellerProfile] = useState(false);
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);

  useEffect(() => {
    checkSellerProfile();
  }, []);

  const checkSellerProfile = async () => {
    try {
      await api.get('/sellers/me');
      setHasSellerProfile(true);
    } catch {
      setHasSellerProfile(false);
    } finally {
      setLoading(false);
    }
  };

  const handleSave = async () => {
    setSaving(true);
    try {
      await api.put('/users/profile', { firstName, lastName });
      setUser({ ...user!, firstName, lastName });
      setIsEditing(false);
    } catch (error) {
      console.error('Failed to update profile:', error);
    } finally {
      setSaving(false);
    }
  };

  if (!user) {
    router.push('/login');
    return null;
  }

  if (loading) {
    return <div className="container mx-auto px-4 py-16 text-center">Loading...</div>;
  }

  return (
    <div className="container mx-auto px-4 py-8 max-w-4xl">
      <h1 className="text-3xl font-bold mb-8">My Profile</h1>

      <div className="grid md:grid-cols-3 gap-6">
        <div className="card p-6">
          <div className="flex items-center gap-4 mb-6">
            <div className="w-16 h-16 bg-primary-100 rounded-full flex items-center justify-center">
              <User className="w-8 h-8 text-primary-600" />
            </div>
            <div>
              <h2 className="font-bold">
                {user.firstName} {user.lastName}
              </h2>
              <p className="text-sm text-gray-500">{user.email}</p>
            </div>
          </div>

          <div className="space-y-4">
            <div className="flex items-center gap-3 p-3 bg-gray-50 rounded-lg">
              <Mail className="w-5 h-5 text-gray-400" />
              <div>
                <p className="text-sm text-gray-500">Email</p>
                <p className="font-medium">{user.email}</p>
              </div>
            </div>
            <div className="flex items-center gap-3 p-3 bg-gray-50 rounded-lg">
              <Wallet className="w-5 h-5 text-gray-400" />
              <div>
                <p className="text-sm text-gray-500">Wallet Balance</p>
                <p className="font-medium">${user.walletBalance.toFixed(2)}</p>
              </div>
            </div>
            <div className="flex items-center gap-3 p-3 bg-gray-50 rounded-lg">
              <Shield className="w-5 h-5 text-gray-400" />
              <div>
                <p className="text-sm text-gray-500">Role</p>
                <p className="font-medium capitalize">{user.role.toLowerCase()}</p>
              </div>
            </div>
          </div>

          <button
            onClick={() => setIsEditing(!isEditing)}
            className="btn-primary w-full mt-6 flex items-center justify-center gap-2"
          >
            <Save className="w-4 h-4" />
            {isEditing ? 'Save Changes' : 'Edit Profile'}
          </button>
        </div>

        <div className="md:col-span-2 space-y-6">
          {isEditing && (
            <div className="card p-6">
              <h2 className="text-xl font-bold mb-4">Edit Profile</h2>
              <div className="grid md:grid-cols-2 gap-4">
                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-1">First Name</label>
                  <input
                    type="text"
                    value={firstName}
                    onChange={(e) => setFirstName(e.target.value)}
                    className="input-field"
                  />
                </div>
                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-1">Last Name</label>
                  <input
                    type="text"
                    value={lastName}
                    onChange={(e) => setLastName(e.target.value)}
                    className="input-field"
                  />
                </div>
              </div>
            </div>
          )}

          <div className="grid md:grid-cols-2 gap-4">
            <Link href="/orders" className="card p-6 hover:shadow-md transition-shadow block">
              <div className="flex items-center gap-3">
                <Package className="w-6 h-6 text-primary-600" />
                <div>
                  <h3 className="font-semibold">My Orders</h3>
                  <p className="text-sm text-gray-500">View order history</p>
                </div>
              </div>
              <ArrowRight className="w-5 h-5 text-gray-400 ml-auto" />
            </Link>

            <Link href="/wishlist" className="card p-6 hover:shadow-md transition-shadow block">
              <div className="flex items-center gap-3">
                <Heart className="w-6 h-6 text-red-500" />
                <div>
                  <h3 className="font-semibold">My Wishlist</h3>
                  <p className="text-sm text-gray-500">Saved items</p>
                </div>
              </div>
              <ArrowRight className="w-5 h-5 text-gray-400 ml-auto" />
            </Link>

            <Link href="/wallet" className="card p-6 hover:shadow-md transition-shadow block">
              <div className="flex items-center gap-3">
                <Wallet className="w-6 h-6 text-green-600" />
                <div>
                  <h3 className="font-semibold">Wallet</h3>
                  <p className="text-sm text-gray-500">Balance & transactions</p>
                </div>
              </div>
              <ArrowRight className="w-5 h-5 text-gray-400 ml-auto" />
            </Link>

            {!hasSellerProfile ? (
              <Link href="/become-seller" className="card p-6 hover:shadow-md transition-shadow block">
                <div className="flex items-center gap-3">
                  <Store className="w-6 h-6 text-purple-600" />
                  <div>
                    <h3 className="font-semibold">Become a Seller</h3>
                    <p className="text-sm text-gray-500">Open your store</p>
                  </div>
                </div>
                <ArrowRight className="w-5 h-5 text-gray-400 ml-auto" />
              </Link>
            ) : (
              <Link href="/store/me" className="card p-6 hover:shadow-md transition-shadow block">
                <div className="flex items-center gap-3">
                  <Store className="w-6 h-6 text-purple-600" />
                  <div>
                    <h3 className="font-semibold">My Store</h3>
                    <p className="text-sm text-gray-500">Manage your storefront</p>
                  </div>
                </div>
                <ArrowRight className="w-5 h-5 text-gray-400 ml-auto" />
              </Link>
            )}
          </div>
        </div>
      </div>
    </div>
  );
}
