'use client';

import Link from 'next/link';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { Eye, EyeOff, LogIn } from 'lucide-react';
import { useState } from 'react';
import { loginSchema, type LoginFormValues } from '@/lib/validators/auth.schema';
import { useAuth } from '@/lib/hooks/useAuth';

export default function LoginPage() {
  const [showPassword, setShowPassword] = useState(false);
  const { loginAsync, isLoggingIn, loginError } = useAuth();

  const {
    register,
    handleSubmit,
    formState: { errors },
  } = useForm<LoginFormValues>({ resolver: zodResolver(loginSchema) });

  const onSubmit = async (data: LoginFormValues) => {
    try {
      await loginAsync(data);
    } catch {
      // error shown via loginError
    }
  };

  const apiError =
    loginError && 'response' in loginError
      ? (loginError as any).response?.data?.message
      : null;

  return (
    <>
      <h2 className="mb-6 text-2xl font-bold text-gray-900 font-bengali">লগইন করুন</h2>

      {apiError && (
        <div className="mb-4 rounded-lg bg-red-50 border border-red-200 p-3 text-sm text-red-700 font-bengali">
          {apiError}
        </div>
      )}

      <form onSubmit={handleSubmit(onSubmit)} className="space-y-5">
        <div>
          <label className="block mb-1.5 text-sm font-medium text-gray-700 font-bengali">
            ইমেইল
          </label>
          <input
            {...register('email')}
            type="email"
            autoComplete="email"
            className="w-full rounded-lg border border-gray-300 px-3.5 py-2.5 text-sm focus:border-primary-700 focus:outline-none focus:ring-2 focus:ring-primary-100 transition-colors"
            placeholder="amar@email.com"
          />
          {errors.email && (
            <p className="mt-1 text-xs text-red-600 font-bengali">{errors.email.message}</p>
          )}
        </div>

        <div>
          <label className="block mb-1.5 text-sm font-medium text-gray-700 font-bengali">
            পাসওয়ার্ড
          </label>
          <div className="relative">
            <input
              {...register('password')}
              type={showPassword ? 'text' : 'password'}
              autoComplete="current-password"
              className="w-full rounded-lg border border-gray-300 px-3.5 py-2.5 pr-10 text-sm focus:border-primary-700 focus:outline-none focus:ring-2 focus:ring-primary-100 transition-colors"
              placeholder="••••••"
            />
            <button
              type="button"
              onClick={() => setShowPassword(!showPassword)}
              className="absolute right-3 top-1/2 -translate-y-1/2 text-gray-400 hover:text-gray-600"
            >
              {showPassword ? <EyeOff className="h-4 w-4" /> : <Eye className="h-4 w-4" />}
            </button>
          </div>
          {errors.password && (
            <p className="mt-1 text-xs text-red-600 font-bengali">{errors.password.message}</p>
          )}
        </div>

        <button
          type="submit"
          disabled={isLoggingIn}
          className="flex w-full items-center justify-center gap-2 rounded-lg bg-primary-700 px-4 py-2.5 text-sm font-semibold text-white hover:bg-primary-800 disabled:opacity-60 transition-colors font-bengali"
        >
          <LogIn className="h-4 w-4" />
          {isLoggingIn ? 'লগইন হচ্ছে...' : 'লগইন করুন'}
        </button>
      </form>

      <p className="mt-6 text-center text-sm text-gray-500 font-bengali">
        অ্যাকাউন্ট নেই?{' '}
        <Link href="/register" className="font-semibold text-primary-700 hover:underline">
          নিবন্ধন করুন
        </Link>
      </p>
    </>
  );
}
