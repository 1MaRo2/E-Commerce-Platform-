'use client';

import { useState, useEffect } from 'react';
import api from '@/lib/api';
import { Plus, Edit, Trash2, X, Tag } from 'lucide-react';

interface Coupon {
  id: number;
  code: string;
  discountValue: number;
  discountType: string;
  minimumOrderAmount: number | null;
  maximumDiscount: number | null;
  usageLimit: number;
  usageCount: number;
  active: boolean;
  validFrom: string | null;
  validUntil: string | null;
}

export default function AdminCouponsPage() {
  const [coupons, setCoupons] = useState<Coupon[]>([]);
  const [loading, setLoading] = useState(true);
  const [showForm, setShowForm] = useState(false);
  const [editingCoupon, setEditingCoupon] = useState<Coupon | null>(null);
  const [formData, setFormData] = useState({
    code: '',
    discountValue: '',
    discountType: 'PERCENTAGE',
    minimumOrderAmount: '',
    maximumDiscount: '',
    usageLimit: '',
    validFrom: '',
    validUntil: '',
  });

  useEffect(() => {
    fetchCoupons();
  }, []);

  const fetchCoupons = async () => {
    try {
      const response = await api.get('/admin/orders');
      setCoupons(response.data.content || []);
    } catch (error) {
      console.error('Failed to fetch coupons:', error);
    } finally {
      setLoading(false);
    }
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    try {
      const payload = {
        code: formData.code.toUpperCase(),
        discountValue: parseFloat(formData.discountValue),
        discountType: formData.discountType,
        minimumOrderAmount: formData.minimumOrderAmount ? parseFloat(formData.minimumOrderAmount) : null,
        maximumDiscount: formData.maximumDiscount ? parseFloat(formData.maximumDiscount) : null,
        usageLimit: parseInt(formData.usageLimit),
        validFrom: formData.validFrom || null,
        validUntil: formData.validUntil || null,
      };

      if (editingCoupon) {
        await api.put(`/admin/coupons/${editingCoupon.id}`, payload);
      } else {
        await api.post('/admin/coupons', payload);
      }
      resetForm();
      fetchCoupons();
    } catch (error: any) {
      alert(error.response?.data?.message || 'Failed to save coupon');
    }
  };

  const toggleActive = async (id: number) => {
    try {
      await api.put(`/admin/coupons/${id}/toggle`);
      fetchCoupons();
    } catch (error) {
      console.error('Failed to toggle coupon:', error);
    }
  };

  const handleEdit = (coupon: Coupon) => {
    setEditingCoupon(coupon);
    setFormData({
      code: coupon.code,
      discountValue: coupon.discountValue.toString(),
      discountType: coupon.discountType,
      minimumOrderAmount: coupon.minimumOrderAmount?.toString() || '',
      maximumDiscount: coupon.maximumDiscount?.toString() || '',
      usageLimit: coupon.usageLimit.toString(),
      validFrom: coupon.validFrom?.slice(0, 16) || '',
      validUntil: coupon.validUntil?.slice(0, 16) || '',
    });
    setShowForm(true);
  };

  const resetForm = () => {
    setShowForm(false);
    setEditingCoupon(null);
    setFormData({
      code: '',
      discountValue: '',
      discountType: 'PERCENTAGE',
      minimumOrderAmount: '',
      maximumDiscount: '',
      usageLimit: '',
      validFrom: '',
      validUntil: '',
    });
  };

  if (loading) {
    return <div className="container mx-auto px-4 py-8 text-center">Loading...</div>;
  }

  return (
    <div className="container mx-auto px-4 py-8">
      <div className="flex items-center justify-between mb-8">
        <h1 className="text-3xl font-bold">Manage Coupons</h1>
        <button onClick={() => setShowForm(true)} className="btn-primary flex items-center gap-2">
          <Plus className="w-4 h-4" /> Add Coupon
        </button>
      </div>

      {showForm && (
        <div className="card p-6 mb-6">
          <div className="flex items-center justify-between mb-4">
            <h2 className="text-xl font-bold">
              {editingCoupon ? 'Edit Coupon' : 'Create Coupon'}
            </h2>
            <button onClick={resetForm} className="text-gray-500 hover:text-gray-700">
              <X className="w-5 h-5" />
            </button>
          </div>

          <form onSubmit={handleSubmit} className="space-y-4">
            <div className="grid md:grid-cols-2 gap-4">
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Code</label>
                <input
                  type="text"
                  value={formData.code}
                  onChange={(e) => setFormData({ ...formData, code: e.target.value.toUpperCase() })}
                  className="input-field uppercase"
                  placeholder="SUMMER20"
                  required
                />
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Type</label>
                <select
                  value={formData.discountType}
                  onChange={(e) => setFormData({ ...formData, discountType: e.target.value })}
                  className="input-field"
                >
                  <option value="PERCENTAGE">Percentage (%)</option>
                  <option value="FIXED">Fixed Amount ($)</option>
                </select>
              </div>
            </div>

            <div className="grid md:grid-cols-3 gap-4">
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">
                  {formData.discountType === 'PERCENTAGE' ? 'Discount %' : 'Discount $'}
                </label>
                <input
                  type="number"
                  step="0.01"
                  value={formData.discountValue}
                  onChange={(e) => setFormData({ ...formData, discountValue: e.target.value })}
                  className="input-field"
                  required
                />
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Min Order ($)</label>
                <input
                  type="number"
                  step="0.01"
                  value={formData.minimumOrderAmount}
                  onChange={(e) => setFormData({ ...formData, minimumOrderAmount: e.target.value })}
                  className="input-field"
                  placeholder="Optional"
                />
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Max Discount ($)</label>
                <input
                  type="number"
                  step="0.01"
                  value={formData.maximumDiscount}
                  onChange={(e) => setFormData({ ...formData, maximumDiscount: e.target.value })}
                  className="input-field"
                  placeholder="Optional"
                />
              </div>
            </div>

            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">Usage Limit</label>
              <input
                type="number"
                value={formData.usageLimit}
                onChange={(e) => setFormData({ ...formData, usageLimit: e.target.value })}
                className="input-field md:w-48"
                required
              />
            </div>

            <div className="grid md:grid-cols-2 gap-4">
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Valid From</label>
                <input
                  type="datetime-local"
                  value={formData.validFrom}
                  onChange={(e) => setFormData({ ...formData, validFrom: e.target.value })}
                  className="input-field"
                />
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Valid Until</label>
                <input
                  type="datetime-local"
                  value={formData.validUntil}
                  onChange={(e) => setFormData({ ...formData, validUntil: e.target.value })}
                  className="input-field"
                />
              </div>
            </div>

            <div className="flex gap-2">
              <button type="submit" className="btn-primary">
                {editingCoupon ? 'Update' : 'Create'}
              </button>
              <button type="button" onClick={resetForm} className="btn-secondary">
                Cancel
              </button>
            </div>
          </form>
        </div>
      )}

      <div className="grid md:grid-cols-2 lg:grid-cols-3 gap-4">
        {coupons.map((coupon) => (
          <div key={coupon.id} className="card p-5">
            <div className="flex items-start justify-between mb-3">
              <div className="flex items-center gap-2">
                <Tag className="w-5 h-5 text-primary-600" />
                <span className="font-mono font-bold text-lg">{coupon.code}</span>
              </div>
              <span
                className={`px-2 py-1 rounded text-xs font-medium ${
                  coupon.active ? 'bg-green-100 text-green-700' : 'bg-gray-100 text-gray-500'
                }`}
              >
                {coupon.active ? 'Active' : 'Inactive'}
              </span>
            </div>

            <div className="space-y-2 text-sm text-gray-600 mb-4">
              <p>
                {coupon.discountType === 'PERCENTAGE'
                  ? `${coupon.discountValue}% off`
                  : `$${coupon.discountValue.toFixed(2)} off`}
              </p>
              {coupon.minimumOrderAmount && (
                <p>Min order: ${coupon.minimumOrderAmount.toFixed(2)}</p>
              )}
              {coupon.maximumDiscount && (
                <p>Max discount: ${coupon.maximumDiscount.toFixed(2)}</p>
              )}
              <p>Usage: {coupon.usageCount} / {coupon.usageLimit}</p>
            </div>

            <div className="flex gap-2">
              <button
                onClick={() => toggleActive(coupon.id)}
                className={`flex-1 text-sm py-2 rounded-lg border ${
                  coupon.active
                    ? 'border-red-300 text-red-600 hover:bg-red-50'
                    : 'border-green-300 text-green-600 hover:bg-green-50'
                }`}
              >
                {coupon.active ? 'Deactivate' : 'Activate'}
              </button>
              <button
                onClick={() => handleEdit(coupon)}
                className="px-3 py-2 border border-gray-300 rounded-lg hover:bg-gray-50"
              >
                <Edit className="w-4 h-4" />
              </button>
            </div>
          </div>
        ))}
      </div>
    </div>
  );
}
