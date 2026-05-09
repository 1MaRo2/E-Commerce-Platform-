'use client';

import { useState, useEffect } from 'react';
import api from '@/lib/api';
import { useAuthStore } from '@/store/authStore';
import { BarChart, TrendingUp, DollarSign, ShoppingCart, Users, Package, ArrowUp, ArrowDown } from 'lucide-react';

export default function AdminDashboardPage() {
  const [stats, setStats] = useState({
    totalRevenue: 0,
    totalOrders: 0,
    totalProducts: 0,
    totalUsers: 0,
    revenueChange: 0,
    ordersChange: 0,
  });
  const [recentOrders, setRecentOrders] = useState<any[]>([]);
  const [topProducts, setTopProducts] = useState<any[]>([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    fetchDashboardData();
  }, []);

  const fetchDashboardData = async () => {
    try {
      const [ordersRes] = await Promise.all([
        api.get('/admin/orders?page=0&size=5'),
      ]);

      setRecentOrders(ordersRes.data.content || []);

      setStats({
        totalRevenue: ordersRes.data.content?.reduce((sum: number, o: any) => sum + o.total, 0) || 0,
        totalOrders: ordersRes.data.totalElements || 0,
        totalProducts: 0,
        totalUsers: 0,
        revenueChange: 12.5,
        ordersChange: 8.2,
      });
    } catch (error) {
      console.error('Failed to fetch dashboard data:', error);
    } finally {
      setLoading(false);
    }
  };

  if (loading) {
    return <div className="container mx-auto px-4 py-8 text-center">Loading dashboard...</div>;
  }

  return (
    <div className="container mx-auto px-4 py-8">
      <h1 className="text-3xl font-bold mb-8">Dashboard</h1>

      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6 mb-8">
        <div className="card p-6">
          <div className="flex items-center justify-between mb-4">
            <div className="w-12 h-12 bg-green-100 rounded-lg flex items-center justify-center">
              <DollarSign className="w-6 h-6 text-green-600" />
            </div>
            <span className="flex items-center text-green-600 text-sm font-medium">
              <ArrowUp className="w-4 h-4" /> {stats.revenueChange}%
            </span>
          </div>
          <p className="text-2xl font-bold">${stats.totalRevenue.toFixed(2)}</p>
          <p className="text-sm text-gray-500 mt-1">Total Revenue</p>
        </div>

        <div className="card p-6">
          <div className="flex items-center justify-between mb-4">
            <div className="w-12 h-12 bg-blue-100 rounded-lg flex items-center justify-center">
              <ShoppingCart className="w-6 h-6 text-blue-600" />
            </div>
            <span className="flex items-center text-green-600 text-sm font-medium">
              <ArrowUp className="w-4 h-4" /> {stats.ordersChange}%
            </span>
          </div>
          <p className="text-2xl font-bold">{stats.totalOrders}</p>
          <p className="text-sm text-gray-500 mt-1">Total Orders</p>
        </div>

        <div className="card p-6">
          <div className="flex items-center justify-between mb-4">
            <div className="w-12 h-12 bg-purple-100 rounded-lg flex items-center justify-center">
              <Package className="w-6 h-6 text-purple-600" />
            </div>
          </div>
          <p className="text-2xl font-bold">{stats.totalProducts}</p>
          <p className="text-sm text-gray-500 mt-1">Products</p>
        </div>

        <div className="card p-6">
          <div className="flex items-center justify-between mb-4">
            <div className="w-12 h-12 bg-yellow-100 rounded-lg flex items-center justify-center">
              <Users className="w-6 h-6 text-yellow-600" />
            </div>
          </div>
          <p className="text-2xl font-bold">{stats.totalUsers}</p>
          <p className="text-sm text-gray-500 mt-1">Users</p>
        </div>
      </div>

      <div className="grid lg:grid-cols-2 gap-6">
        <div className="card p-6">
          <h2 className="text-xl font-bold mb-4">Recent Orders</h2>
          {recentOrders.length === 0 ? (
            <p className="text-gray-500 text-center py-8">No orders yet</p>
          ) : (
            <div className="space-y-3">
              {recentOrders.map((order) => (
                <div key={order.id} className="flex items-center justify-between py-2 border-b last:border-0">
                  <div>
                    <p className="font-medium">Order #{order.id}</p>
                    <p className="text-sm text-gray-500">
                      {new Date(order.createdAt).toLocaleDateString()}
                    </p>
                  </div>
                  <div className="text-right">
                    <p className="font-semibold">${order.total.toFixed(2)}</p>
                    <span
                      className={`text-xs px-2 py-0.5 rounded-full ${
                        order.status === 'DELIVERED'
                          ? 'bg-green-100 text-green-700'
                          : order.status === 'PENDING'
                          ? 'bg-yellow-100 text-yellow-700'
                          : 'bg-blue-100 text-blue-700'
                      }`}
                    >
                      {order.status}
                    </span>
                  </div>
                </div>
              ))}
            </div>
          )}
        </div>

        <div className="card p-6">
          <h2 className="text-xl font-bold mb-4">Quick Actions</h2>
          <div className="grid grid-cols-2 gap-4">
            <a href="/admin/products" className="p-4 border rounded-lg hover:bg-gray-50 transition-colors text-center">
              <Package className="w-8 h-8 mx-auto text-primary-600 mb-2" />
              <p className="font-medium">Manage Products</p>
            </a>
            <a href="/admin/orders" className="p-4 border rounded-lg hover:bg-gray-50 transition-colors text-center">
              <ShoppingCart className="w-8 h-8 mx-auto text-blue-600 mb-2" />
              <p className="font-medium">Manage Orders</p>
            </a>
            <a href="/admin/coupons" className="p-4 border rounded-lg hover:bg-gray-50 transition-colors text-center">
              <BarChart className="w-8 h-8 mx-auto text-green-600 mb-2" />
              <p className="font-medium">Manage Coupons</p>
            </a>
            <a href="/products" className="p-4 border rounded-lg hover:bg-gray-50 transition-colors text-center">
              <TrendingUp className="w-8 h-8 mx-auto text-purple-600 mb-2" />
              <p className="font-medium">View Store</p>
            </a>
          </div>
        </div>
      </div>
    </div>
  );
}
