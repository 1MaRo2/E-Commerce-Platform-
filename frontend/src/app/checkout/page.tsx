'use client';

import { useState, useEffect } from 'react';
import { useRouter } from 'next/navigation';
import { loadStripe } from '@stripe/stripe-js';
import { Elements, useStripe, useElements, PaymentElement } from '@stripe/react-stripe-js';
import api from '@/lib/api';
import { useAuthStore } from '@/store/authStore';
import { useCartStore } from '@/store/cartStore';
import type { CouponResponse } from '@/types';
import { CreditCard, Wallet, Tag, Check, X, Lock } from 'lucide-react';

const stripePromise = loadStripe(process.env.NEXT_PUBLIC_STRIPE_PUBLISHABLE_KEY || '');

export default function CheckoutPage() {
  const router = useRouter();
  const { user } = useAuthStore();
  const { cart, getCart } = useCartStore();

  const [useWallet, setUseWallet] = useState(false);
  const [couponCode, setCouponCode] = useState('');
  const [coupon, setCoupon] = useState<CouponResponse | null>(null);
  const [couponError, setCouponError] = useState('');
  const [applyingCoupon, setApplyingCoupon] = useState(false);
  const [clientSecret, setClientSecret] = useState('');
  const [isLoading, setIsLoading] = useState(false);
  const [error, setError] = useState('');

  useEffect(() => {
    getCart();
  }, []);

  const applyCoupon = async () => {
    if (!couponCode.trim()) return;
    setApplyingCoupon(true);
    setCouponError('');
    try {
      const response = await api.post('/coupons/validate?orderTotal=' + cart?.total, { code: couponCode });
      setCoupon(response.data);
    } catch (err: any) {
      setCouponError(err.response?.data?.message || 'Invalid coupon');
      setCoupon(null);
    } finally {
      setApplyingCoupon(false);
    }
  };

  const removeCoupon = () => {
    setCoupon(null);
    setCouponCode('');
    setCouponError('');
  };

  const handleCheckout = async () => {
    setIsLoading(true);
    setError('');

    try {
      const finalTotal = coupon ? coupon.newTotal : cart!.total;

      if (useWallet && user && user.walletBalance >= finalTotal) {
        await api.post('/orders/checkout', {
          useWalletBalance: true,
          paymentMethodId: '',
          couponCode: coupon?.code,
        });
        router.push('/orders');
        return;
      }

      await api.post('/orders/checkout', {
        useWalletBalance: useWallet,
        couponCode: coupon?.code,
      });

      await getCart();
      router.push('/orders');
    } catch (err: any) {
      setError(err.response?.data?.message || 'Checkout failed. Please try again.');
    } finally {
      setIsLoading(false);
    }
  };

  useEffect(() => {
    if (!cart) return;

    const finalTotal = coupon ? coupon.newTotal : cart.total;
    const walletAmount = useWallet && user ? Math.min(user.walletBalance, finalTotal) : 0;
    const remainingAmount = finalTotal - walletAmount;

    if (remainingAmount <= 0) {
      setClientSecret('');
      return;
    }

    api.post(`/payments/create-intent?amount=${remainingAmount}`)
      .then(res => setClientSecret(res.data.clientSecret))
      .catch(err => setError(err.response?.data?.message || 'Failed to initialize payment'));
  }, [cart, useWallet, coupon]);

  if (!cart || cart.items.length === 0) {
    return (
      <div className="container mx-auto px-4 py-16 text-center">
        <p className="text-gray-600 dark:text-gray-400">Your cart is empty.</p>
      </div>
    );
  }

  const subtotal = cart.total;
  const discountAmount = coupon ? coupon.discountAmount : 0;
  const afterDiscount = subtotal - discountAmount;
  const walletAmount = useWallet && user ? Math.min(user.walletBalance, afterDiscount) : 0;
  const remainingAmount = afterDiscount - walletAmount;

  return (
    <div className="container mx-auto px-4 py-8 max-w-4xl">
      <h1 className="text-3xl font-bold mb-8">Checkout</h1>

      {error && (
        <div className="bg-red-50 dark:bg-red-900/20 text-red-600 dark:text-red-400 p-4 rounded-lg mb-6">{error}</div>
      )}

      <div className="grid md:grid-cols-2 gap-8">
        <div>
          <div className="card p-6 mb-6">
            <h2 className="text-xl font-bold mb-4">Order Summary</h2>
            <div className="space-y-3">
              {cart.items.map((item) => (
                <div key={item.id} className="flex justify-between">
                  <span>
                    {item.product.name} x {item.quantity}
                  </span>
                  <span>${item.subtotal.toFixed(2)}</span>
                </div>
              ))}
            </div>

            {discountAmount > 0 && (
              <div className="flex justify-between text-green-600 dark:text-green-400 mt-3 pt-3 border-t dark:border-gray-700">
                <span>Discount ({coupon?.code})</span>
                <span>-${discountAmount.toFixed(2)}</span>
              </div>
            )}

            {walletAmount > 0 && (
              <div className="flex justify-between text-primary-600 dark:text-primary-400 mt-2">
                <span>Wallet credit</span>
                <span>-${walletAmount.toFixed(2)}</span>
              </div>
            )}

            <div className="border-t dark:border-gray-700 mt-3 pt-4">
              <div className="flex justify-between font-bold text-lg">
                <span>Total</span>
                <span>${remainingAmount > 0 ? remainingAmount.toFixed(2) : '0.00'}</span>
              </div>
            </div>
          </div>

          <div className="card p-6 mb-6">
            <h2 className="text-xl font-bold mb-4 flex items-center gap-2">
              <Tag className="w-5 h-5" /> Coupon Code
            </h2>
            {coupon ? (
              <div className="flex items-center justify-between bg-green-50 dark:bg-green-900/20 p-3 rounded-lg">
                <div className="flex items-center gap-2">
                  <Check className="w-4 h-4 text-green-600 dark:text-green-400" />
                  <span className="text-green-700 dark:text-green-300 font-medium">{coupon.code}</span>
                  <span className="text-green-600 dark:text-green-400 text-sm">-${discountAmount.toFixed(2)}</span>
                </div>
                <button onClick={removeCoupon} className="text-red-500 hover:text-red-700 dark:hover:text-red-300">
                  <X className="w-4 h-4" />
                </button>
              </div>
            ) : (
              <div className="flex gap-2">
                <input
                  type="text"
                  value={couponCode}
                  onChange={(e) => { setCouponCode(e.target.value); setCouponError(''); }}
                  placeholder="Enter coupon code"
                  className="input-field flex-1 uppercase"
                />
                <button
                  onClick={applyCoupon}
                  disabled={applyingCoupon || !couponCode}
                  className="btn-secondary disabled:opacity-50"
                >
                  {applyingCoupon ? '...' : 'Apply'}
                </button>
              </div>
            )}
            {couponError && <p className="text-red-600 dark:text-red-400 text-sm mt-2">{couponError}</p>}
          </div>

          {user && user.walletBalance > 0 && (
            <div className="card p-6 mb-6">
              <h2 className="text-xl font-bold mb-4 flex items-center gap-2">
                <Wallet className="w-5 h-5" /> Wallet Balance
              </h2>
              <p className="text-gray-600 dark:text-gray-400 mb-4">
                Available balance: <span className="font-semibold">${user.walletBalance.toFixed(2)}</span>
              </p>
              <label className="flex items-center gap-3 cursor-pointer">
                <input
                  type="checkbox"
                  checked={useWallet}
                  onChange={(e) => setUseWallet(e.target.checked)}
                  className="w-5 h-5 text-primary-600 rounded"
                />
                <span>
                  Use wallet balance
                  {walletAmount > 0 && (
                    <span className="text-primary-600 dark:text-primary-400 font-semibold">
                      {' '}(-${walletAmount.toFixed(2)})
                    </span>
                  )}
                </span>
              </label>
            </div>
          )}
        </div>

        <div>
          <div className="card p-6">
            <h2 className="text-xl font-bold mb-4 flex items-center gap-2">
              <CreditCard className="w-5 h-5" /> Payment
            </h2>
            {remainingAmount > 0 && clientSecret ? (
              <Elements stripe={stripePromise} options={{ clientSecret }}>
                <StripePaymentForm
                  onSuccess={handleCheckout}
                  amount={remainingAmount}
                  isLoading={isLoading}
                />
              </Elements>
            ) : remainingAmount <= 0 ? (
              <div>
                <div className="bg-green-50 dark:bg-green-900/20 border border-green-200 dark:border-green-800 rounded-lg p-4 mb-4">
                  <p className="text-green-700 dark:text-green-300 font-medium text-center">
                    Full amount covered by wallet balance
                  </p>
                </div>
                <button
                  onClick={handleCheckout}
                  disabled={isLoading}
                  className="btn-primary w-full py-3 disabled:opacity-50"
                >
                  {isLoading ? 'Processing...' : 'Complete Order'}
                </button>
              </div>
            ) : (
              <div className="p-4 border rounded-lg bg-gray-50 dark:bg-gray-800 text-center text-gray-500 dark:text-gray-400">
                Loading payment form...
              </div>
            )}
            <div className="flex items-center justify-center gap-2 mt-4 text-gray-400 dark:text-gray-500 text-sm">
              <Lock className="w-3 h-3" />
              <span>Secured by Stripe</span>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}

function StripePaymentForm({
  onSuccess,
  amount,
  isLoading,
}: {
  onSuccess: () => Promise<void>;
  amount: number;
  isLoading: boolean;
}) {
  const stripe = useStripe();
  const elements = useElements();
  const [stripeError, setStripeError] = useState('');
  const [processing, setProcessing] = useState(false);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!stripe || !elements || isLoading) return;

    setProcessing(true);
    setStripeError('');

    try {
      const result = await stripe.confirmPayment({
        elements,
        confirmParams: {
          return_url: window.location.href,
        },
        redirect: 'if_required',
      });

      if (result.error) {
        setStripeError(result.error.message || 'Payment failed');
        setProcessing(false);
      } else if (result.paymentIntent?.status === 'succeeded') {
        await onSuccess();
      }
    } catch (err: any) {
      setStripeError(err.message || 'Payment failed');
      setProcessing(false);
    }
  };

  return (
    <form onSubmit={handleSubmit}>
      <div className="mb-6">
        <PaymentElement />
      </div>
      {stripeError && (
        <div className="bg-red-50 dark:bg-red-900/20 text-red-600 dark:text-red-400 p-3 rounded-lg mb-4 text-sm">{stripeError}</div>
      )}
      <p className="text-gray-600 dark:text-gray-400 mb-4">
        Amount to charge: <span className="font-bold">${amount.toFixed(2)}</span>
      </p>
      <button
        type="submit"
        disabled={isLoading || processing || !stripe || !elements}
        className="btn-primary w-full py-3 disabled:opacity-50"
      >
        {isLoading || processing ? 'Processing...' : `Pay $${amount.toFixed(2)}`}
      </button>
    </form>
  );
}
