import type { ReactNode } from 'react';
import Link from 'next/link';
import { Settings, BookOpen, Trophy } from 'lucide-react';

export default function AdminLayout({ children }: { children: ReactNode }) {
  return (
    <div className="flex min-h-screen">
      {/* Sidebar */}
      <aside className="w-56 flex-shrink-0 border-r border-gray-200 bg-white p-4">
        <div className="mb-6">
          <Link href="/dashboard" className="flex items-center gap-2 text-primary-700">
            <Settings className="h-5 w-5" />
            <span className="font-bold font-bengali">অ্যাডমিন প্যানেল</span>
          </Link>
        </div>
        <nav className="space-y-1">
          <Link href="/admin/problems" className="flex items-center gap-2 rounded-md px-3 py-2 text-sm text-gray-600 hover:bg-gray-100 font-bengali">
            <BookOpen className="h-4 w-4" /> সমস্যা
          </Link>
          <Link href="/admin/contests" className="flex items-center gap-2 rounded-md px-3 py-2 text-sm text-gray-600 hover:bg-gray-100 font-bengali">
            <Trophy className="h-4 w-4" /> প্রতিযোগিতা
          </Link>
        </nav>
      </aside>

      {/* Content */}
      <main className="flex-1 p-8 bg-gray-50">{children}</main>
    </div>
  );
}
