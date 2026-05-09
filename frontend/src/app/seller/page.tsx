'use client';

import { useState, useEffect } from 'react';
import { useRouter } from 'next/navigation';
import Link from 'next/link';
import api from '@/lib/api';
import { useAuthStore } from '@/store/authStore';
import { Store, Package, Plus, Edit, Trash2, DollarSign, ShoppingBag, Image, X, Loader2, BarChart3, TrendingUp, TrendingDown } from 'lucide-react';
import type { Product, Order, PageResponse } from '@/types';

interface SellerProfile {
  id: number;
  storeName: string;
  description: string;
  logoUrl: string;
  verified: boolean;
  totalSales: number;
}

interface AnalyticsData {
  totalProducts: number;
  totalOrders: number;
  totalRevenue: number;
  ordersByStatus: Record<string, number>;
  monthlyRevenue: { month: string; revenue: number }[];
  topProducts: { id: number; name: string; totalSold: number; totalRevenue: number }[];
}

export default function SellerDashboard() {
  const { user, isAuthenticated } = useAuthStore();
  const router = useRouter();
  const [seller, setSeller] = useState<SellerProfile | null>(null);
  const [products, setProducts] = useState<Product[]>([]);
  const [loading, setLoading] = useState(true);
  const [activeTab, setActiveTab] = useState<'products' | 'orders' | 'analytics'>('products');

  const [showForm, setShowForm] = useState(false);
  const [editingProduct, setEditingProduct] = useState<Product | null>(null);
  const [formData, setFormData] = useState({
    name: '',
    description: '',
    price: '',
    stock: '',
    categoryId: '',
    isDigital: false,
  });
  const [formError, setFormError] = useState('');
  const [imageFiles, setImageFiles] = useState<File[]>([]);
  const [imagePreviews, setImagePreviews] = useState<string[]>([]);
  const [uploading, setUploading] = useState(false);

  const [orders, setOrders] = useState<Order[]>([]);
  const [ordersLoading, setOrdersLoading] = useState(false);
  const [ordersPage, setOrdersPage] = useState(0);
  const [ordersTotalPages, setOrdersTotalPages] = useState(0);

  const [analytics, setAnalytics] = useState<AnalyticsData | null>(null);
  const [analyticsLoading, setAnalyticsLoading] = useState(false);

  useEffect(() => {
    if (!isAuthenticated) {
      router.push('/login');
      return;
    }
    if (user?.role !== 'SELLER') {
      router.push('/become-seller');
      return;
    }
    fetchSellerData();
  }, [isAuthenticated, user]);

  useEffect(() => {
    if (activeTab === 'orders') {
      fetchOrders();
    }
    if (activeTab === 'analytics') {
      fetchAnalytics();
    }
  }, [activeTab, ordersPage]);

  const fetchSellerData = async () => {
    try {
      const [sellerRes, productsRes] = await Promise.all([
        api.get('/sellers/me'),
        api.get('/seller/products'),
      ]);
      setSeller(sellerRes.data);
      setProducts(productsRes.data.content || []);
    } catch (err) {
      router.push('/become-seller');
    } finally {
      setLoading(false);
    }
  };

  const fetchOrders = async () => {
    setOrdersLoading(true);
    try {
      const res = await api.get(`/seller/orders?page=${ordersPage}&size=20`);
      const data: PageResponse<Order> = res.data;
      setOrders(data.content);
      setOrdersTotalPages(data.totalPages);
    } catch (err) {
      console.error('Failed to fetch orders:', err);
    } finally {
      setOrdersLoading(false);
    }
  };

  const fetchAnalytics = async () => {
    setAnalyticsLoading(true);
    try {
      const res = await api.get('/seller/analytics');
      setAnalytics(res.data);
    } catch (err) {
      console.error('Failed to fetch analytics:', err);
    } finally {
      setAnalyticsLoading(false);
    }
  };

  const openCreateForm = () => {
    setEditingProduct(null);
    setFormData({ name: '', description: '', price: '', stock: '', categoryId: '', isDigital: false });
    setImageFiles([]);
    setImagePreviews([]);
    setShowForm(true);
    setFormError('');
  };

  const openEditForm = (product: Product) => {
    setEditingProduct(product);
    setFormData({
      name: product.name,
      description: product.description || '',
      price: product.price.toString(),
      stock: product.stock.toString(),
      categoryId: product.category?.id?.toString() || '',
      isDigital: product.isDigital,
    });
    setImageFiles([]);
    setImagePreviews(product.images || []);
    setShowForm(true);
    setFormError('');
  };

  const handleImageSelect = (e: React.ChangeEvent<HTMLInputElement>) => {
    const files = Array.from(e.target.files || []);
    setImageFiles((prev) => [...prev, ...files]);
    files.forEach((file) => {
      const reader = new FileReader();
      reader.onload = (ev) => {
        const result = ev.target?.result;
        if (result) {
          setImagePreviews((prev) => [...prev, result as string]);
        }
      };
      reader.readAsDataURL(file);
    });
  };

  const removeImage = (index: number) => {
    setImageFiles((prev) => prev.filter((_, i) => i !== index));
    setImagePreviews((prev) => prev.filter((_, i) => i !== index));
  };

  const uploadImages = async (): Promise<string[]> => {
    if (imageFiles.length === 0) return imagePreviews.filter((url) => url.startsWith('http'));

    setUploading(true);
    try {
      const uploadedUrls = [...imagePreviews.filter((url) => url.startsWith('http'))];
      for (const file of imageFiles) {
        const formData = new FormData();
        formData.append('file', file);
        const res = await api.post('/upload/product-image', formData, {
          headers: { 'Content-Type': 'multipart/form-data' },
        });
        uploadedUrls.push(res.data.url);
      }
      return uploadedUrls;
    } finally {
      setUploading(false);
    }
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setFormError('');

    try {
      const imageUrls = await uploadImages();
      const payload = {
        name: formData.name,
        description: formData.description,
        price: parseFloat(formData.price),
        stock: parseInt(formData.stock),
        categoryId: formData.categoryId ? parseInt(formData.categoryId) : null,
        digital: formData.isDigital,
        images: imageUrls,
      };

      if (editingProduct) {
        await api.put(`/seller/products/${editingProduct.id}`, payload);
      } else {
        await api.post('/seller/products', payload);
      }

      setShowForm(false);
      fetchSellerData();
    } catch (err: any) {
      setFormError(err.response?.data?.message || 'Failed to save product');
    }
  };

  const handleDelete = async (id: number) => {
    if (!confirm('Are you sure you want to delete this product?')) return;
    try {
      await api.delete(`/seller/products/${id}`);
      fetchSellerData();
    } catch (err: any) {
      alert(err.response?.data?.message || 'Failed to delete product');
    }
  };

  const updateOrderStatus = async (orderId: number, status: Order['status']) => {
    try {
      await api.put(`/seller/orders/${orderId}/status`, { status });
      fetchOrders();
    } catch (err) {
      console.error('Failed to update order status:', err);
    }
  };

  const getStatusColor = (status: Order['status']) => {
    const colors: Record<string, string> = {
      PENDING: 'bg-yellow-100 text-yellow-700',
      PROCESSING: 'bg-blue-100 text-blue-700',
      SHIPPED: 'bg-purple-100 text-purple-700',
      DELIVERED: 'bg-green-100 text-green-700',
      CANCELLED: 'bg-red-100 text-red-700',
      REFUNDED: 'bg-gray-100 text-gray-700',
    };
    return colors[status] || 'bg-gray-100 text-gray-700';
  };

  if (loading) {
    return <div className="container mx-auto px-4 py-16 text-center">Loading dashboard...</div>;
  }

  if (!user || user.role !== 'SELLER') {
    return <div className="container mx-auto px-4 py-16 text-center">Redirecting...</div>;
  }

  const maxRevenue = analytics?.monthlyRevenue?.length
    ? Math.max(...analytics.monthlyRevenue.map((m) => m.revenue))
    : 0;

  const maxStatusCount = analytics?.ordersByStatus
    ? Math.max(...Object.values(analytics.ordersByStatus), 1)
    : 1;

  return (
    <div className="container mx-auto px-4 py-8">
      <div className="flex items-center justify-between mb-8">
        <div>
          <h1 className="text-3xl font-bold">Seller Dashboard</h1>
          {seller && (
            <p className="text-gray-600 mt-1">
              {seller.storeName}
              {seller.verified && <span className="ml-2 text-xs bg-blue-100 text-blue-700 px-2 py-0.5 rounded-full">Verified</span>}
            </p>
          )}
        </div>
        <div className="flex items-center gap-4">
          {seller && (
            <Link href={`/store/${seller.storeName}`} className="btn-outline flex items-center gap-2">
              <Store className="w-4 h-4" /> View Store
            </Link>
          )}
          <button onClick={openCreateForm} className="btn-primary flex items-center gap-2">
            <Plus className="w-4 h-4" /> Add Product
          </button>
        </div>
      </div>

      {seller && (
        <div className="grid grid-cols-1 md:grid-cols-3 gap-6 mb-8">
          <div className="card p-6">
            <div className="flex items-center gap-3">
              <div className="w-10 h-10 bg-blue-100 rounded-full flex items-center justify-center">
                <ShoppingBag className="w-5 h-5 text-blue-600" />
              </div>
              <div>
                <p className="text-2xl font-bold">{products.length}</p>
                <p className="text-sm text-gray-500">Products</p>
              </div>
            </div>
          </div>
          <div className="card p-6">
            <div className="flex items-center gap-3">
              <div className="w-10 h-10 bg-green-100 rounded-full flex items-center justify-center">
                <DollarSign className="w-5 h-5 text-green-600" />
              </div>
              <div>
                <p className="text-2xl font-bold">{seller.totalSales}</p>
                <p className="text-sm text-gray-500">Total Sales</p>
              </div>
            </div>
          </div>
          <div className="card p-6">
            <div className="flex items-center gap-3">
              <div className="w-10 h-10 bg-purple-100 rounded-full flex items-center justify-center">
                <Store className="w-5 h-5 text-purple-600" />
              </div>
              <div>
                <p className="text-sm font-medium text-gray-900">{seller.storeName}</p>
                <p className="text-sm text-gray-500">{seller.verified ? 'Verified Seller' : 'Unverified'}</p>
              </div>
            </div>
          </div>
        </div>
      )}

      <div className="flex gap-4 mb-6 border-b border-gray-200">
        <button
          onClick={() => setActiveTab('products')}
          className={`pb-3 px-1 text-sm font-medium border-b-2 transition-colors ${
            activeTab === 'products'
              ? 'border-primary-600 text-primary-600'
              : 'border-transparent text-gray-500 hover:text-gray-700'
          }`}
        >
          Products
        </button>
        <button
          onClick={() => setActiveTab('orders')}
          className={`pb-3 px-1 text-sm font-medium border-b-2 transition-colors ${
            activeTab === 'orders'
              ? 'border-primary-600 text-primary-600'
              : 'border-transparent text-gray-500 hover:text-gray-700'
          }`}
        >
          Orders
        </button>
        <button
          onClick={() => setActiveTab('analytics')}
          className={`pb-3 px-1 text-sm font-medium border-b-2 transition-colors ${
            activeTab === 'analytics'
              ? 'border-primary-600 text-primary-600'
              : 'border-transparent text-gray-500 hover:text-gray-700'
          }`}
        >
          <BarChart3 className="w-4 h-4 inline-block mr-1" />
          Analytics
        </button>
      </div>

      {showForm && (
        <div className="fixed inset-0 bg-black/50 flex items-center justify-center z-50 p-4">
          <div className="bg-white rounded-xl p-6 w-full max-w-lg max-h-[90vh] overflow-y-auto">
            <h2 className="text-xl font-bold mb-4">{editingProduct ? 'Edit Product' : 'Add Product'}</h2>
            {formError && (
              <div className="bg-red-50 text-red-600 p-3 rounded-lg mb-4 text-sm">{formError}</div>
            )}
            <form onSubmit={handleSubmit} className="space-y-4">
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Product Name *</label>
                <input type="text" value={formData.name} onChange={(e) => setFormData({ ...formData, name: e.target.value })}
                  className="input-field" required />
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Description</label>
                <textarea value={formData.description} onChange={(e) => setFormData({ ...formData, description: e.target.value })}
                  className="input-field" rows={3} />
              </div>
              <div className="grid grid-cols-2 gap-4">
                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-1">Price *</label>
                  <input type="number" step="0.01" min="0" value={formData.price}
                    onChange={(e) => setFormData({ ...formData, price: e.target.value })} className="input-field" required />
                </div>
                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-1">Stock *</label>
                  <input type="number" min="0" value={formData.stock}
                    onChange={(e) => setFormData({ ...formData, stock: e.target.value })} className="input-field" required />
                </div>
              </div>
              <div className="flex items-center gap-2">
                <input type="checkbox" id="isDigital" checked={formData.isDigital}
                  onChange={(e) => setFormData({ ...formData, isDigital: e.target.checked })}
                  className="w-4 h-4 text-primary-600 rounded border-gray-300" />
                <label htmlFor="isDigital" className="text-sm font-medium text-gray-700">Digital Product</label>
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Product Images</label>
                <div className="flex flex-wrap gap-2 mb-2">
                  {imagePreviews.map((url, idx) => (
                    <div key={idx} className="relative w-20 h-20 rounded-lg overflow-hidden border border-gray-200">
                      <img src={url} alt={`Preview ${idx}`} className="w-full h-full object-cover" />
                      <button type="button" onClick={() => removeImage(idx)}
                        className="absolute top-0.5 right-0.5 bg-red-500 text-white rounded-full p-0.5">
                        <X className="w-3 h-3" />
                      </button>
                    </div>
                  ))}
                  <label className="w-20 h-20 rounded-lg border-2 border-dashed border-gray-300 flex flex-col items-center justify-center cursor-pointer hover:border-primary-400">
                    <Image className="w-5 h-5 text-gray-400" />
                    <span className="text-xs text-gray-400 mt-1">Add</span>
                    <input type="file" accept="image/*" multiple onChange={handleImageSelect} className="hidden" />
                  </label>
                </div>
              </div>
              <div className="flex gap-3 pt-2">
                <button type="submit" disabled={uploading} className="btn-primary flex-1 py-2 disabled:opacity-50 flex items-center justify-center gap-2">
                  {uploading && <Loader2 className="w-4 h-4 animate-spin" />}
                  {editingProduct ? 'Update Product' : 'Create Product'}
                </button>
                <button type="button" onClick={() => setShowForm(false)} className="btn-outline flex-1 py-2">Cancel</button>
              </div>
            </form>
          </div>
        </div>
      )}

      {activeTab === 'products' && (
        <div className="card">
          <div className="p-4 border-b border-gray-200">
            <h2 className="text-lg font-semibold">Your Products</h2>
          </div>
          {products.length === 0 ? (
            <div className="p-8 text-center text-gray-500">
              <Package className="w-12 h-12 mx-auto mb-3 text-gray-300" />
              <p>No products yet</p>
              <button onClick={openCreateForm} className="btn-primary mt-4">Add Your First Product</button>
            </div>
          ) : (
            <div className="overflow-x-auto">
              <table className="w-full">
                <thead className="bg-gray-50">
                  <tr>
                    <th className="px-4 py-3 text-left text-sm font-medium text-gray-500">Product</th>
                    <th className="px-4 py-3 text-left text-sm font-medium text-gray-500">Price</th>
                    <th className="px-4 py-3 text-left text-sm font-medium text-gray-500">Stock</th>
                    <th className="px-4 py-3 text-left text-sm font-medium text-gray-500">Status</th>
                    <th className="px-4 py-3 text-right text-sm font-medium text-gray-500">Actions</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-gray-200">
                  {products.map((product) => (
                    <tr key={product.id} className="hover:bg-gray-50">
                      <td className="px-4 py-3">
                        <div className="flex items-center gap-3">
                          <div className="w-10 h-10 bg-gray-100 rounded flex items-center justify-center text-xs text-gray-400">
                            {product.images?.[0] ? (
                              <img src={product.images[0]} alt={product.name} className="w-full h-full object-cover rounded" />
                            ) : (
                              <Package className="w-5 h-5" />
                            )}
                          </div>
                          <div>
                            <p className="font-medium text-gray-900">{product.name}</p>
                            {product.category && (
                              <p className="text-xs text-gray-500">{product.category.name}</p>
                            )}
                          </div>
                        </div>
                      </td>
                      <td className="px-4 py-3 text-sm">${product.price.toFixed(2)}</td>
                      <td className="px-4 py-3 text-sm">{product.stock}</td>
                      <td className="px-4 py-3">
                        <span className={`text-xs px-2 py-1 rounded-full ${product.active ? 'bg-green-100 text-green-700' : 'bg-red-100 text-red-700'}`}>
                          {product.active ? 'Active' : 'Inactive'}
                        </span>
                      </td>
                      <td className="px-4 py-3 text-right">
                        <div className="flex items-center justify-end gap-2">
                          <button onClick={() => openEditForm(product)} className="p-1 text-gray-400 hover:text-primary-600">
                            <Edit className="w-4 h-4" />
                          </button>
                          <button onClick={() => handleDelete(product.id)} className="p-1 text-gray-400 hover:text-red-600">
                            <Trash2 className="w-4 h-4" />
                          </button>
                        </div>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </div>
      )}

      {activeTab === 'orders' && (
        <div className="card">
          <div className="p-4 border-b border-gray-200">
            <h2 className="text-lg font-semibold">Order Management</h2>
          </div>
          {ordersLoading ? (
            <div className="p-8 text-center text-gray-500">Loading orders...</div>
          ) : orders.length === 0 ? (
            <div className="p-8 text-center text-gray-500">
              <ShoppingBag className="w-12 h-12 mx-auto mb-3 text-gray-300" />
              <p>No orders for your products yet</p>
            </div>
          ) : (
            <>
              <div className="overflow-x-auto">
                <table className="w-full">
                  <thead className="bg-gray-50">
                    <tr>
                      <th className="px-4 py-3 text-left text-sm font-medium text-gray-500">Order ID</th>
                      <th className="px-4 py-3 text-left text-sm font-medium text-gray-500">Date</th>
                      <th className="px-4 py-3 text-left text-sm font-medium text-gray-500">Items</th>
                      <th className="px-4 py-3 text-left text-sm font-medium text-gray-500">Status</th>
                      <th className="px-4 py-3 text-left text-sm font-medium text-gray-500">Total</th>
                      <th className="px-4 py-3 text-right text-sm font-medium text-gray-500">Update</th>
                    </tr>
                  </thead>
                  <tbody className="divide-y divide-gray-200">
                    {orders.map((order) => (
                      <tr key={order.id} className="hover:bg-gray-50">
                        <td className="px-4 py-3 font-medium">#{order.id}</td>
                        <td className="px-4 py-3 text-sm">
                          {new Date(order.createdAt).toLocaleDateString()}
                        </td>
                        <td className="px-4 py-3 text-sm">{order.items.length} item(s)</td>
                        <td className="px-4 py-3">
                          <span className={`text-xs px-2 py-1 rounded-full ${getStatusColor(order.status)}`}>
                            {order.status}
                          </span>
                        </td>
                        <td className="px-4 py-3 text-sm font-semibold">${order.total.toFixed(2)}</td>
                        <td className="px-4 py-3 text-right">
                          <select
                            value={order.status}
                            onChange={(e) => updateOrderStatus(order.id, e.target.value as Order['status'])}
                            className="input-field text-sm py-1 px-2"
                          >
                            <option value="PENDING">Pending</option>
                            <option value="PROCESSING">Processing</option>
                            <option value="SHIPPED">Shipped</option>
                            <option value="DELIVERED">Delivered</option>
                            <option value="CANCELLED">Cancelled</option>
                            <option value="REFUNDED">Refunded</option>
                          </select>
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
              <div className="flex justify-center gap-2 p-4 border-t border-gray-200">
                <button
                  onClick={() => setOrdersPage(Math.max(0, ordersPage - 1))}
                  disabled={ordersPage === 0}
                  className="btn-secondary disabled:opacity-50 text-sm"
                >
                  Previous
                </button>
                <span className="px-4 py-2 text-sm text-gray-600">
                  Page {ordersPage + 1} of {ordersTotalPages}
                </span>
                <button
                  onClick={() => setOrdersPage(Math.min(ordersTotalPages - 1, ordersPage + 1))}
                  disabled={ordersPage >= ordersTotalPages - 1}
                  className="btn-secondary disabled:opacity-50 text-sm"
                >
                  Next
                </button>
              </div>
            </>
          )}
        </div>
      )}

      {activeTab === 'analytics' && (
        <div>
          {analyticsLoading ? (
            <div className="text-center py-16 text-gray-500">Loading analytics...</div>
          ) : analytics ? (
            <div className="space-y-6">
              <div className="grid grid-cols-1 md:grid-cols-4 gap-4">
                <div className="card p-5">
                  <div className="flex items-center gap-3">
                    <div className="w-10 h-10 bg-blue-100 rounded-full flex items-center justify-center">
                      <Package className="w-5 h-5 text-blue-600" />
                    </div>
                    <div>
                      <p className="text-2xl font-bold">{analytics.totalProducts}</p>
                      <p className="text-xs text-gray-500">Total Products</p>
                    </div>
                  </div>
                </div>
                <div className="card p-5">
                  <div className="flex items-center gap-3">
                    <div className="w-10 h-10 bg-indigo-100 rounded-full flex items-center justify-center">
                      <ShoppingBag className="w-5 h-5 text-indigo-600" />
                    </div>
                    <div>
                      <p className="text-2xl font-bold">{analytics.totalOrders}</p>
                      <p className="text-xs text-gray-500">Total Orders</p>
                    </div>
                  </div>
                </div>
                <div className="card p-5">
                  <div className="flex items-center gap-3">
                    <div className="w-10 h-10 bg-green-100 rounded-full flex items-center justify-center">
                      <DollarSign className="w-5 h-5 text-green-600" />
                    </div>
                    <div>
                      <p className="text-2xl font-bold">${analytics.totalRevenue.toFixed(2)}</p>
                      <p className="text-xs text-gray-500">Total Revenue</p>
                    </div>
                  </div>
                </div>
                <div className="card p-5">
                  <div className="flex items-center gap-3">
                    <div className="w-10 h-10 bg-amber-100 rounded-full flex items-center justify-center">
                      <TrendingUp className="w-5 h-5 text-amber-600" />
                    </div>
                    <div>
                      <p className="text-2xl font-bold">
                        {analytics.totalOrders > 0
                          ? (analytics.totalRevenue / analytics.totalOrders).toFixed(2)
                          : '0.00'}
                      </p>
                      <p className="text-xs text-gray-500">Avg Order Value</p>
                    </div>
                  </div>
                </div>
              </div>

              <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
                <div className="card p-6">
                  <h3 className="text-lg font-semibold mb-4">Orders by Status</h3>
                  {Object.entries(analytics.ordersByStatus).length === 0 ? (
                    <p className="text-gray-500 text-sm">No orders yet</p>
                  ) : (
                    <div className="space-y-3">
                      {Object.entries(analytics.ordersByStatus).map(([status, count]) => (
                        <div key={status}>
                          <div className="flex justify-between text-sm mb-1">
                            <span className="font-medium">{status}</span>
                            <span className="text-gray-600">{count}</span>
                          </div>
                          <div className="w-full bg-gray-100 rounded-full h-2.5">
                            <div
                              className="h-2.5 rounded-full transition-all duration-500"
                              style={{
                                width: `${(count / maxStatusCount) * 100}%`,
                                backgroundColor:
                                  status === 'PENDING' ? '#eab308' :
                                  status === 'PROCESSING' ? '#3b82f6' :
                                  status === 'SHIPPED' ? '#a855f7' :
                                  status === 'DELIVERED' ? '#22c55e' :
                                  status === 'CANCELLED' ? '#ef4444' :
                                  '#6b7280',
                              }}
                            />
                          </div>
                        </div>
                      ))}
                    </div>
                  )}
                </div>

                <div className="card p-6">
                  <h3 className="text-lg font-semibold mb-4">Monthly Revenue</h3>
                  {analytics.monthlyRevenue.length === 0 ? (
                    <p className="text-gray-500 text-sm">No revenue data yet</p>
                  ) : (
                    <div className="space-y-2">
                      {analytics.monthlyRevenue.map((m) => (
                        <div key={m.month}>
                          <div className="flex justify-between text-sm mb-1">
                            <span className="text-gray-700">
                              {new Date(m.month + '-01').toLocaleDateString('en-US', { year: 'numeric', month: 'short' })}
                            </span>
                            <span className="font-semibold">${m.revenue.toFixed(2)}</span>
                          </div>
                          <div className="w-full bg-gray-100 rounded-full h-3">
                            <div
                              className="h-3 rounded-full bg-gradient-to-r from-primary-400 to-primary-600 transition-all duration-500"
                              style={{ width: maxRevenue > 0 ? `${(m.revenue / maxRevenue) * 100}%` : '0%' }}
                            />
                          </div>
                        </div>
                      ))}
                    </div>
                  )}
                </div>
              </div>

              <div className="card">
                <div className="p-4 border-b border-gray-200">
                  <h3 className="text-lg font-semibold">Top Selling Products</h3>
                </div>
                {analytics.topProducts.length === 0 ? (
                  <div className="p-8 text-center text-gray-500">
                    <Package className="w-10 h-10 mx-auto mb-2 text-gray-300" />
                    <p>No products sold yet</p>
                  </div>
                ) : (
                  <div className="overflow-x-auto">
                    <table className="w-full">
                      <thead className="bg-gray-50">
                        <tr>
                          <th className="px-4 py-3 text-left text-sm font-medium text-gray-500">Product</th>
                          <th className="px-4 py-3 text-right text-sm font-medium text-gray-500">Units Sold</th>
                          <th className="px-4 py-3 text-right text-sm font-medium text-gray-500">Revenue</th>
                        </tr>
                      </thead>
                      <tbody className="divide-y divide-gray-200">
                        {analytics.topProducts.map((p, i) => (
                          <tr key={p.id} className="hover:bg-gray-50">
                            <td className="px-4 py-3">
                              <div className="flex items-center gap-2">
                                <span className="text-xs font-bold text-gray-400 w-5">#{i + 1}</span>
                                <span className="font-medium text-gray-900">{p.name}</span>
                              </div>
                            </td>
                            <td className="px-4 py-3 text-right text-sm">{p.totalSold}</td>
                            <td className="px-4 py-3 text-right text-sm font-semibold">${p.totalRevenue.toFixed(2)}</td>
                          </tr>
                        ))}
                      </tbody>
                    </table>
                  </div>
                )}
              </div>
            </div>
          ) : (
            <div className="text-center py-16 text-gray-500">
              <BarChart3 className="w-12 h-12 mx-auto mb-3 text-gray-300" />
              <p>Failed to load analytics</p>
            </div>
          )}
        </div>
      )}
    </div>
  );
}
