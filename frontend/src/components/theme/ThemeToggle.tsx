'use client';

import { useTheme } from 'next-themes';
import { Sun, Moon, Monitor } from 'lucide-react';
import { useEffect, useState } from 'react';

export function ThemeToggle() {
  const { theme, setTheme } = useTheme();
  const [mounted, setMounted] = useState(false);

  useEffect(() => {
    setMounted(true);
  }, []);

  if (!mounted) {
    return <div className="w-9 h-9" />;
  }

  return (
    <div className="relative">
      <button
        onClick={() => {
          if (theme === 'light') setTheme('dark');
          else if (theme === 'dark') setTheme('system');
          else setTheme('light');
        }}
        className="p-2 rounded-lg hover:bg-gray-100 dark:hover:bg-gray-800 transition-colors"
        title={`Current: ${theme}. Click to cycle.`}
      >
        {theme === 'light' ? <Sun className="w-5 h-5 text-amber-500" /> :
         theme === 'dark' ? <Moon className="w-5 h-5 text-blue-400" /> :
         <Monitor className="w-5 h-5 text-gray-500 dark:text-gray-400" />}
      </button>
    </div>
  );
}
