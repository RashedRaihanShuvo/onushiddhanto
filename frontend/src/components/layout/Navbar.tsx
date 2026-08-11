'use client';

import Link from 'next/link';
import { usePathname } from 'next/navigation';
import { BookOpen, Trophy, BarChart2, Users, LogOut, User, ShieldCheck } from 'lucide-react';
import { useAuthStore } from '@/lib/store/auth.store';
import { useAuth } from '@/lib/hooks/useAuth';
import { getRatingInfo } from '@/lib/utils/rating';

const navLinks = [
  { href: '/dashboard',   label: 'ড্যাশবোর্ড', icon: BarChart2 },
  { href: '/problems',    label: 'সমস্যা',      icon: BookOpen   },
  { href: '/contests',    label: 'প্রতিযোগিতা', icon: Trophy     },
  { href: '/leaderboard', label: 'র‍্যাংকিং',   icon: Users      },
];

export function Navbar() {
  const pathname = usePathname();
  const { user } = useAuthStore();
  const { logout } = useAuth();
  const ratingInfo = user ? getRatingInfo(user.overallRating ?? 0) : null;
  const isAdmin = user?.role === 'ADMIN' || user?.role === 'PROBLEM_SETTER';

  return (
    <header className="sticky top-0 z-50 border-b border-gray-200 bg-white/90 backdrop-blur-sm">
      <div className="mx-auto flex h-16 max-w-7xl items-center justify-between px-4 sm:px-6 lg:px-8">
        {/* Logo */}
        <Link href="/dashboard" className="flex items-center gap-2">
          <span className="text-xl font-bold text-primary-700 font-bengali">অনুসিদ্ধান্ত</span>
        </Link>

        {/* Nav links */}
        <nav className="hidden md:flex items-center gap-1">
          {navLinks.map(({ href, label, icon: Icon }) => (
            <Link
              key={href}
              href={href}
              className={`flex items-center gap-1.5 rounded-md px-3 py-2 text-sm font-medium font-bengali transition-colors
                ${pathname.startsWith(href)
                  ? 'bg-primary-50 text-primary-700'
                  : 'text-gray-600 hover:bg-gray-100 hover:text-gray-900'
                }`}
            >
              <Icon className="h-4 w-4" />
              {label}
            </Link>
          ))}
          {isAdmin && (
            <Link
              href="/admin"
              className={`flex items-center gap-1.5 rounded-md px-3 py-2 text-sm font-medium font-bengali transition-colors
                ${pathname.startsWith('/admin')
                  ? 'bg-amber-50 text-amber-700'
                  : 'text-amber-600 hover:bg-amber-50 hover:text-amber-700'
                }`}
            >
              <ShieldCheck className="h-4 w-4" />
              অ্যাডমিন
            </Link>
          )}
        </nav>

        {/* User menu */}
        {user && (
          <div className="flex items-center gap-3">
            <Link
              href={`/profile/${user.username}`}
              className="flex items-center gap-2 rounded-md px-2 py-1 hover:bg-gray-100 transition-colors"
            >
              <div className="flex h-8 w-8 items-center justify-center rounded-full bg-primary-100">
                <User className="h-4 w-4 text-primary-700" />
              </div>
              <div className="hidden sm:block text-left">
                <p className="text-xs font-medium text-gray-900 font-bengali">{user.name}</p>
                <p className={`text-xs font-semibold ${ratingInfo?.color}`}>
                  {user.overallRating ?? 0} • {ratingInfo?.tier}
                </p>
              </div>
            </Link>
            <button
              onClick={logout}
              className="flex items-center gap-1.5 rounded-md px-3 py-2 text-sm text-gray-500 hover:bg-red-50 hover:text-red-600 transition-colors"
              title="লগআউট"
            >
              <LogOut className="h-4 w-4" />
              <span className="hidden sm:inline font-bengali text-sm">লগআউট</span>
            </button>
          </div>
        )}
      </div>
    </header>
  );
}
