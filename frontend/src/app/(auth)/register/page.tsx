'use client';

import Link from 'next/link';
import { useRouter } from 'next/navigation';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { Eye, EyeOff, ChevronDown } from 'lucide-react';
import { useState } from 'react';
import { registerSchema, GRADES, type RegisterFormValues } from '@/lib/validators/auth.schema';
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

const inputBase =
  'w-full rounded-lg border px-3.5 py-2.5 text-sm outline-none transition-colors focus:ring-2 focus:ring-primary-700/20 focus:border-primary-700';
const inputNormal = 'border-gray-300 bg-white hover:border-gray-400';
const inputError = 'border-red-400 bg-red-50/40';

export default function RegisterPage() {
  const [showPassword, setShowPassword] = useState(false);
  const [showConfirm, setShowConfirm] = useState(false);
  const [toast, setToast] = useState<ToastData | null>(null);
  const { registerAsync, isRegistering } = useAuth();
  const router = useRouter();

  const {
    register,
    handleSubmit,
    formState: { errors },
  } = useForm<RegisterFormValues>({ resolver: zodResolver(registerSchema) });

  const onSubmit = async (data: RegisterFormValues) => {
    try {
      const { confirmPassword, ...payload } = data;
      await registerAsync(payload);
      router.push('/dashboard');
    } catch (err: unknown) {
      const msg =
        (err as { response?: { data?: { message?: string } } })?.response?.data?.message ||
        'নিবন্ধন ব্যর্থ হয়েছে। আবার চেষ্টা করুন।';
      setToast({ message: msg, type: 'error' });
    }
  };

  return (
    <>
      {toast && <Toast {...toast} onClose={() => setToast(null)} />}

      {/* Heading */}
      <div className="mb-6">
        <h2 className="text-2xl font-bold text-gray-900 font-bengali">অ্যাকাউন্ট তৈরি করুন</h2>
        <p className="mt-1 text-sm text-gray-500 font-bengali">বিনামূল্যে যোগ দিন এবং শেখা শুরু করুন</p>
      </div>

      <form onSubmit={handleSubmit(onSubmit)} noValidate className="space-y-4">
        {/* Full name */}
        <div>
          <label htmlFor="reg-name" className="block mb-1.5 text-sm font-medium text-gray-700 font-bengali">
            পূর্ণ নাম <span className="text-red-500">*</span>
          </label>
          <input
            id="reg-name"
            {...register('name')}
            type="text"
            autoComplete="name"
            placeholder="আপনার পূর্ণ নাম"
            className={`${inputBase} ${errors.name ? inputError : inputNormal}`}
          />
          {errors.name && (
            <p className="mt-1.5 text-xs text-red-600 font-bengali">{errors.name.message}</p>
          )}
        </div>

        {/* Email */}
        <div>
          <label htmlFor="reg-email" className="block mb-1.5 text-sm font-medium text-gray-700 font-bengali">
            ইমেইল <span className="text-red-500">*</span>
          </label>
          <input
            id="reg-email"
            {...register('email')}
            type="email"
            autoComplete="email"
            inputMode="email"
            placeholder="amar@email.com"
            className={`${inputBase} ${errors.email ? inputError : inputNormal}`}
          />
          {errors.email && (
            <p className="mt-1.5 text-xs text-red-600 font-bengali">{errors.email.message}</p>
          )}
        </div>

        {/* Grade + Institution — side by side on sm+ */}
        <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
          {/* Grade dropdown */}
          <div>
            <label htmlFor="reg-grade" className="block mb-1.5 text-sm font-medium text-gray-700 font-bengali">
              শ্রেণী <span className="text-red-500">*</span>
            </label>
            <div className="relative">
              <select
                id="reg-grade"
                {...register('grade')}
                defaultValue=""
                className={`${inputBase} appearance-none pr-9 cursor-pointer font-bengali
                  ${errors.grade ? inputError : inputNormal}`}
              >
                <option value="" disabled className="text-gray-400">
                  শ্রেণী বেছে নিন
                </option>
                {GRADES.map((g) => (
                  <option key={g.value} value={g.value}>
                    {g.label}
                  </option>
                ))}
              </select>
              <ChevronDown className="pointer-events-none absolute right-3 top-1/2 -translate-y-1/2 h-4 w-4 text-gray-400" />
            </div>
            {errors.grade && (
              <p className="mt-1.5 text-xs text-red-600 font-bengali">{errors.grade.message}</p>
            )}
          </div>

          {/* Institution */}
          <div>
            <label htmlFor="reg-institution" className="block mb-1.5 text-sm font-medium text-gray-700 font-bengali">
              প্রতিষ্ঠান <span className="text-red-500">*</span>
            </label>
            <input
              id="reg-institution"
              {...register('institution')}
              type="text"
              placeholder="স্কুল / কলেজের নাম"
              className={`${inputBase} ${errors.institution ? inputError : inputNormal}`}
            />
            {errors.institution && (
              <p className="mt-1.5 text-xs text-red-600 font-bengali">{errors.institution.message}</p>
            )}
          </div>
        </div>

        {/* Password */}
        <div>
          <label htmlFor="reg-password" className="block mb-1.5 text-sm font-medium text-gray-700 font-bengali">
            পাসওয়ার্ড <span className="text-red-500">*</span>
          </label>
          <div className="relative">
            <input
              id="reg-password"
              {...register('password')}
              type={showPassword ? 'text' : 'password'}
              autoComplete="new-password"
              placeholder="কমপক্ষে ৮ অক্ষর"
              className={`${inputBase} pr-11 ${errors.password ? inputError : inputNormal}`}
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

        {/* Confirm password */}
        <div>
          <label htmlFor="reg-confirm" className="block mb-1.5 text-sm font-medium text-gray-700 font-bengali">
            পাসওয়ার্ড নিশ্চিত করুন <span className="text-red-500">*</span>
          </label>
          <div className="relative">
            <input
              id="reg-confirm"
              {...register('confirmPassword')}
              type={showConfirm ? 'text' : 'password'}
              autoComplete="new-password"
              placeholder="একই পাসওয়ার্ড আবার দিন"
              className={`${inputBase} pr-11 ${errors.confirmPassword ? inputError : inputNormal}`}
            />
            <button
              type="button"
              onClick={() => setShowConfirm((v) => !v)}
              className="absolute right-3 top-1/2 -translate-y-1/2 text-gray-400 hover:text-gray-600 transition-colors"
              aria-label={showConfirm ? 'পাসওয়ার্ড লুকান' : 'পাসওয়ার্ড দেখুন'}
            >
              {showConfirm ? <EyeOff className="h-4 w-4" /> : <Eye className="h-4 w-4" />}
            </button>
          </div>
          {errors.confirmPassword && (
            <p className="mt-1.5 text-xs text-red-600 font-bengali">{errors.confirmPassword.message}</p>
          )}
        </div>

        {/* Submit */}
        <button
          type="submit"
          disabled={isRegistering}
          className="flex w-full items-center justify-center gap-2 rounded-lg bg-primary-700 px-4 py-2.5 text-sm font-semibold text-white
            hover:bg-primary-800 active:scale-[0.98] disabled:opacity-60 disabled:cursor-not-allowed transition-all font-bengali mt-1"
        >
          {isRegistering ? (
            <>
              <SpinnerIcon />
              নিবন্ধন হচ্ছে...
            </>
          ) : (
            'নিবন্ধন করুন'
          )}
        </button>
      </form>

      <p className="mt-6 text-center text-sm text-gray-500 font-bengali">
        ইতিমধ্যে অ্যাকাউন্ট আছে?{' '}
        <Link href="/login" className="font-semibold text-primary-700 hover:text-primary-800 hover:underline transition-colors">
          লগইন করুন
        </Link>
      </p>
    </>
  );
}
