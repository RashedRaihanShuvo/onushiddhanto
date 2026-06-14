import type { ReactNode } from 'react';

export default function AuthLayout({ children }: { children: ReactNode }) {
  return (
    <div className="min-h-screen bg-gradient-to-br from-primary-50 to-white flex items-center justify-center p-4">
      <div className="w-full max-w-md">
        <div className="mb-8 text-center">
          <h1 className="text-3xl font-bold text-primary-700 font-bengali">অনুসিদ্ধান্ত</h1>
          <p className="mt-2 text-sm text-gray-500 font-bengali">যুক্তি দিয়ে জয় করো, বাংলায় শেখো</p>
        </div>
        <div className="rounded-2xl bg-white p-8 shadow-lg border border-gray-100">
          {children}
        </div>
      </div>
    </div>
  );
}
