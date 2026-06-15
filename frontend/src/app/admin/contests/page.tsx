'use client';

import { useState } from 'react';
import Link from 'next/link';
import { Plus, Pencil, Calendar, X, ChevronLeft, ChevronRight } from 'lucide-react';
import { useAdminContests, useScheduleContest, useCancelContest } from '@/lib/hooks/useAdmin';
import { EmptyState } from '@/components/shared/EmptyState';
import { Toast, type ToastData } from '@/components/shared/Toast';
import { toBengaliNumber } from '@/lib/utils/format';
import type { ContestStatus } from '@/lib/types/contest.types';

const STATUS_BADGE: Record<ContestStatus, string> = {
  DRAFT: 'bg-gray-100 text-gray-600',
  SCHEDULED: 'bg-blue-100 text-blue-700',
  LIVE: 'bg-green-100 text-green-700',
  ENDED: 'bg-orange-100 text-orange-700',
  RATED: 'bg-purple-100 text-purple-700',
};

const STATUS_LABEL: Record<ContestStatus, string> = {
  DRAFT: 'খসড়া',
  SCHEDULED: 'নির্ধারিত',
  LIVE: 'চলমান',
  ENDED: 'সমাপ্ত',
  RATED: 'রেটিং দেওয়া হয়েছে',
};

function formatDateTime(iso: string): string {
  try {
    const d = new Date(iso);
    return d.toLocaleString('bn-BD', {
      year: 'numeric',
      month: 'short',
      day: 'numeric',
      hour: '2-digit',
      minute: '2-digit',
    });
  } catch {
    return iso;
  }
}

function TableSkeleton() {
  return (
    <div className="animate-pulse space-y-2">
      {Array.from({ length: 5 }).map((_, i) => (
        <div key={i} className="flex gap-4 rounded-lg bg-gray-100 px-4 py-3.5">
          <div className="h-4 bg-gray-200 rounded flex-1" />
          <div className="h-4 bg-gray-200 rounded w-32" />
          <div className="h-4 bg-gray-200 rounded w-20" />
          <div className="h-4 bg-gray-200 rounded w-24" />
        </div>
      ))}
    </div>
  );
}

export default function AdminContestsPage() {
  const [page, setPage] = useState(0);
  const [toast, setToast] = useState<ToastData | null>(null);
  const [confirmCancel, setConfirmCancel] = useState<number | null>(null);

  const { data, isLoading } = useAdminContests(page);
  const scheduleMutation = useScheduleContest();
  const cancelMutation = useCancelContest();

  const totalPages = data?.totalPages ?? 1;

  const handleSchedule = async (id: number) => {
    try {
      await scheduleMutation.mutateAsync(id);
      setToast({ message: 'প্রতিযোগিতাটি সফলভাবে নির্ধারিত হয়েছে!', type: 'success' });
    } catch {
      setToast({ message: 'নির্ধারণ করতে ব্যর্থ হয়েছে।', type: 'error' });
    }
  };

  const handleCancel = async (id: number) => {
    try {
      await cancelMutation.mutateAsync(id);
      setConfirmCancel(null);
      setToast({ message: 'প্রতিযোগিতাটি বাতিল করা হয়েছে।', type: 'success' });
    } catch {
      setToast({ message: 'বাতিল করতে ব্যর্থ হয়েছে।', type: 'error' });
    }
  };

  return (
    <>
      {toast && <Toast {...toast} onClose={() => setToast(null)} />}

      {/* Cancel confirm */}
      {confirmCancel !== null && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/40 px-4">
          <div className="w-full max-w-sm rounded-xl bg-white p-6 shadow-xl">
            <h3 className="text-base font-semibold text-gray-900 font-bengali">প্রতিযোগিতা বাতিল করবেন?</h3>
            <p className="mt-2 text-sm text-gray-500 font-bengali">
              এই প্রতিযোগিতাটি বাতিল করলে অংশগ্রহণকারীদের জানানো হবে।
            </p>
            <div className="mt-5 flex gap-3">
              <button
                onClick={() => setConfirmCancel(null)}
                className="flex-1 rounded-lg border border-gray-300 bg-white py-2 text-sm font-medium text-gray-700 hover:bg-gray-50 font-bengali"
              >
                না, ফিরে যাই
              </button>
              <button
                onClick={() => handleCancel(confirmCancel)}
                disabled={cancelMutation.isPending}
                className="flex-1 rounded-lg bg-red-600 py-2 text-sm font-semibold text-white hover:bg-red-700 disabled:opacity-60 font-bengali"
              >
                {cancelMutation.isPending ? 'বাতিল হচ্ছে…' : 'বাতিল করুন'}
              </button>
            </div>
          </div>
        </div>
      )}

      <div className="space-y-6 animate-fade-in">
        {/* Header */}
        <div className="flex flex-wrap items-center justify-between gap-3">
          <div>
            <h1 className="text-2xl font-bold text-gray-900 font-bengali">প্রতিযোগিতা ব্যবস্থাপনা</h1>
            {data && (
              <p className="mt-0.5 text-sm text-gray-500 font-bengali">
                মোট {toBengaliNumber(data.totalElements)} টি প্রতিযোগিতা
              </p>
            )}
          </div>
          <Link
            href="/admin/contests/new"
            className="flex items-center gap-2 rounded-xl bg-primary-700 px-4 py-2.5 text-sm font-semibold text-white hover:bg-primary-800 transition-colors font-bengali"
          >
            <Plus className="h-4 w-4" />
            নতুন প্রতিযোগিতা তৈরি করুন
          </Link>
        </div>

        {/* Table */}
        {isLoading ? (
          <TableSkeleton />
        ) : !data?.content?.length ? (
          <EmptyState
            title="কোনো প্রতিযোগিতা পাওয়া যায়নি"
            description="নতুন প্রতিযোগিতা তৈরি করুন।"
            action={
              <Link
                href="/admin/contests/new"
                className="inline-flex items-center gap-2 rounded-xl bg-primary-700 px-4 py-2.5 text-sm font-semibold text-white hover:bg-primary-800 font-bengali"
              >
                <Plus className="h-4 w-4" /> নতুন প্রতিযোগিতা তৈরি করুন
              </Link>
            }
          />
        ) : (
          <div className="rounded-xl border border-gray-200 bg-white overflow-hidden">
            <div className="overflow-x-auto">
              <table className="w-full text-sm">
                <thead>
                  <tr className="border-b border-gray-100 bg-gray-50">
                    <th className="px-4 py-3 text-left text-xs font-semibold text-gray-500 uppercase tracking-wide font-bengali">নাম</th>
                    <th className="px-4 py-3 text-left text-xs font-semibold text-gray-500 uppercase tracking-wide font-bengali hidden sm:table-cell">শুরুর সময়</th>
                    <th className="px-4 py-3 text-left text-xs font-semibold text-gray-500 uppercase tracking-wide font-bengali hidden md:table-cell">সমস্যা</th>
                    <th className="px-4 py-3 text-left text-xs font-semibold text-gray-500 uppercase tracking-wide font-bengali">অবস্থা</th>
                    <th className="px-4 py-3 text-right text-xs font-semibold text-gray-500 uppercase tracking-wide font-bengali">কার্যক্রম</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-gray-50">
                  {data.content.map((contest) => (
                    <tr key={contest.id} className="hover:bg-gray-50 transition-colors">
                      <td className="px-4 py-3.5">
                        <p className="font-medium text-gray-800 font-bengali line-clamp-1">{contest.title}</p>
                        <p className="text-xs text-gray-400 font-bengali mt-0.5 sm:hidden">
                          {formatDateTime(contest.startTime)}
                        </p>
                      </td>
                      <td className="px-4 py-3.5 hidden sm:table-cell">
                        <span className="text-xs text-gray-600 font-bengali">{formatDateTime(contest.startTime)}</span>
                      </td>
                      <td className="px-4 py-3.5 hidden md:table-cell">
                        <span className="text-xs text-gray-600 font-bengali">
                          {toBengaliNumber(contest.problems?.length ?? 0)} টি
                        </span>
                      </td>
                      <td className="px-4 py-3.5">
                        <span className={`inline-flex items-center rounded-full px-2.5 py-0.5 text-xs font-semibold font-bengali ${STATUS_BADGE[contest.status] ?? 'bg-gray-100 text-gray-600'}`}>
                          {STATUS_LABEL[contest.status] ?? contest.status}
                        </span>
                      </td>
                      <td className="px-4 py-3.5">
                        <div className="flex items-center justify-end gap-1">
                          {/* Edit */}
                          <Link
                            href={`/admin/contests/${contest.id}/edit`}
                            className="rounded-lg p-1.5 text-gray-400 hover:bg-primary-50 hover:text-primary-700 transition-colors"
                            title="সম্পাদনা"
                          >
                            <Pencil className="h-4 w-4" />
                          </Link>

                          {/* Schedule (only for DRAFT) */}
                          {contest.status === 'DRAFT' && (
                            <button
                              onClick={() => handleSchedule(contest.id)}
                              disabled={scheduleMutation.isPending}
                              className="rounded-lg p-1.5 text-gray-400 hover:bg-blue-50 hover:text-blue-600 disabled:opacity-40 transition-colors"
                              title="নির্ধারণ করুন"
                            >
                              <Calendar className="h-4 w-4" />
                            </button>
                          )}

                          {/* Cancel (DRAFT or SCHEDULED) */}
                          {(contest.status === 'DRAFT' || contest.status === 'SCHEDULED') && (
                            <button
                              onClick={() => setConfirmCancel(contest.id)}
                              className="rounded-lg p-1.5 text-gray-400 hover:bg-red-50 hover:text-red-600 transition-colors"
                              title="বাতিল করুন"
                            >
                              <X className="h-4 w-4" />
                            </button>
                          )}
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
                  onClick={() => setPage((p) => Math.max(0, p - 1))}
                  disabled={page === 0}
                  className="flex items-center gap-1 rounded-lg px-3 py-1.5 text-sm font-medium text-gray-600 hover:bg-gray-100 disabled:opacity-40 disabled:cursor-not-allowed font-bengali"
                >
                  <ChevronLeft className="h-4 w-4" /> আগে
                </button>
                <span className="text-sm text-gray-500 font-bengali">
                  {toBengaliNumber(page + 1)} / {toBengaliNumber(totalPages)}
                </span>
                <button
                  onClick={() => setPage((p) => Math.min(totalPages - 1, p + 1))}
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
