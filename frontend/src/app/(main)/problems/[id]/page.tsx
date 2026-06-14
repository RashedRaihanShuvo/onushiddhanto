'use client';

import { useProblem } from '@/lib/hooks/useProblems';
import { LoadingSpinner } from '@/components/shared/LoadingSpinner';
import { getDifficultyInfo } from '@/lib/utils/rating';
import { toBengaliNumber } from '@/lib/utils/format';
import { ChevronLeft } from 'lucide-react';
import Link from 'next/link';
import { useState } from 'react';
import { useMutation } from '@tanstack/react-query';
import { submissionApi } from '@/lib/api/submission.api';

export default function ProblemDetailPage({ params }: { params: { id: string } }) {
  const id = parseInt(params.id, 10);
  const { data: problem, isLoading } = useProblem(id);
  const [selected, setSelected] = useState<number | null>(null);
  const [shortAnswer, setShortAnswer] = useState('');
  const [result, setResult] = useState<{ verdict: string; explanation?: string } | null>(null);

  const submitMutation = useMutation({
    mutationFn: () =>
      submissionApi.submitPractice({
        problemId: id,
        answer: problem?.type === 'MCQ' ? String(selected) : shortAnswer,
      }),
    onSuccess: (data) => setResult(data),
  });

  if (isLoading) return <LoadingSpinner text="সমস্যা লোড হচ্ছে..." />;
  if (!problem) return <p className="font-bengali text-gray-500 text-center py-16">সমস্যাটি পাওয়া যায়নি।</p>;

  const diff = getDifficultyInfo(problem.difficulty);

  return (
    <div className="max-w-3xl mx-auto space-y-6 animate-fade-in">
      <Link href="/problems" className="inline-flex items-center gap-1 text-sm text-gray-500 hover:text-primary-700 font-bengali">
        <ChevronLeft className="h-4 w-4" /> সমস্যার তালিকায় ফিরুন
      </Link>

      <div className="rounded-xl border border-gray-100 bg-white p-6 shadow-sm">
        <div className="flex items-start justify-between gap-4 mb-4">
          <h1 className="text-xl font-bold text-gray-900 font-bengali">{problem.title}</h1>
          <span className={`flex-shrink-0 text-sm font-semibold font-bengali ${diff.color}`}>{diff.label}</span>
        </div>

        <div className="flex gap-3 text-xs text-gray-400 font-bengali mb-6">
          <span className="rounded-full bg-gray-100 px-3 py-1">{problem.category}</span>
          <span className="rounded-full bg-gray-100 px-3 py-1">
            {problem.type === 'MCQ' ? 'বহুনির্বাচনী' : 'সংক্ষিপ্ত উত্তর'}
          </span>
          <span className="rounded-full bg-gray-100 px-3 py-1">
            {toBengaliNumber(problem.solveCount)} সমাধান
          </span>
        </div>

        <div className="prose prose-sm max-w-none text-gray-700 font-bengali leading-relaxed mb-8">
          <p>{problem.statement}</p>
        </div>

        {/* MCQ options */}
        {problem.type === 'MCQ' && problem.options && !result && (
          <div className="space-y-3">
            {problem.options.map((opt) => (
              <button
                key={opt.id}
                onClick={() => setSelected(opt.id)}
                className={`w-full text-left rounded-lg border-2 px-4 py-3 text-sm font-bengali transition-colors
                  ${selected === opt.id
                    ? 'border-primary-700 bg-primary-50 text-primary-900'
                    : 'border-gray-200 hover:border-primary-300 hover:bg-gray-50'
                  }`}
              >
                {opt.text}
              </button>
            ))}
          </div>
        )}

        {/* Short answer */}
        {problem.type === 'SHORT_ANSWER' && !result && (
          <textarea
            className="w-full rounded-lg border border-gray-300 p-3 text-sm font-bengali focus:border-primary-700 focus:outline-none focus:ring-2 focus:ring-primary-100"
            rows={3}
            placeholder="তোমার উত্তর এখানে লেখো..."
            value={shortAnswer}
            onChange={(e) => setShortAnswer(e.target.value)}
          />
        )}

        {/* Result */}
        {result && (
          <div className={`rounded-lg border p-4 font-bengali ${
            result.verdict === 'CORRECT'
              ? 'border-green-200 bg-green-50 text-green-800'
              : 'border-red-200 bg-red-50 text-red-800'
          }`}>
            <p className="font-bold">{result.verdict === 'CORRECT' ? '✓ সঠিক উত্তর!' : '✗ ভুল উত্তর'}</p>
            {result.explanation && <p className="mt-2 text-sm">{result.explanation}</p>}
            <button
              onClick={() => { setResult(null); setSelected(null); setShortAnswer(''); }}
              className="mt-3 text-sm underline hover:no-underline"
            >
              আবার চেষ্টা করো
            </button>
          </div>
        )}

        {!result && (
          <button
            onClick={() => submitMutation.mutate()}
            disabled={submitMutation.isPending || (problem.type === 'MCQ' ? selected === null : !shortAnswer.trim())}
            className="mt-6 w-full rounded-lg bg-primary-700 px-4 py-2.5 text-sm font-semibold text-white hover:bg-primary-800 disabled:opacity-50 transition-colors font-bengali"
          >
            {submitMutation.isPending ? 'জমা দেওয়া হচ্ছে...' : 'উত্তর জমা দাও'}
          </button>
        )}
      </div>
    </div>
  );
}
