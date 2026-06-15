'use client';

import { useState, useEffect } from 'react';
import Link from 'next/link';
import { ChevronLeft, Clock, Users, Trophy } from 'lucide-react';
import { useContest, useRegisterContest } from '@/lib/hooks/useContest';
import { useContestStore } from '@/lib/store/contest.store';
import { LoadingSpinner } from '@/components/shared/LoadingSpinner';
import { LiveTimer } from '@/components/contest/LiveTimer';
import { Leaderboard } from '@/components/contest/Leaderboard';
import { ProblemPanel } from '@/components/contest/ProblemPanel';
import { formatDateTime, formatDuration, formatCountdown, toBengaliNumber } from '@/lib/utils/format';

// Countdown to contest start (for SCHEDULED contests)
function StartCountdown({ startTime }: { startTime: string }) {
  const [seconds, setSeconds] = useState(() =>
    Math.max(0, Math.floor((new Date(startTime).getTime() - Date.now()) / 1000))
  );

  useEffect(() => {
    if (seconds <= 0) return;
    const id = setInterval(() => {
      setSeconds((s) => {
        if (s <= 1) {
          clearInterval(id);
          setTimeout(() => window.location.reload(), 1000);
          return 0;
        }
        return s - 1;
      });
    }, 1000);
    return () => clearInterval(id);
  // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  return (
    <div className="text-center py-6 rounded-lg bg-blue-50 border border-blue-100">
      <p className="text-xs text-blue-500 font-bengali font-medium mb-2">শুরু হতে বাকি</p>
      <div className="text-4xl font-mono font-bold text-blue-700 tabular-nums tracking-tight">
        {formatCountdown(seconds)}
      </div>
    </div>
  );
}

function StatBox({
  icon,
  label,
  value,
}: {
  icon: React.ReactNode;
  label: string;
  value: string;
}) {
  return (
    <div className="rounded-lg bg-gray-50 p-3 text-center">
      <div className="flex justify-center mb-1 text-gray-400">{icon}</div>
      <p className="text-xs text-gray-500 font-bengali">{label}</p>
      <p className="text-sm font-semibold text-gray-800 font-bengali mt-0.5">{value}</p>
    </div>
  );
}

type MobileTab = 'problems' | 'leaderboard';

export default function ContestDetailPage({ params }: { params: { id: string } }) {
  const id = parseInt(params.id, 10);
  const { data: contest, isLoading } = useContest(id);
  const registerMutation = useRegisterContest();
  const setActiveContest = useContestStore((s) => s.setActiveContest);
  const reset = useContestStore((s) => s.reset);
  const [mobileTab, setMobileTab] = useState<MobileTab>('problems');

  useEffect(() => {
    if (contest) setActiveContest(contest);
    return () => reset();
  }, [contest, setActiveContest, reset]);

  if (isLoading) return <LoadingSpinner text="প্রতিযোগিতা লোড হচ্ছে..." />;
  if (!contest) {
    return (
      <p className="font-bengali text-gray-500 text-center py-16">
        প্রতিযোগিতাটি পাওয়া যায়নি।
      </p>
    );
  }

  const isLive = contest.status === 'LIVE';
  const isScheduled = contest.status === 'SCHEDULED';
  const isEnded = contest.status === 'ENDED' || contest.status === 'RATED';

  return (
    <div className="animate-fade-in">
      <Link
        href="/contests"
        className="inline-flex items-center gap-1 text-sm text-gray-500 hover:text-primary-700 font-bengali mb-4 transition-colors"
      >
        <ChevronLeft className="h-4 w-4" /> প্রতিযোগিতার তালিকা
      </Link>

      {/* ── LIVE: sticky countdown bar ── */}
      {isLive && (
        <div className="sticky top-0 z-20 -mx-4 sm:-mx-6 lg:-mx-8 px-4 sm:px-6 lg:px-8 py-3 bg-gray-900 shadow-md mb-5 flex items-center justify-between gap-4">
          <div className="flex items-center gap-2 min-w-0">
            <span className="flex-shrink-0 h-2 w-2 rounded-full bg-red-400 animate-pulse" />
            <span className="text-sm font-semibold font-bengali text-gray-200 truncate">
              {contest.title}
            </span>
          </div>
          <div className="flex items-center gap-2 flex-shrink-0">
            <Clock className="h-4 w-4 text-gray-400" />
            <LiveTimer
              endTime={contest.endTime}
              size="sm"
              className="text-white"
            />
          </div>
        </div>
      )}

      {/* ── SCHEDULED / ENDED: header card ── */}
      {!isLive && (
        <div className="rounded-xl border border-gray-100 bg-white p-6 shadow-sm mb-6">
          <div className="flex items-start justify-between gap-4 mb-2">
            <h1 className="text-2xl font-bold text-gray-900 font-bengali">{contest.title}</h1>
            <span
              className={`rounded-full px-3 py-1 text-sm font-bold font-bengali flex-shrink-0 ${
                isScheduled
                  ? 'bg-blue-100 text-blue-700'
                  : 'bg-gray-100 text-gray-600'
              }`}
            >
              {isScheduled ? 'আসন্ন' : 'সমাপ্ত'}
            </span>
          </div>
          <p className="text-sm text-gray-600 font-bengali mb-6">{contest.description}</p>

          <div className="grid grid-cols-2 gap-3 sm:grid-cols-3 mb-6">
            <StatBox
              icon={<Clock className="h-4 w-4" />}
              label="শুরুর সময়"
              value={formatDateTime(contest.startTime)}
            />
            <StatBox
              icon={<Clock className="h-4 w-4" />}
              label="সময়কাল"
              value={formatDuration(contest.startTime, contest.endTime)}
            />
            <StatBox
              icon={<Users className="h-4 w-4" />}
              label="অংশগ্রহণকারী"
              value={`${toBengaliNumber(contest.registrationCount)} জন`}
            />
          </div>

          {/* SCHEDULED: countdown + register */}
          {isScheduled && (
            <>
              <StartCountdown startTime={contest.startTime} />
              <div className="mt-4">
                {contest.isRegistered ? (
                  <div className="flex items-center justify-center gap-2 rounded-lg bg-green-50 py-3 border border-green-200">
                    <span className="text-sm font-semibold text-green-700 font-bengali">
                      ✓ নিবন্ধিত — প্রতিযোগিতা শুরুর অপেক্ষায় থাকুন
                    </span>
                  </div>
                ) : (
                  <button
                    onClick={() => registerMutation.mutate(id)}
                    disabled={registerMutation.isPending}
                    className="w-full rounded-lg bg-primary-700 py-3 text-sm font-bold text-white hover:bg-primary-800 disabled:opacity-60 transition-colors font-bengali"
                  >
                    {registerMutation.isPending ? 'নিবন্ধন হচ্ছে...' : 'নিবন্ধন করুন'}
                  </button>
                )}
              </div>

              {/* Contest rules */}
              <div className="mt-5 rounded-lg bg-gray-50 p-4 border border-gray-100">
                <h3 className="text-sm font-bold text-gray-700 font-bengali mb-3">নিয়মাবলী</h3>
                <ul className="space-y-2 text-sm text-gray-600 font-bengali">
                  {[
                    'প্রতিটি সমস্যা একবার সঠিক উত্তর দিলে পূর্ণ নম্বর পাবে।',
                    'ভুল উত্তর জমা দিলে নম্বর কাটা যাবে।',
                    'প্রতিযোগিতার সময় শেষ হওয়ার পর কোনো উত্তর গ্রহণ করা হবে না।',
                    'রেটিং পরিবর্তন প্রতিযোগিতা শেষে প্রকাশিত হবে।',
                  ].map((rule, i) => (
                    <li key={i} className="flex items-start gap-2">
                      <span className="flex-shrink-0 font-bold text-gray-400">
                        {toBengaliNumber(i + 1)}.
                      </span>
                      {rule}
                    </li>
                  ))}
                </ul>
              </div>
            </>
          )}
        </div>
      )}

      {/* ── LIVE: two-column layout ── */}
      {isLive && (
        <>
          {/* Mobile tab switcher */}
          <div className="flex lg:hidden border-b border-gray-200 mb-4 -mx-4 px-4 bg-white sticky top-14 z-10">
            {(['problems', 'leaderboard'] as MobileTab[]).map((tab) => (
              <button
                key={tab}
                onClick={() => setMobileTab(tab)}
                className={`flex-1 py-3 text-sm font-semibold font-bengali border-b-2 -mb-px transition-colors ${
                  mobileTab === tab
                    ? 'border-primary-700 text-primary-700'
                    : 'border-transparent text-gray-500'
                }`}
              >
                {tab === 'problems' ? 'সমস্যা' : 'লিডারবোর্ড'}
              </button>
            ))}
          </div>

          <div className="lg:grid lg:grid-cols-[3fr_2fr] lg:gap-6 lg:items-start">
            {/* Left: problems */}
            <div className={mobileTab === 'leaderboard' ? 'hidden lg:block' : ''}>
              <ProblemPanel contestId={id} />
            </div>

            {/* Right: leaderboard (sticky on desktop) */}
            <div
              className={`${
                mobileTab === 'problems' ? 'hidden lg:block' : ''
              } lg:sticky lg:top-20`}
            >
              <div className="rounded-xl border border-gray-100 bg-white p-5 shadow-sm">
                <h2 className="text-sm font-bold text-gray-900 font-bengali mb-4 flex items-center gap-2">
                  <Trophy className="h-4 w-4 text-secondary-500" />
                  লাইভ লিডারবোর্ড
                  <span className="ml-auto text-xs text-gray-400 font-normal">
                    প্রতি ৩০ সেকেন্ডে আপডেট
                  </span>
                </h2>
                <Leaderboard contestId={id} />
              </div>
            </div>
          </div>
        </>
      )}

      {/* ── ENDED / RATED: final leaderboard ── */}
      {isEnded && (
        <div className="rounded-xl border border-gray-100 bg-white p-6 shadow-sm">
          <h2 className="text-lg font-bold text-gray-900 font-bengali mb-5 flex items-center gap-2">
            <Trophy className="h-5 w-5 text-secondary-500" />
            চূড়ান্ত ফলাফল
          </h2>
          <Leaderboard contestId={id} />
        </div>
      )}
    </div>
  );
}
