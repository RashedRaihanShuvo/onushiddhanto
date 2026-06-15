'use client';

import { useRouter } from 'next/navigation';
import { ArrowLeft } from 'lucide-react';
import { ProblemForm } from '@/components/admin/ProblemForm';
import { useCreateProblem } from '@/lib/hooks/useAdmin';
import type { ProblemFormValues } from '@/lib/validators/admin.schema';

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

export default function NewProblemPage() {
  const router = useRouter();
  const createMutation = useCreateProblem();

  const handleSubmit = async (data: ProblemFormValues) => {
    await createMutation.mutateAsync(buildPayload(data));
    router.push('/admin/problems');
  };

  return (
    <div className="mx-auto max-w-2xl space-y-6 animate-fade-in">
      <div>
        <button
          onClick={() => router.push('/admin/problems')}
          className="mb-4 flex items-center gap-1.5 text-sm text-gray-500 hover:text-gray-700 transition-colors font-bengali"
        >
          <ArrowLeft className="h-4 w-4" /> সমস্যার তালিকায় ফিরুন
        </button>
        <h1 className="text-2xl font-bold text-gray-900 font-bengali">নতুন সমস্যা তৈরি</h1>
        <p className="mt-1 text-sm text-gray-500 font-bengali">
          নিচে তথ্য পূরণ করুন। তৈরির পরে খসড়া হিসেবে সংরক্ষিত হবে।
        </p>
      </div>

      <div className="rounded-xl border border-gray-200 bg-white p-6">
        <ProblemForm
          onSubmit={handleSubmit}
          isSubmitting={createMutation.isPending}
          mode="create"
        />
      </div>
    </div>
  );
}
