'use client';

import { useState, useEffect } from 'react';
import { useRouter } from 'next/navigation';
import api from '@/lib/api';
import { useAuthStore } from '@/store/authStore';
import type { Transaction } from '@/types';
import { Wallet, Plus, ArrowUpRight, ArrowDownRight } from 'lucide-react';

export default function WalletPage() {
  const router = useRouter();
  const { user, isAuthenticated } = useAuthStore();

  const [balance, setBalance] = useState(0);
  const [transactions, setTransactions] = useState<Transaction[]>([]);
  const [topUpAmount, setTopUpAmount] = useState('');
  const [isLoading, setIsLoading] = useState(false);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    if (isAuthenticated) {
      fetchWalletData();
    }
  }, [isAuthenticated]);

  const fetchWalletData = async () => {
    try {
      const [balanceRes, txRes] = await Promise.all([
        api.get('/wallet/balance'),
        api.get('/wallet/transactions'),
      ]);
      setBalance(balanceRes.data.balance);
      setTransactions(txRes.data);
    } catch (error) {
      console.error('Failed to fetch wallet data:', error);
    } finally {
      setLoading(false);
    }
  };

  const handleTopUp = async () => {
    const amount = parseFloat(topUpAmount);
    if (!amount || amount < 1) {
      alert('Minimum top-up amount is $1.00');
      return;
    }

    setIsLoading(true);
    try {
      await api.post('/wallet/topup', {
        amount,
        paymentMethodId: 'pm_card_visa',
      });
      setTopUpAmount('');
      fetchWalletData();
    } catch (error: any) {
      alert(error.response?.data?.message || 'Top-up failed');
    } finally {
      setIsLoading(false);
    }
  };

  if (!isAuthenticated) {
    router.push('/login');
    return null;
  }

  if (loading) {
    return <div className="container mx-auto px-4 py-16 text-center">Loading wallet...</div>;
  }

  const presetAmounts = [5, 10, 25, 50, 100];

  return (
    <div className="container mx-auto px-4 py-8 max-w-4xl">
      <h1 className="text-3xl font-bold mb-8">Wallet</h1>

      <div className="card p-6 mb-8 bg-gradient-to-r from-primary-600 to-primary-700 text-white">
        <div className="flex items-center gap-3 mb-2">
          <Wallet className="w-6 h-6" />
          <span className="text-primary-100">Available Balance</span>
        </div>
        <p className="text-4xl font-bold">${balance.toFixed(2)}</p>
      </div>

      <div className="card p-6 mb-8">
        <h2 className="text-xl font-bold mb-4 flex items-center gap-2">
          <Plus className="w-5 h-5" /> Top Up Wallet
        </h2>

        <div className="flex flex-wrap gap-2 mb-4">
          {presetAmounts.map((amount) => (
            <button
              key={amount}
              onClick={() => setTopUpAmount(amount.toString())}
              className={`px-4 py-2 rounded-lg border transition-colors ${
                topUpAmount === amount.toString()
                  ? 'bg-primary-600 text-white border-primary-600'
                  : 'border-gray-300 hover:border-primary-600'
              }`}
            >
              ${amount}
            </button>
          ))}
        </div>

        <div className="flex gap-2">
          <input
            type="number"
            value={topUpAmount}
            onChange={(e) => setTopUpAmount(e.target.value)}
            placeholder="Enter amount"
            className="input-field"
            min="1"
            step="0.01"
          />
          <button
            onClick={handleTopUp}
            disabled={isLoading || !topUpAmount}
            className="btn-primary disabled:opacity-50"
          >
            {isLoading ? 'Processing...' : 'Top Up'}
          </button>
        </div>
      </div>

      <div className="card p-6">
        <h2 className="text-xl font-bold mb-4">Transaction History</h2>

        {transactions.length === 0 ? (
          <p className="text-gray-500 text-center py-4">No transactions yet</p>
        ) : (
          <div className="space-y-3">
            {transactions.map((tx) => (
              <div key={tx.id} className="flex items-center justify-between py-3 border-b last:border-0">
                <div className="flex items-center gap-3">
                  <div
                    className={`w-10 h-10 rounded-full flex items-center justify-center ${
                      tx.type === 'CREDIT' ? 'bg-green-100 text-green-600' : 'bg-red-100 text-red-600'
                    }`}
                  >
                    {tx.type === 'CREDIT' ? (
                      <ArrowDownRight className="w-5 h-5" />
                    ) : (
                      <ArrowUpRight className="w-5 h-5" />
                    )}
                  </div>
                  <div>
                    <p className="font-medium">{tx.description}</p>
                    <p className="text-sm text-gray-500">
                      {new Date(tx.createdAt).toLocaleDateString()}
                    </p>
                  </div>
                </div>
                <span
                  className={`font-semibold ${
                    tx.type === 'CREDIT' ? 'text-green-600' : 'text-red-600'
                  }`}
                >
                  {tx.type === 'CREDIT' ? '+' : '-'}${tx.amount.toFixed(2)}
                </span>
              </div>
            ))}
          </div>
        )}
      </div>
    </div>
  );
}
