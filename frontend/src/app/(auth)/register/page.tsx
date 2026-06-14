'use client';

import Link from 'next/link';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { Eye, EyeOff, UserPlus } from 'lucide-react';
import { useState } from 'react';
import { registerSchema, type RegisterFormValues } from '@/lib/validators/auth.schema';
import { useAuth } from '@/lib/hooks/useAuth';

export default function RegisterPage() {
  const [showPassword, setShowPassword] = useState(false);
  const { registerAsync, isRegistering, registerError } = useAuth();

  const {
    register,
    handleSubmit,
    formState: { errors },
  } = useForm<RegisterFormValues>({ resolver: zodResolver(registerSchema) });

  const onSubmit = async (data: RegisterFormValues) => {
    try {
      const { confirmPassword, ...payload } = data;
      await registerAsync({ ...payload, username: payload.username || undefined });
    } catch {
      // error shown via registerError
    }
  };

  const apiError =
    registerError && 'response' in registerError
      ? (registerError as any).response?.data?.message
      : null;

  return (
    <>
      <h2 className="mb-6 text-2xl font-bold text-gray-900 font-bengali">নিবন্ধন করুন</h2>

      {apiError && (
        <div className="mb-4 rounded-lg bg-red-50 border border-red-200 p-3 text-sm text-red-700 font-bengali">
          {apiError}
        </div>
      )}

      <form onSubmit={handleSubmit(onSubmit)} className="space-y-4">
        <div>
          <label className="block mb-1.5 text-sm font-medium text-gray-700 font-bengali">
            পূর্ণ নাম
          </label>
          <input
            {...register('name')}
            type="text"
            className="w-full rounded-lg border border-gray-300 px-3.5 py-2.5 text-sm focus:border-primary-700 focus:outline-none focus:ring-2 focus:ring-primary-100 transition-colors"
            placeholder="আপনার নাম"
          />
          {errors.name && (
            <p className="mt-1 text-xs text-red-600 font-bengali">{errors.name.message}</p>
          )}
        </div>

        <div>
          <label className="block mb-1.5 text-sm font-medium text-gray-700 font-bengali">
            ইউজারনেম <span className="text-gray-400">(ঐচ্ছিক)</span>
          </label>
          <input
            {...register('username')}
            type="text"
            className="w-full rounded-lg border border-gray-300 px-3.5 py-2.5 text-sm focus:border-primary-700 focus:outline-none focus:ring-2 focus:ring-primary-100 transition-colors"
            placeholder="my_username"
          />
          {errors.username && (
            <p className="mt-1 text-xs text-red-600 font-bengali">{errors.username.message}</p>
          )}
        </div>

        <div>
          <label className="block mb-1.5 text-sm font-medium text-gray-700 font-bengali">
            ইমেইল
          </label>
          <input
            {...register('email')}
            type="email"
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
              className="w-full rounded-lg border border-gray-300 px-3.5 py-2.5 pr-10 text-sm focus:border-primary-700 focus:outline-none focus:ring-2 focus:ring-primary-100 transition-colors"
              placeholder="কমপক্ষে ৬ অক্ষর"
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

        <div>
          <label className="block mb-1.5 text-sm font-medium text-gray-700 font-bengali">
            পাসওয়ার্ড নিশ্চিত করুন
          </label>
          <input
            {...register('confirmPassword')}
            type={showPassword ? 'text' : 'password'}
            className="w-full rounded-lg border border-gray-300 px-3.5 py-2.5 text-sm focus:border-primary-700 focus:outline-none focus:ring-2 focus:ring-primary-100 transition-colors"
            placeholder="একই পাসওয়ার্ড দিন"
          />
          {errors.confirmPassword && (
            <p className="mt-1 text-xs text-red-600 font-bengali">{errors.confirmPassword.message}</p>
          )}
        </div>

        <button
          type="submit"
          disabled={isRegistering}
          className="flex w-full items-center justify-center gap-2 rounded-lg bg-primary-700 px-4 py-2.5 text-sm font-semibold text-white hover:bg-primary-800 disabled:opacity-60 transition-colors font-bengali mt-2"
        >
          <UserPlus className="h-4 w-4" />
          {isRegistering ? 'নিবন্ধন হচ্ছে...' : 'নিবন্ধন করুন'}
        </button>
      </form>

      <p className="mt-6 text-center text-sm text-gray-500 font-bengali">
        ইতিমধ্যে অ্যাকাউন্ট আছে?{' '}
        <Link href="/login" className="font-semibold text-primary-700 hover:underline">
          লগইন করুন
        </Link>
      </p>
    </>
  );
}
