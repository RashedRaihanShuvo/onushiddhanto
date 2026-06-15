'use client';

import { useRouter } from 'next/navigation';
import { ArrowLeft } from 'lucide-react';
import { ContestForm } from '@/components/admin/ContestForm';
import { useCreateContest } from '@/lib/hooks/useAdmin';
import { adminContestApi } from '@/lib/api/admin.api';
import type { ContestFormValues } from '@/lib/validators/admin.schema';
import type { ContestProblem } from '@/lib/types/contest.types';

export default function NewContestPage() {
  const router = useRouter();
  const createMutation = useCreateContest();

  const handleSubmit = async (data: ContestFormValues, problems: ContestProblem[]) => {
    // 1. Create the contest
    const contest = await createMutation.mutateAsync({
      title: data.title,
      description: data.description,
      startTime: new Date(data.startTime).toISOString(),
      durationMinutes: data.durationMinutes,
    });

    // 2. Add each problem in order
    for (const problem of problems) {
      try {
        await adminContestApi.addProblem(contest.id, problem.id);
      } catch {
        // Best effort — continue even if one fails
      }
    }

    router.push('/admin/contests');
  };

  return (
    <div className="mx-auto max-w-2xl space-y-6 animate-fade-in">
      <div>
        <button
          onClick={() => router.push('/admin/contests')}
          className="mb-4 flex items-center gap-1.5 text-sm text-gray-500 hover:text-gray-700 transition-colors font-bengali"
        >
          <ArrowLeft className="h-4 w-4" /> প্রতিযোগিতার তালিকায় ফিরুন
        </button>
        <h1 className="text-2xl font-bold text-gray-900 font-bengali">নতুন প্রতিযোগিতা তৈরি</h1>
        <p className="mt-1 text-sm text-gray-500 font-bengali">
          তথ্য পূরণ করুন এবং প্রকাশিত সমস্যা যোগ করুন।
        </p>
      </div>

      <div className="rounded-xl border border-gray-200 bg-white p-6">
        <ContestForm
          onSubmit={handleSubmit}
          isSubmitting={createMutation.isPending}
          mode="create"
        />
      </div>
    </div>
  );
}
