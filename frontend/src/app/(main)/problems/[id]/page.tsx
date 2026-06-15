'use client';

import { useState, useCallback } from 'react';
import { useRouter } from 'next/navigation';
import Link from 'next/link';
import { ChevronLeft } from 'lucide-react';
import { useProblem, usePracticeSubmit, useRecommendedProblems } from '@/lib/hooks/useProblems';
import { VerdictDisplay } from '@/components/problem/VerdictDisplay';
import { toBengaliNumber } from '@/lib/utils/format';
import { CATEGORY_LABELS, CATEGORY_COLORS, DIFFICULTY_LABELS } from '@/lib/types/problem.types';
import type { SubmissionResult } from '@/lib/api/submission.api';
import type { ProblemCategory } from '@/lib/types/problem.types';

const OPTION_LABELS = ['ক', 'খ', 'গ', 'ঘ'];

const DIFF_BADGE: Record<string, string> = {
  সহজ: 'bg-green-100 text-green-700',
  মধ্যম: 'bg-amber-100 text-amber-700',
  কঠিন: 'bg-red-100 text-red-700',
  'অতি কঠিন': 'bg-red-200 text-red-800',
  শিক্ষার্থী: 'bg-teal-100 text-teal-700',
};

function optionStyle(
  optKey: string,
  selected: string | null,
  result: SubmissionResult | null,
): string {
  if (!result) {
    return selected === optKey
      ? 'border-primary-700 bg-primary-50 text-primary-900'
      : 'border-gray-200 text-gray-700 hover:border-primary-300 hover:bg-gray-50 cursor-pointer';
  }
  if (result.verdict === 'CORRECT' && selected === optKey) {
    return 'border-green-500 bg-green-50 text-green-800';
  }
  if (result.verdict === 'WRONG') {
    if (selected === optKey) return 'border-red-500 bg-red-50 text-red-800';
    if (result.correctAnswer === optKey) return 'border-green-500 bg-green-50 text-green-800';
  }
  return 'border-gray-100 bg-gray-50 text-gray-400';
}

function ProblemDetailSkeleton() {
  return (
    <div className="animate-pulse">
      <div className="h-4 bg-gray-200 rounded w-32 mb-6" />
      <div className="md:grid md:grid-cols-[1fr_380px] md:gap-6">
        <div className="rounded-xl border border-gray-100 bg-white p-6">
          <div className="h-6 bg-gray-200 rounded w-3/4 mb-4" />
          <div className="flex gap-2 mb-6">
            {[1, 2, 3].map((i) => (
              <div key={i} className="h-5 bg-gray-200 rounded-full w-20" />
            ))}
          </div>
          <div className="space-y-3">
            {[100, 90, 80, 75].map((w, i) => (
              <div key={i} className="h-4 bg-gray-200 rounded" style={{ width: `${w}%` }} />
            ))}
          </div>
        </div>
        <div className="rounded-xl border border-gray-100 bg-white p-6 mt-4 md:mt-0 space-y-3">
          {[1, 2, 3, 4].map((i) => (
            <div key={i} className="h-12 bg-gray-200 rounded-lg" />
          ))}
        </div>
      </div>
    </div>
  );
}

export default function ProblemDetailPage({ params }: { params: { id: string } }) {
  const id = params.id;
  const router = useRouter();

  const { data: problem, isLoading } = useProblem(id);
  const { data: recommended } = useRecommendedProblems();
  const submitMutation = usePracticeSubmit();

  const [activeTab, setActiveTab] = useState<'statement' | 'answer'>('statement');
  const [selected, setSelected] = useState<string | null>(null);
  const [shortAnswer, setShortAnswer] = useState('');
  const [result, setResult] = useState<SubmissionResult | null>(null);
  const [startTime] = useState(() => Date.now());

  const handleSubmit = () => {
    if (!problem) return;
    const submittedAnswer =
      problem.problemType === 'MCQ' ? (selected ?? '') : shortAnswer.trim();
    const timeTakenSeconds = Math.round((Date.now() - startTime) / 1000);
    submitMutation.mutate(
      { problemId: id, submittedAnswer, timeTakenSeconds },
      {
        onSuccess: (data) => {
          setResult(data);
          setActiveTab('answer');
        },
      },
    );
  };

  const handleRetry = () => {
    setResult(null);
    setSelected(null);
    setShortAnswer('');
  };

  const handleNext = useCallback(() => {
    const next = recommended?.find((p) => p.id !== id && !p.solved);
    router.push(next ? `/problems/${next.id}` : '/problems');
  }, [recommended, id, router]);

  if (isLoading) return <ProblemDetailSkeleton />;

  if (!problem) {
    return (
      <div className="py-20 text-center">
        <p className="text-gray-500 font-bengali">সমস্যাটি পাওয়া যায়নি।</p>
        <Link
          href="/problems"
          className="mt-4 inline-block text-sm text-primary-700 hover:underline font-bengali"
        >
          তালিকায় ফিরুন
        </Link>
      </div>
    );
  }

  const categoryKey = problem.category as ProblemCategory;
  const categoryLabel = CATEGORY_LABELS[categoryKey] ?? problem.category;
  const catColor = CATEGORY_COLORS[categoryKey] ?? { bg: 'bg-gray-100', text: 'text-gray-600' };
  const diffLabel = DIFFICULTY_LABELS[problem.difficulty] ?? problem.difficulty;
  const diffBadge = DIFF_BADGE[diffLabel] ?? 'bg-gray-100 text-gray-600';
  const canSubmit =
    problem.problemType === 'MCQ' ? selected !== null : shortAnswer.trim().length > 0;

  // ── Statement panel ──────────────────────────────────────────
  const StatementPanel = (
    <div className="rounded-xl border border-gray-100 bg-white shadow-sm overflow-hidden h-full">
      <div className="p-6 border-b border-gray-100">
        <div className="flex items-start gap-3 mb-4">
          <h1 className="flex-1 text-xl font-bold text-gray-900 font-bengali leading-snug">
            {problem.titleBangla}
          </h1>
          {problem.solved && (
            <span className="flex-shrink-0 rounded-full bg-green-100 px-2.5 py-1 text-xs font-semibold text-green-700 font-bengali">
              ✓ সমাধান করা
            </span>
          )}
        </div>
        <div className="flex flex-wrap gap-2 text-xs font-bengali">
          <span className={`rounded-full px-3 py-1 font-medium ${catColor.bg} ${catColor.text}`}>
            {categoryLabel}
          </span>
          <span className={`rounded-full px-3 py-1 font-semibold ${diffBadge}`}>
            {diffLabel}
          </span>
          <span className="rounded-full bg-gray-100 px-3 py-1 text-gray-500">
            রেটিং {toBengaliNumber(problem.difficultyRating)}
          </span>
          <span className="rounded-full bg-gray-100 px-3 py-1 text-gray-500">
            {problem.problemType === 'MCQ' ? 'বহুনির্বাচনী' : 'সংক্ষিপ্ত উত্তর'}
          </span>
        </div>
      </div>
      <div className="p-6">
        <p className="text-sm text-gray-800 font-bengali leading-loose whitespace-pre-wrap">
          {problem.questionBangla}
        </p>
      </div>
    </div>
  );

  // ── Submission panel ─────────────────────────────────────────
  const SubmissionPanel = (
    <div className="rounded-xl border border-gray-100 bg-white shadow-sm p-5 space-y-4">
      <h2 className="text-sm font-bold text-gray-700 font-bengali">
        {problem.problemType === 'MCQ' ? 'সঠিক উত্তর বেছে নাও' : 'তোমার উত্তর লেখো'}
      </h2>

      {/* MCQ options */}
      {problem.problemType === 'MCQ' && problem.options && (
        <div className="space-y-2.5">
          {problem.options.map((opt, idx) => (
            <button
              key={opt.optionKey}
              disabled={!!result}
              onClick={() => !result && setSelected(opt.optionKey)}
              className={`w-full text-left rounded-lg border-2 px-4 py-3 text-sm font-bengali transition-all flex items-start gap-3 ${optionStyle(
                opt.optionKey,
                selected,
                result,
              )}`}
            >
              <span className="flex-shrink-0 font-bold w-5">{OPTION_LABELS[idx]}.</span>
              <span>{opt.optionTextBangla}</span>
            </button>
          ))}
        </div>
      )}

      {/* Short answer */}
      {problem.problemType === 'SHORT_ANSWER' && (
        <textarea
          disabled={!!result}
          rows={4}
          placeholder="তোমার উত্তর এখানে লেখো..."
          value={shortAnswer}
          onChange={(e) => setShortAnswer(e.target.value)}
          className="w-full rounded-lg border border-gray-300 p-3 text-sm font-bengali focus:border-primary-700 focus:outline-none focus:ring-2 focus:ring-primary-100 disabled:bg-gray-50 disabled:text-gray-500 resize-none"
        />
      )}

      {/* Submit button */}
      {!result && (
        <button
          onClick={handleSubmit}
          disabled={!canSubmit || submitMutation.isPending}
          className="w-full rounded-lg bg-primary-700 px-4 py-3 text-sm font-bold text-white hover:bg-primary-800 disabled:opacity-50 disabled:cursor-not-allowed transition-colors font-bengali"
        >
          {submitMutation.isPending ? 'জমা দেওয়া হচ্ছে...' : 'উত্তর দাও'}
        </button>
      )}

      {/* Verdict */}
      {result && (
        <VerdictDisplay
          result={result}
          problem={problem}
          onNext={handleNext}
          onRetry={handleRetry}
        />
      )}
    </div>
  );

  return (
    <div className="animate-fade-in">
      {/* Back */}
      <Link
        href="/problems"
        className="inline-flex items-center gap-1 text-sm text-gray-500 hover:text-primary-700 font-bengali mb-5 transition-colors"
      >
        <ChevronLeft className="h-4 w-4" /> সমস্যার তালিকায় ফিরুন
      </Link>

      {/* Mobile tab bar */}
      <div className="flex md:hidden border-b border-gray-200 bg-white sticky top-0 z-10 -mx-4 px-4 mb-4">
        {(['statement', 'answer'] as const).map((tab) => (
          <button
            key={tab}
            onClick={() => setActiveTab(tab)}
            className={`flex-1 py-3 text-sm font-semibold font-bengali border-b-2 -mb-px transition-colors ${
              activeTab === tab
                ? 'border-primary-700 text-primary-700'
                : 'border-transparent text-gray-500'
            }`}
          >
            {tab === 'statement' ? 'সমস্যা' : 'উত্তর দাও'}
          </button>
        ))}
      </div>

      {/* Two-column layout (desktop) / single panel (mobile) */}
      <div className="md:grid md:grid-cols-[1fr_380px] md:gap-6 md:items-start">
        <div className={activeTab !== 'statement' ? 'hidden md:block' : ''}>{StatementPanel}</div>
        <div className={`${activeTab !== 'answer' ? 'hidden md:block' : ''} md:sticky md:top-6`}>
          {SubmissionPanel}
        </div>
      </div>
    </div>
  );
}
