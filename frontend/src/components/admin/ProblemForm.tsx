'use client';

import { useState, useEffect } from 'react';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { useRouter } from 'next/navigation';
import { Eye, EyeOff } from 'lucide-react';
import { problemSchema, type ProblemFormValues } from '@/lib/validators/admin.schema';
import { CATEGORY_LABELS } from '@/lib/types/problem.types';
import { Toast, type ToastData } from '@/components/shared/Toast';
import type { Problem } from '@/lib/types/problem.types';

interface ProblemFormProps {
  problem?: Problem;
  onSubmit: (data: ProblemFormValues) => Promise<void>;
  isSubmitting: boolean;
  mode: 'create' | 'edit';
}

const DIFFICULTY_LEVELS = [
  { value: 'BEGINNER', label: 'শিক্ষার্থী', color: 'teal' },
  { value: 'EASY', label: 'সহজ', color: 'green' },
  { value: 'MEDIUM', label: 'মধ্যম', color: 'amber' },
  { value: 'HARD', label: 'কঠিন', color: 'red' },
  { value: 'EXPERT', label: 'অতি কঠিন', color: 'purple' },
] as const;

type DifficultyColor = 'teal' | 'green' | 'amber' | 'red' | 'purple';

const colorMap: Record<DifficultyColor, { active: string; inactive: string }> = {
  teal:   { active: 'border-teal-600 bg-teal-50 text-teal-700',   inactive: 'border-gray-200 text-gray-600 hover:border-teal-300' },
  green:  { active: 'border-green-600 bg-green-50 text-green-700', inactive: 'border-gray-200 text-gray-600 hover:border-green-300' },
  amber:  { active: 'border-amber-500 bg-amber-50 text-amber-700', inactive: 'border-gray-200 text-gray-600 hover:border-amber-300' },
  red:    { active: 'border-red-500 bg-red-50 text-red-700',       inactive: 'border-gray-200 text-gray-600 hover:border-red-300' },
  purple: { active: 'border-purple-500 bg-purple-50 text-purple-700', inactive: 'border-gray-200 text-gray-600 hover:border-purple-300' },
};

const MCQ_OPTIONS: { key: 'A' | 'B' | 'C' | 'D'; label: string }[] = [
  { key: 'A', label: 'ক' },
  { key: 'B', label: 'খ' },
  { key: 'C', label: 'গ' },
  { key: 'D', label: 'ঘ' },
];

function renderMarkdown(text: string): string {
  return text
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    .replace(/\*\*(.+?)\*\*/g, '<strong>$1</strong>')
    .replace(/\*(.+?)\*/g, '<em>$1</em>')
    .replace(/^### (.+)$/gm, '<h3 style="font-size:1rem;font-weight:700;margin:0.75rem 0 0.25rem">$1</h3>')
    .replace(/^## (.+)$/gm, '<h2 style="font-size:1.125rem;font-weight:700;margin:1rem 0 0.375rem">$1</h2>')
    .replace(/^# (.+)$/gm, '<h1 style="font-size:1.25rem;font-weight:700;margin:1rem 0 0.5rem">$1</h1>')
    .replace(/^- (.+)$/gm, '<li style="margin-left:1.25rem;list-style:disc">$1</li>')
    .replace(/`(.+?)`/g, '<code style="background:#f3f4f6;padding:0.1em 0.35em;border-radius:3px;font-size:0.875em">$1</code>')
    .replace(/\n\n/g, '</p><p style="margin:0.5rem 0">')
    .replace(/\n/g, '<br />');
}

function SpinnerIcon() {
  return (
    <svg className="animate-spin h-4 w-4" viewBox="0 0 24 24" fill="none" aria-hidden="true">
      <circle className="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" strokeWidth="4" />
      <path className="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4z" />
    </svg>
  );
}

export function ProblemForm({ problem, onSubmit, isSubmitting, mode }: ProblemFormProps) {
  const router = useRouter();
  const [toast, setToast] = useState<ToastData | null>(null);
  const [showPreview, setShowPreview] = useState(false);

  const existingOptions = problem?.options ?? [];

  const {
    register,
    handleSubmit,
    watch,
    setValue,
    formState: { errors, isDirty },
  } = useForm<ProblemFormValues>({
    resolver: zodResolver(problemSchema),
    defaultValues: {
      titleBangla: problem?.titleBangla ?? '',
      questionBangla: problem?.questionBangla ?? '',
      explanationBangla: problem?.explanationBangla ?? '',
      category: problem?.category ?? '',
      difficulty: problem?.difficulty ?? 'EASY',
      difficultyRating: problem?.difficultyRating ?? 1000,
      problemType: problem?.problemType ?? 'MCQ',
      optionA: existingOptions[0]?.optionTextBangla ?? '',
      optionB: existingOptions[1]?.optionTextBangla ?? '',
      optionC: existingOptions[2]?.optionTextBangla ?? '',
      optionD: existingOptions[3]?.optionTextBangla ?? '',
      correctOption: undefined,
    },
  });

  const problemType = watch('problemType');
  const difficulty = watch('difficulty');
  const questionBangla = watch('questionBangla');

  useEffect(() => {
    if (!isDirty) return;
    const handler = (e: BeforeUnloadEvent) => {
      e.preventDefault();
      e.returnValue = '';
    };
    window.addEventListener('beforeunload', handler);
    return () => window.removeEventListener('beforeunload', handler);
  }, [isDirty]);

  const submitHandler = async (data: ProblemFormValues) => {
    try {
      await onSubmit(data);
    } catch (err: unknown) {
      const msg =
        (err as { response?: { data?: { message?: string } } })?.response?.data?.message ||
        'সমস্যা সংরক্ষণে ত্রুটি হয়েছে। আবার চেষ্টা করুন।';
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

        {/* শিরোনাম */}
        <div>
          <label className="block mb-1.5 text-sm font-medium text-gray-700 font-bengali">
            শিরোনাম <span className="text-red-500">*</span>
          </label>
          <input
            {...register('titleBangla')}
            className={inputClass(!!errors.titleBangla)}
            placeholder="সমস্যার শিরোনাম লিখুন"
          />
          {errors.titleBangla && (
            <p className="mt-1.5 text-xs text-red-600 font-bengali">{errors.titleBangla.message}</p>
          )}
        </div>

        {/* বিবরণ with live markdown preview */}
        <div>
          <div className="flex items-center justify-between mb-1.5">
            <label className="text-sm font-medium text-gray-700 font-bengali">
              বিবরণ <span className="text-red-500">*</span>
            </label>
            <button
              type="button"
              onClick={() => setShowPreview((v) => !v)}
              className="flex items-center gap-1 text-xs font-medium text-primary-700 hover:text-primary-800 transition-colors font-bengali"
            >
              {showPreview ? (
                <><EyeOff className="h-3.5 w-3.5" /> সম্পাদনা করুন</>
              ) : (
                <><Eye className="h-3.5 w-3.5" /> প্রিভিউ দেখুন</>
              )}
            </button>
          </div>

          {showPreview ? (
            <div className="min-h-[200px] rounded-lg border border-gray-200 bg-gray-50 p-4 font-bengali text-gray-800 text-sm leading-relaxed">
              {questionBangla ? (
                <div dangerouslySetInnerHTML={{ __html: renderMarkdown(questionBangla) }} />
              ) : (
                <p className="text-gray-400 italic">কোনো বিবরণ নেই…</p>
              )}
            </div>
          ) : (
            <textarea
              {...register('questionBangla')}
              rows={8}
              className={`${inputClass(!!errors.questionBangla)} resize-y`}
              placeholder="সমস্যার বিবরণ লিখুন (মার্কডাউন সমর্থিত)"
            />
          )}
          {errors.questionBangla && (
            <p className="mt-1.5 text-xs text-red-600 font-bengali">{errors.questionBangla.message}</p>
          )}
        </div>

        {/* ক্যাটাগরি + কঠিনতা রেটিং */}
        <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
          <div>
            <label className="block mb-1.5 text-sm font-medium text-gray-700 font-bengali">
              ক্যাটাগরি <span className="text-red-500">*</span>
            </label>
            <select
              {...register('category')}
              className={`${inputClass(!!errors.category)} bg-white`}
            >
              <option value="">ক্যাটাগরি নির্বাচন করুন</option>
              {Object.entries(CATEGORY_LABELS).map(([value, label]) => (
                <option key={value} value={value}>{label}</option>
              ))}
            </select>
            {errors.category && (
              <p className="mt-1.5 text-xs text-red-600 font-bengali">{errors.category.message}</p>
            )}
          </div>

          <div>
            <label className="block mb-1.5 text-sm font-medium text-gray-700 font-bengali">
              কঠিনতা রেটিং (৮০০–৩৫০০) <span className="text-red-500">*</span>
            </label>
            <input
              type="number"
              {...register('difficultyRating', { valueAsNumber: true })}
              min={800}
              max={3500}
              step={50}
              className={inputClass(!!errors.difficultyRating)}
            />
            {errors.difficultyRating && (
              <p className="mt-1.5 text-xs text-red-600 font-bengali">{errors.difficultyRating.message}</p>
            )}
          </div>
        </div>

        {/* কঠিনতা স্তর */}
        <div>
          <label className="block mb-2 text-sm font-medium text-gray-700 font-bengali">
            কঠিনতা স্তর <span className="text-red-500">*</span>
          </label>
          <div className="flex flex-wrap gap-2">
            {DIFFICULTY_LEVELS.map(({ value, label, color }) => {
              const active = difficulty === value;
              const style = colorMap[color as DifficultyColor];
              return (
                <button
                  key={value}
                  type="button"
                  onClick={() => setValue('difficulty', value, { shouldDirty: true })}
                  className={`rounded-lg border px-3 py-2 text-sm font-semibold font-bengali transition-colors bg-white ${
                    active ? style.active : style.inactive
                  }`}
                >
                  {label}
                </button>
              );
            })}
          </div>
          {errors.difficulty && (
            <p className="mt-1.5 text-xs text-red-600 font-bengali">{errors.difficulty.message}</p>
          )}
        </div>

        {/* সমস্যার ধরন (toggle) */}
        <div>
          <label className="block mb-2 text-sm font-medium text-gray-700 font-bengali">
            সমস্যার ধরন <span className="text-red-500">*</span>
          </label>
          <div className="flex overflow-hidden rounded-lg border border-gray-200">
            {(['MCQ', 'SHORT_ANSWER'] as const).map((t) => (
              <button
                key={t}
                type="button"
                onClick={() => setValue('problemType', t, { shouldDirty: true })}
                className={`flex-1 py-2.5 text-sm font-semibold font-bengali transition-colors first:border-r first:border-gray-200 ${
                  problemType === t ? 'bg-primary-700 text-white' : 'bg-white text-gray-600 hover:bg-gray-50'
                }`}
              >
                {t === 'MCQ' ? 'বহুনির্বাচনী (MCQ)' : 'সংক্ষিপ্ত উত্তর'}
              </button>
            ))}
          </div>
        </div>

        {/* MCQ-specific fields */}
        {problemType === 'MCQ' && (
          <div className="rounded-xl border border-primary-100 bg-primary-50/30 p-4 space-y-4">
            <h3 className="text-sm font-semibold text-primary-800 font-bengali">বহুনির্বাচনী অপশন</h3>

            <div className="space-y-3">
              {MCQ_OPTIONS.map(({ key, label }) => {
                const fieldKey = `option${key}` as 'optionA' | 'optionB' | 'optionC' | 'optionD';
                const correctOption = watch('correctOption');
                const isSelected = correctOption === key;

                return (
                  <div key={key} className="flex items-center gap-3">
                    <div className="flex h-8 w-8 flex-shrink-0 items-center justify-center rounded-full bg-primary-100">
                      <span className="text-xs font-bold text-primary-700 font-bengali">{label}</span>
                    </div>

                    <input
                      {...register(fieldKey)}
                      className={`flex-1 rounded-lg border px-3.5 py-2 text-sm outline-none transition-colors focus:ring-2 focus:ring-primary-700/20 focus:border-primary-700 font-bengali ${
                        errors[fieldKey] ? 'border-red-400 bg-red-50/40' : 'border-gray-300 bg-white hover:border-gray-400'
                      }`}
                      placeholder={`${label} অপশন লিখুন`}
                    />

                    <label className="flex-shrink-0 cursor-pointer" title="সঠিক উত্তর">
                      <input
                        type="radio"
                        value={key}
                        checked={isSelected}
                        onChange={() => setValue('correctOption', key, { shouldDirty: true })}
                        className="sr-only"
                      />
                      <div
                        className={`h-5 w-5 rounded-full border-2 transition-colors ${
                          isSelected
                            ? 'border-primary-700 bg-primary-700'
                            : 'border-gray-300 bg-white hover:border-primary-400'
                        } flex items-center justify-center`}
                      >
                        {isSelected && <div className="h-2 w-2 rounded-full bg-white" />}
                      </div>
                    </label>
                  </div>
                );
              })}
            </div>

            <p className="text-xs text-primary-600 font-bengali">
              রঙিন বৃত্তে ক্লিক করে সঠিক উত্তর নির্বাচন করুন
            </p>

            {errors.optionA && (
              <p className="text-xs text-red-600 font-bengali">{errors.optionA.message}</p>
            )}
            {errors.correctOption && (
              <p className="text-xs text-red-600 font-bengali">{errors.correctOption.message}</p>
            )}

            {/* Explanation */}
            <div>
              <label className="block mb-1.5 text-sm font-medium text-gray-700 font-bengali">
                ব্যাখ্যা <span className="text-gray-400">(ঐচ্ছিক)</span>
              </label>
              <textarea
                {...register('explanationBangla')}
                rows={3}
                className="w-full rounded-lg border border-gray-300 bg-white px-3.5 py-2.5 text-sm outline-none transition-colors focus:ring-2 focus:ring-primary-700/20 focus:border-primary-700 font-bengali resize-y hover:border-gray-400"
                placeholder="সঠিক উত্তরের ব্যাখ্যা লিখুন (ঐচ্ছিক)"
              />
            </div>
          </div>
        )}

        {/* Actions */}
        <div className="flex items-center gap-3 pt-2">
          <button
            type="button"
            onClick={() => router.push('/admin/problems')}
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
              'সমস্যা তৈরি করুন'
            ) : (
              'পরিবর্তন সংরক্ষণ করুন'
            )}
          </button>
        </div>
      </form>
    </>
  );
}
