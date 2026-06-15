'use client';

import { useState, useEffect } from 'react';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { useRouter } from 'next/navigation';
import { contestSchema, type ContestFormValues } from '@/lib/validators/admin.schema';
import { ContestProblemManager } from './ContestProblemManager';
import { Toast, type ToastData } from '@/components/shared/Toast';
import type { Contest } from '@/lib/types/contest.types';
import type { ContestProblem } from '@/lib/types/contest.types';

interface ContestFormProps {
  contest?: Contest;
  onSubmit: (data: ContestFormValues, problems: ContestProblem[]) => Promise<void>;
  isSubmitting: boolean;
  mode: 'create' | 'edit';
}

function SpinnerIcon() {
  return (
    <svg className="animate-spin h-4 w-4" viewBox="0 0 24 24" fill="none" aria-hidden="true">
      <circle className="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" strokeWidth="4" />
      <path className="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4z" />
    </svg>
  );
}

// Format ISO date string to datetime-local input value
function toDatetimeLocal(iso: string): string {
  if (!iso) return '';
  try {
    const d = new Date(iso);
    const pad = (n: number) => String(n).padStart(2, '0');
    return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}T${pad(d.getHours())}:${pad(d.getMinutes())}`;
  } catch {
    return '';
  }
}

// Compute duration in minutes from startTime + endTime
function calcDuration(start: string, end: string): number {
  try {
    return Math.round((new Date(end).getTime() - new Date(start).getTime()) / 60_000);
  } catch {
    return 60;
  }
}

export function ContestForm({ contest, onSubmit, isSubmitting, mode }: ContestFormProps) {
  const router = useRouter();
  const [toast, setToast] = useState<ToastData | null>(null);
  const [problems, setProblems] = useState<ContestProblem[]>(contest?.problems ?? []);

  const {
    register,
    handleSubmit,
    formState: { errors, isDirty },
  } = useForm<ContestFormValues>({
    resolver: zodResolver(contestSchema),
    defaultValues: {
      title: contest?.title ?? '',
      description: contest?.description ?? '',
      startTime: toDatetimeLocal(contest?.startTime ?? ''),
      durationMinutes:
        contest?.startTime && contest?.endTime
          ? calcDuration(contest.startTime, contest.endTime)
          : 60,
    },
  });

  // Unsaved changes warning
  useEffect(() => {
    const dirty = isDirty || problems.length > 0;
    if (!dirty) return;
    const handler = (e: BeforeUnloadEvent) => {
      e.preventDefault();
      e.returnValue = '';
    };
    window.addEventListener('beforeunload', handler);
    return () => window.removeEventListener('beforeunload', handler);
  }, [isDirty, problems.length]);

  const submitHandler = async (data: ContestFormValues) => {
    try {
      await onSubmit(data, problems);
    } catch (err: unknown) {
      const msg =
        (err as { response?: { data?: { message?: string } } })?.response?.data?.message ||
        'প্রতিযোগিতা সংরক্ষণে ত্রুটি হয়েছে। আবার চেষ্টা করুন।';
      setToast({ message: msg, type: 'error' });
    }
  };

  const inputClass = (hasError: boolean) =>
    `w-full rounded-lg border px-3.5 py-2.5 text-sm outline-none transition-colors
     focus:ring-2 focus:ring-primary-700/20 focus:border-primary-700 font-bengali
     ${hasError ? 'border-red-400 bg-red-50/40' : 'border-gray-300 bg-white hover:border-gray-400'}`;

  return (
    <>
      {toast && <Toast {...toast} onClose={() => setToast(null)} />}

      <form onSubmit={handleSubmit(submitHandler)} noValidate className="space-y-6">

        {/* প্রতিযোগিতার নাম */}
        <div>
          <label className="block mb-1.5 text-sm font-medium text-gray-700 font-bengali">
            প্রতিযোগিতার নাম <span className="text-red-500">*</span>
          </label>
          <input
            {...register('title')}
            className={inputClass(!!errors.title)}
            placeholder="প্রতিযোগিতার শিরোনাম লিখুন"
          />
          {errors.title && (
            <p className="mt-1.5 text-xs text-red-600 font-bengali">{errors.title.message}</p>
          )}
        </div>

        {/* বিবরণ */}
        <div>
          <label className="block mb-1.5 text-sm font-medium text-gray-700 font-bengali">
            বিবরণ <span className="text-red-500">*</span>
          </label>
          <textarea
            {...register('description')}
            rows={4}
            className={`${inputClass(!!errors.description)} resize-y`}
            placeholder="প্রতিযোগিতার বিবরণ লিখুন"
          />
          {errors.description && (
            <p className="mt-1.5 text-xs text-red-600 font-bengali">{errors.description.message}</p>
          )}
        </div>

        {/* শুরুর তারিখ + সময়কাল */}
        <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
          <div>
            <label className="block mb-1.5 text-sm font-medium text-gray-700 font-bengali">
              শুরুর তারিখ ও সময় <span className="text-red-500">*</span>
            </label>
            <input
              type="datetime-local"
              {...register('startTime')}
              className={inputClass(!!errors.startTime)}
            />
            {errors.startTime && (
              <p className="mt-1.5 text-xs text-red-600 font-bengali">{errors.startTime.message}</p>
            )}
          </div>

          <div>
            <label className="block mb-1.5 text-sm font-medium text-gray-700 font-bengali">
              সময়কাল (মিনিট) <span className="text-red-500">*</span>
            </label>
            <input
              type="number"
              {...register('durationMinutes', { valueAsNumber: true })}
              min={15}
              max={600}
              step={5}
              className={inputClass(!!errors.durationMinutes)}
              placeholder="যেমন: ১২০"
            />
            {errors.durationMinutes && (
              <p className="mt-1.5 text-xs text-red-600 font-bengali">
                {errors.durationMinutes.message}
              </p>
            )}
          </div>
        </div>

        {/* Divider */}
        <div className="border-t border-gray-100 pt-2">
          <h3 className="mb-4 text-base font-semibold text-gray-800 font-bengali">সমস্যা যোগ করুন</h3>
          <ContestProblemManager value={problems} onChange={setProblems} />
        </div>

        {/* Actions */}
        <div className="flex items-center gap-3 pt-2">
          <button
            type="button"
            onClick={() => router.push('/admin/contests')}
            className="flex-1 rounded-lg border border-gray-300 bg-white px-4 py-2.5 text-sm font-medium text-gray-700 hover:bg-gray-50 transition-colors font-bengali"
          >
            বাতিল করুন
          </button>
          <button
            type="submit"
            disabled={isSubmitting}
            className="flex-1 flex items-center justify-center gap-2 rounded-lg bg-primary-700 px-4 py-2.5 text-sm font-semibold text-white hover:bg-primary-800 active:scale-[0.98] disabled:opacity-60 disabled:cursor-not-allowed transition-all font-bengali"
          >
            {isSubmitting ? (
              <><SpinnerIcon /> সংরক্ষণ হচ্ছে…</>
            ) : mode === 'create' ? (
              'প্রতিযোগিতা তৈরি করুন'
            ) : (
              'পরিবর্তন সংরক্ষণ করুন'
            )}
          </button>
        </div>
      </form>
    </>
  );
}
