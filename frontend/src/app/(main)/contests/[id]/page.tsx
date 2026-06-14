'use client';

import { useContest, useContestLeaderboard, useRegisterContest } from '@/lib/hooks/useContest';
import { LoadingSpinner } from '@/components/shared/LoadingSpinner';
import { formatDateTime, formatDuration, toBengaliNumber } from '@/lib/utils/format';
import { ChevronLeft, Clock, Users, Trophy } from 'lucide-react';
import Link from 'next/link';

export default function ContestDetailPage({ params }: { params: { id: string } }) {
  const id = parseInt(params.id, 10);
  const { data: contest, isLoading } = useContest(id);
  const { data: leaderboard } = useContestLeaderboard(id, contest?.status === 'LIVE' || contest?.status === 'ENDED' || contest?.status === 'RATED');
  const registerMutation = useRegisterContest();

  if (isLoading) return <LoadingSpinner text="প্রতিযোগিতা লোড হচ্ছে..." />;
  if (!contest) return <p className="font-bengali text-gray-500 text-center py-16">প্রতিযোগিতাটি পাওয়া যায়নি।</p>;

  const isLive = contest.status === 'LIVE';

  return (
    <div className="max-w-4xl mx-auto space-y-6 animate-fade-in">
      <Link href="/contests" className="inline-flex items-center gap-1 text-sm text-gray-500 hover:text-primary-700 font-bengali">
        <ChevronLeft className="h-4 w-4" /> প্রতিযোগিতার তালিকায় ফিরুন
      </Link>

      <div className="rounded-xl border border-gray-100 bg-white p-6 shadow-sm">
        <div className="flex items-start justify-between gap-4 mb-2">
          <h1 className="text-2xl font-bold text-gray-900 font-bengali">{contest.title}</h1>
          {isLive && (
            <span className="rounded-full bg-red-100 px-3 py-1 text-sm font-bold text-red-700 font-bengali animate-pulse-slow">
              লাইভ
            </span>
          )}
        </div>
        <p className="text-gray-600 font-bengali mb-6">{contest.description}</p>

        <div className="grid grid-cols-2 gap-4 sm:grid-cols-3 mb-6">
          <div className="rounded-lg bg-gray-50 p-3 text-center">
            <Clock className="h-4 w-4 mx-auto mb-1 text-gray-400" />
            <p className="text-xs text-gray-500 font-bengali">শুরুর সময়</p>
            <p className="text-sm font-semibold text-gray-800 font-bengali">{formatDateTime(contest.startTime)}</p>
          </div>
          <div className="rounded-lg bg-gray-50 p-3 text-center">
            <Clock className="h-4 w-4 mx-auto mb-1 text-gray-400" />
            <p className="text-xs text-gray-500 font-bengali">সময়কাল</p>
            <p className="text-sm font-semibold text-gray-800 font-bengali">{formatDuration(contest.startTime, contest.endTime)}</p>
          </div>
          <div className="rounded-lg bg-gray-50 p-3 text-center">
            <Users className="h-4 w-4 mx-auto mb-1 text-gray-400" />
            <p className="text-xs text-gray-500 font-bengali">অংশগ্রহণকারী</p>
            <p className="text-sm font-semibold text-gray-800 font-bengali">{toBengaliNumber(contest.registrationCount)} জন</p>
          </div>
        </div>

        {contest.status === 'SCHEDULED' && !contest.isRegistered && (
          <button
            onClick={() => registerMutation.mutate(id)}
            disabled={registerMutation.isPending}
            className="w-full rounded-lg bg-primary-700 py-2.5 text-sm font-bold text-white hover:bg-primary-800 disabled:opacity-60 transition-colors font-bengali"
          >
            {registerMutation.isPending ? 'নিবন্ধন হচ্ছে...' : 'নিবন্ধন করুন'}
          </button>
        )}
        {contest.isRegistered && (
          <p className="text-center text-sm font-semibold text-green-600 font-bengali">✓ নিবন্ধিত</p>
        )}
      </div>

      {/* Leaderboard */}
      {leaderboard && leaderboard.length > 0 && (
        <div className="rounded-xl border border-gray-100 bg-white p-6 shadow-sm">
          <h2 className="text-lg font-bold text-gray-900 font-bengali mb-4 flex items-center gap-2">
            <Trophy className="h-5 w-5 text-secondary-500" />
            লিডারবোর্ড
          </h2>
          <div className="overflow-x-auto">
            <table className="w-full text-sm font-bengali">
              <thead>
                <tr className="border-b border-gray-100 text-left text-xs text-gray-400">
                  <th className="pb-2 pr-4">#</th>
                  <th className="pb-2 pr-4">অংশগ্রহণকারী</th>
                  <th className="pb-2 pr-4 text-right">স্কোর</th>
                  <th className="pb-2 text-right">সমাধান</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-gray-50">
                {leaderboard.slice(0, 20).map((entry) => (
                  <tr key={entry.userId} className="hover:bg-gray-50">
                    <td className="py-2 pr-4 font-bold text-gray-500">{toBengaliNumber(entry.rank)}</td>
                    <td className="py-2 pr-4">
                      <Link href={`/profile/${entry.username}`} className="hover:text-primary-700 font-medium">
                        {entry.name}
                      </Link>
                    </td>
                    <td className="py-2 pr-4 text-right font-bold">{toBengaliNumber(Math.round(entry.score))}</td>
                    <td className="py-2 text-right text-gray-500">{toBengaliNumber(entry.solvedCount)}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}
    </div>
  );
}
