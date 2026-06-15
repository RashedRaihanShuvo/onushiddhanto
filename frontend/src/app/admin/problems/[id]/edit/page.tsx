'use client';

import { use } from 'react';
import { useRouter } from 'next/navigation';
import { ArrowLeft } from 'lucide-react';
import { ProblemForm } from '@/components/admin/ProblemForm';
import { useAdminProblem, useUpdateProblem } from '@/lib/hooks/useAdmin';
import type { ProblemFormValues } from '@/lib/validators/admin.schema';

interface Props {
  params: Promise<{ id: string }>;
}

function buildPayload(data: ProblemFormValues) {
  const options =
    data.problemType === 'MCQ'
      ? (
          ['A', 'B', 'C', 'D'] as const
        ).map((key) => ({
          optionKey: key,
          optionTextBangla: ({
            A: data.optionA,
            B: data.optionB,
            C: data.optionC,
            D: data.optionD,
          }[key] ?? ''),
        }))
      : undefined;

  return {
    titleBangla: data.titleBangla,
    questionBangla: data.questionBangla,
    explanationBangla: data.explanationBangla || undefined,
    category: data.category,
    difficulty: data.difficulty,
    problemType: data.problemType,
    difficultyRating: data.difficultyRating,
    correctAnswer: data.problemType === 'MCQ' ? (data.correctOption ?? '') : data.questionBangla,
    options,
  };
}

export default function EditProblemPage({ params }: Props) {
  const { id } = use(params);
  const router = useRouter();

  const { data: problem, isLoading } = useAdminProblem(id || null);
  const updateMutation = useUpdateProblem(id);

  const handleSubmit = async (data: ProblemFormValues) => {
    await updateMutation.mutateAsync(buildPayload(data));
    router.push('/admin/problems');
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

  if (!problem) {
    return (
      <div className="mx-auto max-w-2xl text-center py-16">
        <p className="text-gray-500 font-bengali">সমস্যাটি পাওয়া যায়নি।</p>
      </div>
    );
  }

  return (
    <div className="mx-auto max-w-2xl space-y-6 animate-fade-in">
      <div>
        <button
          onClick={() => router.push('/admin/problems')}
          className="mb-4 flex items-center gap-1.5 text-sm text-gray-500 hover:text-gray-700 transition-colors font-bengali"
        >
          <ArrowLeft className="h-4 w-4" /> সমস্যার তালিকায় ফিরুন
        </button>
        <h1 className="text-2xl font-bold text-gray-900 font-bengali">সমস্যা সম্পাদনা</h1>
        <p className="mt-1 text-sm text-gray-500 font-bengali line-clamp-1">{problem.titleBangla}</p>
      </div>

      <div className="rounded-xl border border-gray-200 bg-white p-6">
        <ProblemForm
          problem={problem}
          onSubmit={handleSubmit}
          isSubmitting={updateMutation.isPending}
          mode="edit"
        />
      </div>
    </div>
  );
}
