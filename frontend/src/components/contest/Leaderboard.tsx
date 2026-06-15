'use client';

import { useContestLeaderboard } from '@/lib/hooks/useContest';
import { useAuthStore } from '@/lib/store/auth.store';
import { toBengaliNumber } from '@/lib/utils/format';
import { LoadingSpinner } from '@/components/shared/LoadingSpinner';

interface Props {
  contestId: string;
  enabled?: boolean;
}

const TROPHIES = ['🥇', '🥈', '🥉'];

export function Leaderboard({ contestId, enabled = true }: Props) {
  const { data, isLoading } = useContestLeaderboard(contestId, enabled);
  const me = useAuthStore((s) => s.user);

  if (isLoading) return <LoadingSpinner size="sm" text="লিডারবোর্ড লোড হচ্ছে..." />;

  const entries = data?.entries ?? [];

  if (!entries.length) {
    return (
      <p className="py-8 text-center text-sm text-gray-400 font-bengali">
        এখনো কোনো সমাধান জমা পড়েনি।
      </p>
    );
  }

  return (
    <div className="overflow-x-auto">
      <table className="w-full text-sm font-bengali">
        <thead>
          <tr className="border-b border-gray-100 text-xs text-gray-400 text-left">
            <th className="pb-2 pr-2 w-8">#</th>
            <th className="pb-2 pr-2">প্রতিযোগী</th>
            <th className="pb-2 pr-2 text-right">স্কোর</th>
            <th className="pb-2 text-right">সমাধান</th>
          </tr>
        </thead>
        <tbody className="divide-y divide-gray-50">
          {entries.map((entry) => {
            const isMe = me?.name === entry.studentName;
            const trophy = entry.rank <= 3 ? TROPHIES[entry.rank - 1] : null;

            return (
              <tr
                key={entry.studentId}
                className={`transition-colors ${isMe ? 'bg-primary-50' : 'hover:bg-gray-50'}`}
              >
                <td className="py-2 pr-2">
                  {trophy ? (
                    <span title={`#${entry.rank}`}>{trophy}</span>
                  ) : (
                    <span className="text-xs font-bold text-gray-400">
                      {toBengaliNumber(entry.rank)}
                    </span>
                  )}
                </td>
                <td className="py-2 pr-2 max-w-[140px]">
                  <span
                    className={`font-medium truncate block ${
                      isMe ? 'text-primary-700' : 'text-gray-800'
                    }`}
                  >
                    {entry.studentName}
                    {isMe && (
                      <span className="ml-1 text-xs text-primary-400 font-normal">(আমি)</span>
                    )}
                  </span>
                </td>
                <td className="py-2 pr-2 text-right font-bold text-gray-700">
                  {toBengaliNumber(entry.totalScore)}
                </td>
                <td className="py-2 text-right text-gray-500">
                  {toBengaliNumber(entry.solveCount)}
                </td>
              </tr>
            );
          })}
        </tbody>
      </table>
    </div>
  );
}
