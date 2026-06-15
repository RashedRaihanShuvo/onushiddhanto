'use client';

import { useState } from 'react';
import Link from 'next/link';
import { Plus, Search, ChevronLeft, ChevronRight, Pencil, Trash2, Send } from 'lucide-react';
import { useAdminProblems, useDeleteProblem, usePublishProblem } from '@/lib/hooks/useAdmin';
import { EmptyState } from '@/components/shared/EmptyState';
import { Toast, type ToastData } from '@/components/shared/Toast';
import { toBengaliNumber } from '@/lib/utils/format';
import { CATEGORY_LABELS } from '@/lib/types/problem.types';
import type { AdminProblemFilter } from '@/lib/api/admin.api';

const STATUS_OPTIONS = [
  { key: '', label: 'সব' },
  { key: 'PUBLISHED', label: 'প্রকাশিত' },
  { key: 'DRAFT', label: 'খসড়া' },
];

const CATEGORY_OPTIONS = [
  { key: '', label: 'সব ক্যাটাগরি' },
  ...Object.entries(CATEGORY_LABELS).map(([key, label]) => ({ key, label })),
];

const DIFFICULTY_OPTIONS = [
  { key: '', label: 'সব কঠিনত্ব' },
  { key: 'EASY', label: 'সহজ' },
  { key: 'MEDIUM', label: 'মধ্যম' },
  { key: 'HARD', label: 'কঠিন' },
];

const STATUS_BADGE: Record<string, string> = {
  PUBLISHED: 'bg-green-100 text-green-700',
  DRAFT: 'bg-gray-100 text-gray-600',
};

const STATUS_LABEL: Record<string, string> = {
  PUBLISHED: 'প্রকাশিত',
  DRAFT: 'খসড়া',
};

const DIFFICULTY_BADGE: Record<string, string> = {
  BEGINNER: 'bg-teal-100 text-teal-700',
  EASY: 'bg-green-100 text-green-700',
  MEDIUM: 'bg-amber-100 text-amber-700',
  HARD: 'bg-red-100 text-red-700',
  EXPERT: 'bg-purple-100 text-purple-700',
};

function TableSkeleton() {
  return (
    <div className="animate-pulse space-y-2">
      {Array.from({ length: 6 }).map((_, i) => (
        <div key={i} className="flex gap-4 rounded-lg bg-gray-100 px-4 py-3.5">
          <div className="h-4 bg-gray-200 rounded flex-1" />
          <div className="h-4 bg-gray-200 rounded w-24" />
          <div className="h-4 bg-gray-200 rounded w-16" />
          <div className="h-4 bg-gray-200 rounded w-20" />
        </div>
      ))}
    </div>
  );
}

export default function AdminProblemsPage() {
  const [filter, setFilter] = useState<AdminProblemFilter>({ page: 0, size: 20 });
  const [search, setSearch] = useState('');
  const [toast, setToast] = useState<ToastData | null>(null);
  const [confirmDelete, setConfirmDelete] = useState<string | null>(null);

  const { data, isLoading } = useAdminProblems(filter);
  const deleteMutation = useDeleteProblem();
  const publishMutation = usePublishProblem();

  const page = filter.page ?? 0;
  const totalPages = data?.totalPages ?? 1;

  const updateFilter = (patch: Partial<AdminProblemFilter>) => {
    setFilter((f) => ({ ...f, ...patch, page: 0 }));
  };

  const handleSearchSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    updateFilter({ search: search || undefined });
  };

  const handlePublish = async (id: string) => {
    try {
      await publishMutation.mutateAsync(id);
      setToast({ message: 'সমস্যাটি সফলভাবে প্রকাশিত হয়েছে!', type: 'success' });
    } catch {
      setToast({ message: 'প্রকাশ করতে ব্যর্থ হয়েছে।', type: 'error' });
    }
  };

  const handleDelete = async (id: string) => {
    try {
      await deleteMutation.mutateAsync(id);
      setConfirmDelete(null);
      setToast({ message: 'সমস্যাটি মুছে ফেলা হয়েছে।', type: 'success' });
    } catch {
      setToast({ message: 'মুছতে ব্যর্থ হয়েছে।', type: 'error' });
    }
  };

  return (
    <>
      {toast && <Toast {...toast} onClose={() => setToast(null)} />}

      {/* Delete confirm modal */}
      {confirmDelete !== null && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/40 px-4">
          <div className="w-full max-w-sm rounded-xl bg-white p-6 shadow-xl">
            <h3 className="text-base font-semibold text-gray-900 font-bengali">সমস্যা মুছবেন?</h3>
            <p className="mt-2 text-sm text-gray-500 font-bengali">
              এই কাজটি পূর্বাবস্থায় ফেরানো যাবে না।
            </p>
            <div className="mt-5 flex gap-3">
              <button
                onClick={() => setConfirmDelete(null)}
                className="flex-1 rounded-lg border border-gray-300 bg-white py-2 text-sm font-medium text-gray-700 hover:bg-gray-50 font-bengali"
              >
                বাতিল
              </button>
              <button
                onClick={() => handleDelete(confirmDelete)}
                disabled={deleteMutation.isPending}
                className="flex-1 rounded-lg bg-red-600 py-2 text-sm font-semibold text-white hover:bg-red-700 disabled:opacity-60 font-bengali"
              >
                {deleteMutation.isPending ? 'মুছছে…' : 'মুছে দিন'}
              </button>
            </div>
          </div>
        </div>
      )}

      <div className="space-y-6 animate-fade-in">
        {/* Header */}
        <div className="flex flex-wrap items-center justify-between gap-3">
          <div>
            <h1 className="text-2xl font-bold text-gray-900 font-bengali">সমস্যা ব্যবস্থাপনা</h1>
            {data && (
              <p className="mt-0.5 text-sm text-gray-500 font-bengali">
                মোট {toBengaliNumber(data.totalElements)} টি সমস্যা
              </p>
            )}
          </div>
          <Link
            href="/admin/problems/new"
            className="flex items-center gap-2 rounded-xl bg-primary-700 px-4 py-2.5 text-sm font-semibold text-white hover:bg-primary-800 transition-colors font-bengali"
          >
            <Plus className="h-4 w-4" />
            নতুন সমস্যা যোগ করুন
          </Link>
        </div>

        {/* Filters */}
        <div className="flex flex-wrap gap-3">
          {/* Search */}
          <form onSubmit={handleSearchSubmit} className="relative flex-1 min-w-[200px]">
            <Search className="absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-gray-400" />
            <input
              value={search}
              onChange={(e) => setSearch(e.target.value)}
              placeholder="শিরোনাম অনুযায়ী খুঁজুন…"
              className="w-full rounded-lg border border-gray-200 bg-white py-2.5 pl-10 pr-4 text-sm focus:border-primary-700 focus:outline-none focus:ring-2 focus:ring-primary-100 font-bengali"
            />
          </form>

          {/* Status */}
          <select
            value={filter.publicationStatus ?? ''}
            onChange={(e) => updateFilter({ publicationStatus: e.target.value as AdminProblemFilter['publicationStatus'] })}
            className="rounded-lg border border-gray-200 bg-white px-3 py-2.5 text-sm text-gray-700 focus:border-primary-700 focus:outline-none font-bengali"
          >
            {STATUS_OPTIONS.map(({ key, label }) => (
              <option key={key} value={key}>{label}</option>
            ))}
          </select>

          {/* Category */}
          <select
            value={filter.category ?? ''}
            onChange={(e) => updateFilter({ category: e.target.value })}
            className="rounded-lg border border-gray-200 bg-white px-3 py-2.5 text-sm text-gray-700 focus:border-primary-700 focus:outline-none font-bengali"
          >
            {CATEGORY_OPTIONS.map(({ key, label }) => (
              <option key={key} value={key}>{label}</option>
            ))}
          </select>

          {/* Difficulty */}
          <select
            value={filter.difficulty ?? ''}
            onChange={(e) => updateFilter({ difficulty: e.target.value })}
            className="rounded-lg border border-gray-200 bg-white px-3 py-2.5 text-sm text-gray-700 focus:border-primary-700 focus:outline-none font-bengali"
          >
            {DIFFICULTY_OPTIONS.map(({ key, label }) => (
              <option key={key} value={key}>{label}</option>
            ))}
          </select>
        </div>

        {/* Table */}
        {isLoading ? (
          <TableSkeleton />
        ) : !data?.content?.length ? (
          <EmptyState
            title="কোনো সমস্যা পাওয়া যায়নি"
            description="নতুন সমস্যা তৈরি করুন বা ভিন্ন ফিল্টার দিয়ে খুঁজুন।"
            action={
              <Link
                href="/admin/problems/new"
                className="inline-flex items-center gap-2 rounded-xl bg-primary-700 px-4 py-2.5 text-sm font-semibold text-white hover:bg-primary-800 font-bengali"
              >
                <Plus className="h-4 w-4" /> নতুন সমস্যা যোগ করুন
              </Link>
            }
          />
        ) : (
          <div className="rounded-xl border border-gray-200 bg-white overflow-hidden">
            <div className="overflow-x-auto">
              <table className="w-full text-sm">
                <thead>
                  <tr className="border-b border-gray-100 bg-gray-50">
                    <th className="px-4 py-3 text-left text-xs font-semibold text-gray-500 uppercase tracking-wide font-bengali">শিরোনাম</th>
                    <th className="px-4 py-3 text-left text-xs font-semibold text-gray-500 uppercase tracking-wide font-bengali hidden sm:table-cell">ক্যাটাগরি</th>
                    <th className="px-4 py-3 text-left text-xs font-semibold text-gray-500 uppercase tracking-wide font-bengali hidden md:table-cell">কঠিনত্ব</th>
                    <th className="px-4 py-3 text-left text-xs font-semibold text-gray-500 uppercase tracking-wide font-bengali">অবস্থা</th>
                    <th className="px-4 py-3 text-right text-xs font-semibold text-gray-500 uppercase tracking-wide font-bengali">কার্যক্রম</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-gray-50">
                  {data.content.map((problem) => (
                    <tr key={problem.id} className="hover:bg-gray-50 transition-colors">
                      <td className="px-4 py-3.5">
                        <div>
                          <p className="font-medium text-gray-800 font-bengali line-clamp-1">{problem.titleBangla}</p>
                          <p className="text-xs text-gray-400 font-bengali mt-0.5 sm:hidden">
                            {CATEGORY_LABELS[problem.category as keyof typeof CATEGORY_LABELS] ?? problem.category}
                          </p>
                        </div>
                      </td>
                      <td className="px-4 py-3.5 hidden sm:table-cell">
                        <span className="text-xs text-gray-600 font-bengali">
                          {CATEGORY_LABELS[problem.category as keyof typeof CATEGORY_LABELS] ?? problem.category}
                        </span>
                      </td>
                      <td className="px-4 py-3.5 hidden md:table-cell">
                        <span className={`inline-flex items-center rounded-full px-2 py-0.5 text-xs font-semibold font-bengali ${DIFFICULTY_BADGE[problem.difficulty] ?? 'bg-gray-100 text-gray-600'}`}>
                          {problem.difficulty}
                        </span>
                      </td>
                      <td className="px-4 py-3.5">
                        <span className={`inline-flex items-center rounded-full px-2.5 py-0.5 text-xs font-semibold font-bengali ${STATUS_BADGE[problem.status] ?? 'bg-gray-100 text-gray-600'}`}>
                          {STATUS_LABEL[problem.status] ?? problem.status}
                        </span>
                      </td>
                      <td className="px-4 py-3.5">
                        <div className="flex items-center justify-end gap-1">
                          {/* Edit */}
                          <Link
                            href={`/admin/problems/${problem.id}/edit`}
                            className="rounded-lg p-1.5 text-gray-400 hover:bg-primary-50 hover:text-primary-700 transition-colors"
                            title="সম্পাদনা"
                          >
                            <Pencil className="h-4 w-4" />
                          </Link>

                          {/* Publish (only for DRAFT) */}
                          {problem.status === 'DRAFT' && (
                            <button
                              onClick={() => handlePublish(problem.id)}
                              disabled={publishMutation.isPending}
                              className="rounded-lg p-1.5 text-gray-400 hover:bg-green-50 hover:text-green-600 disabled:opacity-40 transition-colors"
                              title="প্রকাশ করুন"
                            >
                              <Send className="h-4 w-4" />
                            </button>
                          )}

                          {/* Delete */}
                          <button
                            onClick={() => setConfirmDelete(problem.id)}
                            className="rounded-lg p-1.5 text-gray-400 hover:bg-red-50 hover:text-red-600 transition-colors"
                            title="মুছুন"
                          >
                            <Trash2 className="h-4 w-4" />
                          </button>
                        </div>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>

            {/* Pagination */}
            {totalPages > 1 && (
              <div className="flex items-center justify-center gap-4 border-t border-gray-100 px-4 py-3">
                <button
                  onClick={() => setFilter((f) => ({ ...f, page: Math.max(0, page - 1) }))}
                  disabled={page === 0}
                  className="flex items-center gap-1 rounded-lg px-3 py-1.5 text-sm font-medium text-gray-600 hover:bg-gray-100 disabled:opacity-40 disabled:cursor-not-allowed font-bengali"
                >
                  <ChevronLeft className="h-4 w-4" /> আগে
                </button>
                <span className="text-sm text-gray-500 font-bengali">
                  {toBengaliNumber(page + 1)} / {toBengaliNumber(totalPages)}
                </span>
                <button
                  onClick={() => setFilter((f) => ({ ...f, page: Math.min(totalPages - 1, page + 1) }))}
                  disabled={page >= totalPages - 1}
                  className="flex items-center gap-1 rounded-lg px-3 py-1.5 text-sm font-medium text-gray-600 hover:bg-gray-100 disabled:opacity-40 disabled:cursor-not-allowed font-bengali"
                >
                  পরে <ChevronRight className="h-4 w-4" />
                </button>
              </div>
            )}
          </div>
        )}
      </div>
    </>
  );
}
