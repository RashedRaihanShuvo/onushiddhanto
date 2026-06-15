'use client';

import { CheckCircle2, XCircle, Clock, ChevronRight, RotateCcw } from 'lucide-react';
import { toBengaliNumber } from '@/lib/utils/format';
import type { SubmissionResult } from '@/lib/api/submission.api';
import type { Problem } from '@/lib/types/problem.types';

interface Props {
  result: SubmissionResult;
  problem: Problem;
  onNext: () => void;
  onRetry: () => void;
}

export function VerdictDisplay({ result, problem, onNext, onRetry }: Props) {
  const isCorrect = result.verdict === 'CORRECT';

  const correctOption = result.correctAnswer
    ? problem.options?.find((o) => o.optionKey === result.correctAnswer)
    : undefined;

  const timeText = result.timeTakenSeconds != null
    ? `${toBengaliNumber(result.timeTakenSeconds)} সেকেন্ডে সমাধান`
    : null;

  return (
    <div
      className={`rounded-xl border-2 p-5 space-y-4 animate-fade-in ${
        isCorrect
          ? 'border-green-200 bg-green-50'
          : 'border-red-200 bg-red-50'
      }`}
    >
      {/* Header */}
      <div className="flex items-center gap-3">
        {isCorrect ? (
          <CheckCircle2 className="h-8 w-8 text-green-500 flex-shrink-0" />
        ) : (
          <XCircle className="h-8 w-8 text-red-500 flex-shrink-0" />
        )}
        <div>
          <p className={`text-lg font-bold font-bengali ${isCorrect ? 'text-green-800' : 'text-red-800'}`}>
            {isCorrect ? 'চমৎকার! সঠিক উত্তর!' : 'ভুল হয়েছে'}
          </p>
          {timeText && (
            <p className="flex items-center gap-1 text-xs text-gray-500 font-bengali mt-0.5">
              <Clock className="h-3 w-3" />
              {timeText}
            </p>
          )}
        </div>
      </div>

      {/* Correct answer (shown on wrong for MCQ) */}
      {!isCorrect && (
        <div className="rounded-lg border border-green-200 bg-white px-4 py-3">
          <p className="text-xs font-semibold text-green-600 font-bengali mb-1">সঠিক উত্তর ছিল:</p>
          <p className="text-sm text-green-800 font-bengali">
            {correctOption ? correctOption.optionTextBangla : result.correctAnswer}
          </p>
        </div>
      )}

      {/* Explanation */}
      {result.explanationBangla && (
        <div className={`text-sm font-bengali leading-relaxed ${isCorrect ? 'text-green-800' : 'text-red-800'}`}>
          <p className="text-xs font-semibold opacity-60 mb-1">ব্যাখ্যা:</p>
          <p>{result.explanationBangla}</p>
        </div>
      )}

      {/* Rating delta */}
      {result.ratingUpdate && (
        <div className="text-xs font-bengali text-gray-600">
          রেটিং পরিবর্তন: {result.ratingUpdate.ratingDelta >= 0 ? '+' : ''}{result.ratingUpdate.ratingDelta}
        </div>
      )}

      {/* Actions */}
      <div className="flex gap-2 pt-1">
        <button
          onClick={onNext}
          className="flex flex-1 items-center justify-center gap-1.5 rounded-lg bg-primary-700 px-4 py-2.5 text-sm font-bold text-white hover:bg-primary-800 transition-colors font-bengali"
        >
          পরের সমস্যায় যাও <ChevronRight className="h-4 w-4" />
        </button>
        <button
          onClick={onRetry}
          className={`flex items-center gap-1.5 rounded-lg border px-3 py-2.5 text-sm font-medium transition-colors font-bengali ${
            isCorrect
              ? 'border-green-300 text-green-700 hover:bg-green-100'
              : 'border-red-300 text-red-700 hover:bg-red-100'
          }`}
        >
          <RotateCcw className="h-3.5 w-3.5" />
          আবার
        </button>
      </div>
    </div>
  );
}
