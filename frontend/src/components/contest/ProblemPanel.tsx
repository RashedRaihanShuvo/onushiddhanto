'use client';

import { useState } from 'react';
import { CheckCircle2, XCircle, ChevronRight, RotateCcw } from 'lucide-react';
import { useContestProblems, useContestSubmit } from '@/lib/hooks/useContest';
import { useProblem } from '@/lib/hooks/useProblems';
import { useContestStore } from '@/lib/store/contest.store';
import { LoadingSpinner } from '@/components/shared/LoadingSpinner';
import { CATEGORY_LABELS, CATEGORY_COLORS, DIFFICULTY_LABELS } from '@/lib/types/problem.types';
import { toBengaliNumber } from '@/lib/utils/format';
import type { ContestProblemInfo } from '@/lib/types/contest.types';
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

interface Props {
  contestId: string;
}

export function ProblemPanel({ contestId }: Props) {
  const { data: problemList, isLoading } = useContestProblems(contestId, true);
  const { solvedProblems, selectedProblemId, markSolved, selectProblem } = useContestStore();
  const submitMutation = useContestSubmit(contestId);

  const [selected, setSelected] = useState<string | null>(null);
  const [shortAnswer, setShortAnswer] = useState('');
  const [result, setResult] = useState<SubmissionResult | null>(null);
  const [startTime, setStartTime] = useState(() => Date.now());

  // Load full problem detail when user selects a problem
  const { data: activeProblem, isLoading: loadingProblem } = useProblem(
    selectedProblemId ?? '',
  );

  function handleSelect(info: ContestProblemInfo) {
    selectProblem(info.problemId);
    setSelected(null);
    setShortAnswer('');
    setResult(null);
    setStartTime(Date.now());
  }

  function handleSubmit() {
    if (!activeProblem) return;
    const submittedAnswer =
      activeProblem.problemType === 'MCQ' ? (selected ?? '') : shortAnswer.trim();
    const timeTakenSeconds = Math.round((Date.now() - startTime) / 1000);
    submitMutation.mutate(
      { problemId: activeProblem.id, submittedAnswer, timeTakenSeconds },
      {
        onSuccess: (data) => {
          setResult(data);
          if (data.verdict === 'CORRECT') markSolved(activeProblem.id);
        },
      },
    );
  }

  function handleRetry() {
    setResult(null);
    setSelected(null);
    setShortAnswer('');
  }

  function handleNextProblem() {
    if (!problemList || !activeProblem) return;
    const idx = problemList.findIndex((p) => p.problemId === activeProblem.id);
    const next = problemList.find((p, i) => i > idx && !solvedProblems.includes(p.problemId));
    if (next) handleSelect(next);
  }

  function optionStyle(optKey: string): string {
    if (!result) {
      return selected === optKey
        ? 'border-primary-700 bg-primary-50 text-primary-900'
        : 'border-gray-200 text-gray-700 hover:border-primary-300 hover:bg-gray-50 cursor-pointer';
    }
    if (result.verdict === 'CORRECT' && selected === optKey)
      return 'border-green-500 bg-green-50 text-green-800';
    if (result.verdict === 'WRONG') {
      if (selected === optKey) return 'border-red-500 bg-red-50 text-red-800';
      if (result.correctAnswer === optKey) return 'border-green-500 bg-green-50 text-green-800';
    }
    return 'border-gray-100 bg-gray-50 text-gray-400';
  }

  if (isLoading) return <LoadingSpinner text="সমস্যা লোড হচ্ছে..." />;
  if (!problemList?.length) {
    return (
      <p className="py-8 text-center text-sm text-gray-400 font-bengali">
        কোনো সমস্যা পাওয়া যায়নি।
      </p>
    );
  }

  return (
    <div className="flex flex-col gap-4">
      {/* Problem list */}
      <div className="rounded-xl border border-gray-100 bg-white shadow-sm overflow-hidden">
        <div className="px-4 py-3 border-b border-gray-100">
          <h3 className="text-sm font-bold text-gray-700 font-bengali">সমস্যার তালিকা</h3>
        </div>
        <ul className="divide-y divide-gray-50">
          {problemList.map((info, idx) => {
            const isSolved = solvedProblems.includes(info.problemId);
            const isActive = selectedProblemId === info.problemId;
            return (
              <li key={info.problemId}>
                <button
                  onClick={() => handleSelect(info)}
                  className={`w-full text-left px-4 py-3 flex items-center gap-3 transition-colors text-sm font-bengali ${
                    isActive ? 'bg-primary-50' : 'hover:bg-gray-50'
                  }`}
                >
                  <span
                    className={`flex-shrink-0 w-6 h-6 rounded-full flex items-center justify-center text-xs font-bold ${
                      isSolved ? 'bg-green-100 text-green-600' : 'bg-gray-100 text-gray-500'
                    }`}
                  >
                    {isSolved ? '✓' : toBengaliNumber(idx + 1)}
                  </span>
                  <span
                    className={`flex-1 font-medium line-clamp-1 ${
                      isActive ? 'text-primary-700' : 'text-gray-800'
                    }`}
                  >
                    {info.titleBangla}
                  </span>
                  {isSolved && (
                    <span className="text-xs text-green-500 font-semibold flex-shrink-0">
                      সমাধান ✓
                    </span>
                  )}
                </button>
              </li>
            );
          })}
        </ul>
      </div>

      {/* Active problem + answer form */}
      {selectedProblemId ? (
        loadingProblem ? (
          <LoadingSpinner text="সমস্যা লোড হচ্ছে..." />
        ) : activeProblem ? (
          <div className="rounded-xl border border-gray-100 bg-white shadow-sm p-5 space-y-4">
            {/* Badges */}
            <div className="flex flex-wrap gap-2">
              {(() => {
                const cat = activeProblem.category as ProblemCategory;
                const catLabel = CATEGORY_LABELS[cat] ?? activeProblem.category;
                const catColor = CATEGORY_COLORS[cat] ?? { bg: 'bg-gray-100', text: 'text-gray-600' };
                const diffLabel = DIFFICULTY_LABELS[activeProblem.difficulty] ?? activeProblem.difficulty;
                const diffBadge = DIFF_BADGE[diffLabel] ?? 'bg-gray-100 text-gray-600';
                return (
                  <>
                    <span className={`rounded-full px-2.5 py-0.5 text-xs font-medium font-bengali ${catColor.bg} ${catColor.text}`}>
                      {catLabel}
                    </span>
                    <span className={`rounded-full px-2.5 py-0.5 text-xs font-semibold font-bengali ${diffBadge}`}>
                      {diffLabel}
                    </span>
                  </>
                );
              })()}
            </div>

            <h4 className="text-base font-bold text-gray-900 font-bengali">
              {activeProblem.titleBangla}
            </h4>

            <p className="text-sm text-gray-700 font-bengali leading-loose whitespace-pre-wrap">
              {activeProblem.questionBangla}
            </p>

            {/* MCQ options */}
            {activeProblem.problemType === 'MCQ' && activeProblem.options && (
              <div className="space-y-2">
                {activeProblem.options.map((opt, idx) => (
                  <button
                    key={opt.optionKey}
                    disabled={!!result}
                    onClick={() => !result && setSelected(opt.optionKey)}
                    className={`w-full text-left rounded-lg border-2 px-4 py-3 text-sm font-bengali transition-all flex items-start gap-3 ${optionStyle(opt.optionKey)}`}
                  >
                    <span className="flex-shrink-0 font-bold w-5">{OPTION_LABELS[idx]}.</span>
                    <span>{opt.optionTextBangla}</span>
                  </button>
                ))}
              </div>
            )}

            {/* Short answer */}
            {activeProblem.problemType === 'SHORT_ANSWER' && (
              <textarea
                disabled={!!result}
                rows={3}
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
                disabled={
                  submitMutation.isPending ||
                  (activeProblem.problemType === 'MCQ'
                    ? selected === null
                    : shortAnswer.trim().length === 0)
                }
                className="w-full rounded-lg bg-primary-700 px-4 py-3 text-sm font-bold text-white hover:bg-primary-800 disabled:opacity-50 disabled:cursor-not-allowed transition-colors font-bengali"
              >
                {submitMutation.isPending ? 'জমা দেওয়া হচ্ছে...' : 'উত্তর জমা দাও'}
              </button>
            )}

            {/* Verdict */}
            {result && (
              <div
                className={`rounded-xl border-2 p-4 space-y-3 animate-fade-in ${
                  result.verdict === 'CORRECT'
                    ? 'border-green-200 bg-green-50'
                    : 'border-red-200 bg-red-50'
                }`}
              >
                <div className="flex items-center gap-2">
                  {result.verdict === 'CORRECT' ? (
                    <CheckCircle2 className="h-6 w-6 text-green-500 flex-shrink-0" />
                  ) : (
                    <XCircle className="h-6 w-6 text-red-500 flex-shrink-0" />
                  )}
                  <p
                    className={`font-bold font-bengali text-base ${
                      result.verdict === 'CORRECT' ? 'text-green-800' : 'text-red-800'
                    }`}
                  >
                    {result.verdict === 'CORRECT' ? 'চমৎকার! সঠিক উত্তর!' : 'ভুল হয়েছে'}
                  </p>
                </div>
                {result.explanationBangla && (
                  <p
                    className={`text-sm font-bengali leading-relaxed ${
                      result.verdict === 'CORRECT' ? 'text-green-800' : 'text-red-800'
                    }`}
                  >
                    {result.explanationBangla}
                  </p>
                )}
                <div className="flex gap-2 pt-1">
                  <button
                    onClick={handleNextProblem}
                    className="flex-1 flex items-center justify-center gap-1 rounded-lg bg-primary-700 px-4 py-2 text-sm font-bold text-white hover:bg-primary-800 transition-colors font-bengali"
                  >
                    পরের সমস্যা <ChevronRight className="h-4 w-4" />
                  </button>
                  {result.verdict === 'WRONG' && (
                    <button
                      onClick={handleRetry}
                      className="flex items-center gap-1.5 rounded-lg border border-red-300 text-red-700 hover:bg-red-100 px-3 py-2 text-sm font-bengali transition-colors"
                    >
                      <RotateCcw className="h-3.5 w-3.5" />
                      আবার
                    </button>
                  )}
                </div>
              </div>
            )}
          </div>
        ) : null
      ) : (
        <div className="rounded-xl border border-gray-100 bg-white shadow-sm p-10 text-center">
          <p className="text-sm text-gray-400 font-bengali">
            বাম পাশ থেকে একটি সমস্যা বেছে নাও
          </p>
        </div>
      )}
    </div>
  );
}
