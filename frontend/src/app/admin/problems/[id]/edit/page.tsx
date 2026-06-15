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

function buildOptionsPayload(data: ProblemFormValues) {
  if (data.type !== 'MCQ') return undefined;
  const texts: Record<string, string | undefined> = {
    A: data.optionA,
    B: data.optionB,
    C: data.optionC,
    D: data.optionD,
  };
  return (['A', 'B', 'C', 'D'] as const).map((key) => ({
    text: texts[key] ?? '',
    isCorrect: data.correctOption === key,
  }));
}

export default function EditProblemPage({ params }: Props) {
  const { id } = use(params);
  const problemId = Number(id);
  const router = useRouter();

  const { data: problem, isLoading } = useAdminProblem(isNaN(problemId) ? null : problemId);
  const updateMutation = useUpdateProblem(problemId);

  const handleSubmit = async (data: ProblemFormValues) => {
    await updateMutation.mutateAsync({
      title: data.title,
      statement: data.statement,
      category: data.category,
      difficulty: data.difficulty,
      difficultyLevel: data.difficultyLevel,
      type: data.type,
      options: buildOptionsPayload(data),
      explanation: data.explanation,
    });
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
        <p className="mt-1 text-sm text-gray-500 font-bengali line-clamp-1">{problem.title}</p>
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
