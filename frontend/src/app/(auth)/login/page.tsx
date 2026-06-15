'use client';

import Link from 'next/link';
import { useRouter } from 'next/navigation';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { Eye, EyeOff } from 'lucide-react';
import { useState } from 'react';
import { loginSchema, type LoginFormValues } from '@/lib/validators/auth.schema';
import { useAuth } from '@/lib/hooks/useAuth';
import { Toast, type ToastData } from '@/components/shared/Toast';

function SpinnerIcon() {
  return (
    <svg className="animate-spin h-4 w-4" viewBox="0 0 24 24" fill="none" aria-hidden="true">
      <circle className="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" strokeWidth="4" />
      <path className="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4z" />
    </svg>
  );
}

export default function LoginPage() {
  const [showPassword, setShowPassword] = useState(false);
  const [toast, setToast] = useState<ToastData | null>(null);
  const { loginAsync, isLoggingIn } = useAuth();
  const router = useRouter();

  const {
    register,
    handleSubmit,
    formState: { errors },
  } = useForm<LoginFormValues>({ resolver: zodResolver(loginSchema) });

  const onSubmit = async (data: LoginFormValues) => {
    try {
      await loginAsync(data);
      router.push('/dashboard');
    } catch (err: unknown) {
      const msg =
        (err as { response?: { data?: { message?: string } } })?.response?.data?.message ||
        'লগইন ব্যর্থ হয়েছে। আবার চেষ্টা করুন।';
      setToast({ message: msg, type: 'error' });
    }
  };

  return (
    <>
      {toast && (
        <Toast
          {...toast}
          onClose={() => setToast(null)}
        />
      )}

      {/* Heading */}
      <div className="mb-7">
        <h2 className="text-2xl font-bold text-gray-900 font-bengali">স্বাগতম!</h2>
        <p className="mt-1 text-sm text-gray-500 font-bengali">আপনার অ্যাকাউন্টে লগইন করুন</p>
      </div>

      <form onSubmit={handleSubmit(onSubmit)} noValidate className="space-y-5">
        {/* Email */}
        <div>
          <label htmlFor="login-email" className="block mb-1.5 text-sm font-medium text-gray-700 font-bengali">
            ইমেইল
          </label>
          <input
            id="login-email"
            {...register('email')}
            type="email"
            autoComplete="email"
            inputMode="email"
            placeholder="amar@email.com"
            className={`w-full rounded-lg border px-3.5 py-2.5 text-sm outline-none transition-colors
              focus:ring-2 focus:ring-primary-700/20 focus:border-primary-700
              ${errors.email ? 'border-red-400 bg-red-50/40' : 'border-gray-300 bg-white hover:border-gray-400'}`}
          />
          {errors.email && (
            <p className="mt-1.5 text-xs text-red-600 font-bengali">{errors.email.message}</p>
          )}
        </div>

        {/* Password */}
        <div>
          <div className="flex items-center justify-between mb-1.5">
            <label htmlFor="login-password" className="text-sm font-medium text-gray-700 font-bengali">
              পাসওয়ার্ড
            </label>
          </div>
          <div className="relative">
            <input
              id="login-password"
              {...register('password')}
              type={showPassword ? 'text' : 'password'}
              autoComplete="current-password"
              placeholder="••••••••"
              className={`w-full rounded-lg border px-3.5 py-2.5 pr-11 text-sm outline-none transition-colors
                focus:ring-2 focus:ring-primary-700/20 focus:border-primary-700
                ${errors.password ? 'border-red-400 bg-red-50/40' : 'border-gray-300 bg-white hover:border-gray-400'}`}
            />
            <button
              type="button"
              onClick={() => setShowPassword((v) => !v)}
              className="absolute right-3 top-1/2 -translate-y-1/2 text-gray-400 hover:text-gray-600 transition-colors"
              aria-label={showPassword ? 'পাসওয়ার্ড লুকান' : 'পাসওয়ার্ড দেখুন'}
            >
              {showPassword ? <EyeOff className="h-4 w-4" /> : <Eye className="h-4 w-4" />}
            </button>
          </div>
          {errors.password && (
            <p className="mt-1.5 text-xs text-red-600 font-bengali">{errors.password.message}</p>
          )}
        </div>

        {/* Submit */}
        <button
          type="submit"
          disabled={isLoggingIn}
          className="flex w-full items-center justify-center gap-2 rounded-lg bg-primary-700 px-4 py-2.5 text-sm font-semibold text-white
            hover:bg-primary-800 active:scale-[0.98] disabled:opacity-60 disabled:cursor-not-allowed transition-all font-bengali mt-1"
        >
          {isLoggingIn ? (
            <>
              <SpinnerIcon />
              লগইন হচ্ছে...
            </>
          ) : (
            'লগইন করুন'
          )}
        </button>
      </form>

      <p className="mt-6 text-center text-sm text-gray-500 font-bengali">
        এখনো অ্যাকাউন্ট নেই?{' '}
        <Link href="/register" className="font-semibold text-primary-700 hover:text-primary-800 hover:underline transition-colors">
          নিবন্ধন করুন
        </Link>
      </p>
    </>
  );
}
