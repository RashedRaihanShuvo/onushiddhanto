'use client';

import { Inbox } from 'lucide-react';

interface Props {
  title?: string;
  description?: string;
  action?: React.ReactNode;
}

export function EmptyState({
  title = 'কিছু পাওয়া যায়নি',
  description = 'এখানে এখনো কোনো তথ্য নেই।',
  action,
}: Props) {
  return (
    <div className="flex flex-col items-center justify-center gap-4 py-16 text-center">
      <div className="rounded-full bg-gray-100 p-4">
        <Inbox className="h-8 w-8 text-gray-400" />
      </div>
      <div>
        <h3 className="text-lg font-semibold text-gray-700 font-bengali">{title}</h3>
        <p className="mt-1 text-sm text-gray-500 font-bengali">{description}</p>
      </div>
      {action}
    </div>
  );
}
