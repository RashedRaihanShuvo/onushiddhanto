'use client';

import { use } from 'react';
import { useRouter } from 'next/navigation';
import { ArrowLeft } from 'lucide-react';
import { ContestForm } from '@/components/admin/ContestForm';
import { useAdminContest, useUpdateContest } from '@/lib/hooks/useAdmin';
import { adminContestApi } from '@/lib/api/admin.api';
import type { ContestFormValues } from '@/lib/validators/admin.schema';
import type { ContestProblem } from '@/lib/types/contest.types';

interface Props {
  params: Promise<{ id: string }>;
}

export default function EditContestPage({ params }: Props) {
  const { id } = use(params);
  const contestId = Number(id);
  const router = useRouter();

  const { data: contest, isLoading } = useAdminContest(isNaN(contestId) ? null : contestId);
  const updateMutation = useUpdateContest(contestId);

  const handleSubmit = async (data: ContestFormValues, problems: ContestProblem[]) => {
    // 1. Update contest details
    await updateMutation.mutateAsync({
      title: data.title,
      description: data.description,
      startTime: new Date(data.startTime).toISOString(),
      durationMinutes: data.durationMinutes,
    });

    // 2. Add new problems that aren't already in the contest
    const existingIds = new Set((contest?.problems ?? []).map((p) => p.id));
    for (const problem of problems) {
      if (!existingIds.has(problem.id)) {
        try {
          await adminContestApi.addProblem(contestId, problem.id);
        } catch {
          // Best effort
        }
      }
    }

    router.push('/admin/contests');
  };

  if (isLoading) {
    return (
      <div className="mx-auto max-w-2xl">
        <div className="animate-pulse space-y-4 rounded-xl border border-gray-200 bg-white p-6">
          {Array.from({ length: 5 }).map((_, i) => (
            <div key={i} className="h-10 bg-gray-100 rounded-lg" />
          ))}
        </div>
      </div>
    );
  }

  if (!contest) {
    return (
      <div className="mx-auto max-w-2xl text-center py-16">
        <p className="text-gray-500 font-bengali">প্রতিযোগিতাটি পাওয়া যায়নি।</p>
      </div>
    );
  }

  return (
    <div className="mx-auto max-w-2xl space-y-6 animate-fade-in">
      <div>
        <button
          onClick={() => router.push('/admin/contests')}
          className="mb-4 flex items-center gap-1.5 text-sm text-gray-500 hover:text-gray-700 transition-colors font-bengali"
        >
          <ArrowLeft className="h-4 w-4" /> প্রতিযোগিতার তালিকায় ফিরুন
        </button>
        <h1 className="text-2xl font-bold text-gray-900 font-bengali">প্রতিযোগিতা সম্পাদনা</h1>
        <p className="mt-1 text-sm text-gray-500 font-bengali line-clamp-1">{contest.title}</p>
      </div>

      <div className="rounded-xl border border-gray-200 bg-white p-6">
        <ContestForm
          contest={contest}
          onSubmit={handleSubmit}
          isSubmitting={updateMutation.isPending}
          mode="edit"
        />
      </div>
    </div>
  );
}
