'use client';

import type { ReactNode } from 'react';
import Link from 'next/link';
import { usePathname } from 'next/navigation';
import { Settings, BookOpen, Trophy, LogOut, User } from 'lucide-react';
import { useAuth } from '@/lib/hooks/useAuth';

const ALL_NAV = [
  { href: '/admin/problems', icon: BookOpen, label: 'সমস্যা ব্যবস্থাপনা' },
  { href: '/admin/contests', icon: Trophy, label: 'প্রতিযোগিতা ব্যবস্থাপনা' },
];

export default function AdminLayout({ children }: { children: ReactNode }) {
  const pathname = usePathname();
  const { user, logout } = useAuth();

  // PROBLEM_SETTER only sees problem management
  const navItems =
    user?.role === 'PROBLEM_SETTER'
      ? ALL_NAV.filter((n) => n.href.startsWith('/admin/problems'))
      : ALL_NAV;

  return (
    <div className="flex min-h-screen bg-gray-50">
      {/* ── Sidebar (desktop) ──────────────────────────────────────────── */}
      <aside className="hidden md:flex w-60 flex-shrink-0 flex-col border-r border-gray-200 bg-white">
        {/* Logo */}
        <div className="flex items-center gap-2 border-b border-gray-100 px-4 py-4">
          <div className="flex h-8 w-8 items-center justify-center rounded-lg bg-primary-700">
            <Settings className="h-4 w-4 text-white" />
          </div>
          <div>
            <p className="text-sm font-bold text-gray-900 font-bengali">অ্যাডমিন প্যানেল</p>
            <p className="text-[10px] text-gray-400 font-bengali">অনুসিদ্ধান্ত</p>
          </div>
        </div>

        {/* Nav */}
        <nav className="flex-1 space-y-1 p-3 pt-4">
          {navItems.map(({ href, icon: Icon, label }) => {
            const active = pathname.startsWith(href);
            return (
              <Link
                key={href}
                href={href}
                className={`flex items-center gap-3 rounded-lg px-3 py-2.5 text-sm font-medium font-bengali transition-colors ${
                  active
                    ? 'bg-primary-50 text-primary-700'
                    : 'text-gray-600 hover:bg-gray-100 hover:text-gray-900'
                }`}
              >
                <Icon className={`h-4 w-4 ${active ? 'text-primary-700' : 'text-gray-400'}`} />
                {label}
              </Link>
            );
          })}
        </nav>

        {/* User info + logout */}
        <div className="border-t border-gray-100 p-3">
          <div className="mb-2 flex items-center gap-2 rounded-lg px-3 py-2">
            <div className="flex h-7 w-7 items-center justify-center rounded-full bg-primary-100">
              <User className="h-3.5 w-3.5 text-primary-700" />
            </div>
            <div className="min-w-0 flex-1">
              <p className="truncate text-xs font-semibold text-gray-800 font-bengali">
                {user?.name ?? 'অ্যাডমিন'}
              </p>
              <p className="text-[10px] text-gray-400 font-bengali">
                {user?.role === 'ADMIN' ? 'অ্যাডমিন' : 'সমস্যা প্রণেতা'}
              </p>
            </div>
          </div>
          <button
            onClick={logout}
            className="flex w-full items-center gap-2 rounded-lg px-3 py-2 text-sm font-medium text-gray-500 hover:bg-red-50 hover:text-red-600 font-bengali transition-colors"
          >
            <LogOut className="h-4 w-4" />
            লগআউট
          </button>
        </div>
      </aside>

      {/* ── Main content ───────────────────────────────────────────────── */}
      <div className="flex flex-1 flex-col min-w-0">
        {/* Mobile top bar */}
        <header className="flex md:hidden items-center justify-between border-b border-gray-200 bg-white px-4 py-3">
          <div className="flex items-center gap-2">
            <div className="flex h-7 w-7 items-center justify-center rounded-lg bg-primary-700">
              <Settings className="h-3.5 w-3.5 text-white" />
            </div>
            <span className="text-sm font-bold text-gray-900 font-bengali">অ্যাডমিন প্যানেল</span>
          </div>
          <button
            onClick={logout}
            className="rounded-lg p-1.5 text-gray-500 hover:bg-gray-100 transition-colors"
            aria-label="লগআউট"
          >
            <LogOut className="h-4 w-4" />
          </button>
        </header>

        <main className="flex-1 p-4 md:p-8">{children}</main>

        {/* ── Mobile bottom nav ───────────────────────────────────────── */}
        <nav className="flex md:hidden border-t border-gray-200 bg-white">
          {navItems.map(({ href, icon: Icon, label }) => {
            const active = pathname.startsWith(href);
            return (
              <Link
                key={href}
                href={href}
                className={`flex flex-1 flex-col items-center gap-1 py-2.5 text-xs font-bengali transition-colors ${
                  active ? 'text-primary-700' : 'text-gray-500'
                }`}
              >
                <Icon className="h-5 w-5" />
                <span>{label.split(' ')[0]}</span>
              </Link>
            );
          })}
        </nav>
      </div>
    </div>
  );
}
