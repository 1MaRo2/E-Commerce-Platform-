'use client';

import { useState, useEffect } from 'react';
import api from '@/lib/api';
import { Globe, Loader2 } from 'lucide-react';

interface Currency {
  code: string;
  name: string;
  symbol: string;
}

export function CurrencySelector() {
  const [currencies, setCurrencies] = useState<Currency[]>([]);
  const [selected, setSelected] = useState('USD');
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    fetchCurrencies();
    const saved = localStorage.getItem('currency');
    if (saved) setSelected(saved);
  }, []);

  const fetchCurrencies = async () => {
    try {
      const response = await api.get('/currency');
      setCurrencies(response.data);
    } catch (error) {
      console.error('Failed to fetch currencies:', error);
    } finally {
      setLoading(false);
    }
  };

  const handleChange = (code: string) => {
    setSelected(code);
    localStorage.setItem('currency', code);
    window.dispatchEvent(new CustomEvent('currencyChange', { detail: code }));
  };

  if (loading) return <Loader2 className="w-4 h-4 animate-spin text-gray-400" />;

  return (
    <div className="relative group">
      <button className="flex items-center gap-1 text-gray-600 hover:text-primary-600 text-sm">
        <Globe className="w-4 h-4" />
        <span>{selected}</span>
      </button>

      <div className="absolute right-0 top-full mt-2 w-48 bg-white rounded-lg shadow-lg border border-gray-200 opacity-0 invisible group-hover:opacity-100 group-hover:visible transition-all z-50">
        {currencies.map((currency) => (
          <button
            key={currency.code}
            onClick={() => handleChange(currency.code)}
            className={`w-full text-left px-4 py-2 text-sm hover:bg-gray-50 flex items-center justify-between ${
              selected === currency.code ? 'bg-primary-50 text-primary-600' : ''
            }`}
          >
            <span>{currency.name}</span>
            <span className="text-gray-400">
              {currency.symbol} {currency.code}
            </span>
          </button>
        ))}
      </div>
    </div>
  );
}
