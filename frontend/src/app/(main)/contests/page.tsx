'use client';

import { useState } from 'react';
import { useContestList } from '@/lib/hooks/useContest';
import { ContestCard } from '@/components/contest/ContestCard';
import { LoadingSpinner } from '@/components/shared/LoadingSpinner';
import { EmptyState } from '@/components/shared/EmptyState';

type Tab = 'LIVE' | 'UPCOMING' | 'ENDED';

const TABS: { key: Tab; label: string; status: string }[] = [
  { key: 'LIVE',     label: 'চলমান',  status: 'LIVE'      },
  { key: 'UPCOMING', label: 'আসন্ন',  status: 'SCHEDULED' },
  { key: 'ENDED',    label: 'সমাপ্ত', status: 'ENDED'     },
];

const EMPTY_MESSAGES: Record<Tab, { title: string; description: string }> = {
  LIVE:     { title: 'কোনো চলমান প্রতিযোগিতা নেই',  description: 'এই মুহূর্তে কোনো প্রতিযোগিতা চলছে না।' },
  UPCOMING: { title: 'কোনো আসন্ন প্রতিযোগিতা নেই', description: 'শীঘ্রই নতুন প্রতিযোগিতা আসছে।'         },
  ENDED:    { title: 'কোনো সমাপ্ত প্রতিযোগিতা নেই', description: 'এখনো কোনো প্রতিযোগিতা শেষ হয়নি।'     },
};

export default function ContestsPage() {
  const [activeTab, setActiveTab] = useState<Tab>('LIVE');
  const currentTab = TABS.find((t) => t.key === activeTab)!;
  const { data, isLoading } = useContestList(currentTab.status);
  const empty = EMPTY_MESSAGES[activeTab];

  return (
    <div className="space-y-6 animate-fade-in">
      <h1 className="text-2xl font-bold text-gray-900 font-bengali">প্রতিযোগিতা</h1>

      {/* Tab bar */}
      <div className="flex gap-1 border-b border-gray-200">
        {TABS.map((tab) => (
          <button
            key={tab.key}
            onClick={() => setActiveTab(tab.key)}
            className={`inline-flex items-center gap-2 px-5 py-2.5 text-sm font-semibold font-bengali border-b-2 -mb-px transition-colors ${
              activeTab === tab.key
                ? 'border-primary-700 text-primary-700'
                : 'border-transparent text-gray-500 hover:text-gray-800'
            }`}
          >
            {tab.label}
            {tab.key === 'LIVE' && (
              <span className="h-2 w-2 rounded-full bg-red-500 animate-pulse" />
            )}
          </button>
        ))}
      </div>

      {/* Content */}
      {isLoading ? (
        <LoadingSpinner text="প্রতিযোগিতা লোড হচ্ছে..." />
      ) : !data?.content?.length ? (
        <EmptyState title={empty.title} description={empty.description} />
      ) : (
        <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-3">
          {data.content.map((contest) => (
            <ContestCard key={contest.id} contest={contest} />
          ))}
        </div>
      )}
    </div>
  );
}
