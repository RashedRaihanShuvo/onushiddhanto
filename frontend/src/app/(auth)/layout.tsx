import type { ReactNode } from 'react';
import Link from 'next/link';

const features = [
  'বাংলায় অ্যালগরিদম ও ডেটা স্ট্রাকচার শিখুন',
  'প্রতিযোগিতামূলক প্রোগ্রামিং অনুশীলন করুন',
  'লিডারবোর্ডে আপনার রেটিং দেখুন',
];

export default function AuthLayout({ children }: { children: ReactNode }) {
  return (
    <div className="min-h-screen flex">
      {/* ───── Left panel (desktop only) ───── */}
      <aside className="hidden lg:flex lg:w-[46%] xl:w-[42%] bg-primary-700 flex-col justify-between p-12 relative overflow-hidden select-none">
        {/* Decorative blobs */}
        <div className="absolute -top-28 -left-28 w-96 h-96 rounded-full bg-primary-600 opacity-50 pointer-events-none" />
        <div className="absolute -bottom-36 -right-36 w-[30rem] h-[30rem] rounded-full bg-primary-800 opacity-40 pointer-events-none" />
        <div className="absolute top-1/2 right-8 w-28 h-28 rounded-full bg-white opacity-5 pointer-events-none" />

        {/* Brand */}
        <div className="relative z-10">
          <Link href="/" className="inline-block group">
            <span className="text-3xl font-bold text-white font-bengali tracking-tight group-hover:text-primary-100 transition-colors">
              অনুসিদ্ধান্ত
            </span>
          </Link>
          <p className="mt-2 text-primary-200 text-sm font-bengali">
            যুক্তি দিয়ে জয় করো, বাংলায় শেখো
          </p>
        </div>

        {/* Illustration */}
        <div className="relative z-10 flex justify-center">
          <svg
            viewBox="0 0 300 250"
            className="w-80 h-64 drop-shadow-xl"
            fill="none"
            xmlns="http://www.w3.org/2000/svg"
            aria-hidden="true"
          >
            {/* Editor window */}
            <rect x="10" y="10" width="280" height="230" rx="14"
              fill="white" fillOpacity="0.07"
              stroke="white" strokeOpacity="0.18" strokeWidth="1.5" />
            {/* Title bar */}
            <rect x="10" y="10" width="280" height="38" rx="14"
              fill="white" fillOpacity="0.06" />
            <rect x="10" y="34" width="280" height="14" rx="0"
              fill="white" fillOpacity="0.04" />
            {/* Traffic lights */}
            <circle cx="32" cy="29" r="5.5" fill="#ff6159" fillOpacity="0.85" />
            <circle cx="50" cy="29" r="5.5" fill="#ffbd2e" fillOpacity="0.85" />
            <circle cx="68" cy="29" r="5.5" fill="#28c941" fillOpacity="0.85" />
            {/* Separator */}
            <line x1="10" y1="48" x2="290" y2="48"
              stroke="white" strokeOpacity="0.12" strokeWidth="1" />
            {/* Line numbers column */}
            <rect x="10" y="48" width="30" height="192" rx="0"
              fill="white" fillOpacity="0.03" />
            {/* Line number ticks */}
            {[66, 84, 102, 120, 138, 156, 174, 192, 210, 228].map((y, i) => (
              <rect key={i} x="16" y={y - 4} width="18" height="4" rx="2"
                fill="white" fillOpacity="0.2" />
            ))}
            {/* Code lines */}
            {/* Line 1: keyword + fn name */}
            <rect x="48" y="62" width="36" height="7" rx="3.5" fill="#86efac" fillOpacity="0.9" />
            <rect x="88" y="62" width="60" height="7" rx="3.5" fill="white" fillOpacity="0.85" />
            <rect x="152" y="62" width="12" height="7" rx="3.5" fill="#fcd34d" fillOpacity="0.9" />
            <rect x="168" y="62" width="40" height="7" rx="3.5" fill="white" fillOpacity="0.5" />
            {/* Line 2: indent */}
            <rect x="60" y="80" width="28" height="7" rx="3.5" fill="#7dd3fc" fillOpacity="0.8" />
            <rect x="92" y="80" width="80" height="7" rx="3.5" fill="white" fillOpacity="0.7" />
            {/* Line 3 */}
            <rect x="60" y="98" width="44" height="7" rx="3.5" fill="white" fillOpacity="0.5" />
            <rect x="108" y="98" width="60" height="7" rx="3.5" fill="#fca5a5" fillOpacity="0.8" />
            <rect x="172" y="98" width="24" height="7" rx="3.5" fill="white" fillOpacity="0.4" />
            {/* Line 4: comment */}
            <rect x="60" y="116" width="100" height="7" rx="3.5" fill="white" fillOpacity="0.25" />
            {/* Line 5: blank */}
            {/* Line 6 */}
            <rect x="60" y="152" width="36" height="7" rx="3.5" fill="#86efac" fillOpacity="0.9" />
            <rect x="100" y="152" width="50" height="7" rx="3.5" fill="white" fillOpacity="0.7" />
            {/* Line 7 */}
            <rect x="72" y="170" width="24" height="7" rx="3.5" fill="#7dd3fc" fillOpacity="0.8" />
            <rect x="100" y="170" width="70" height="7" rx="3.5" fill="white" fillOpacity="0.55" />
            <rect x="174" y="170" width="30" height="7" rx="3.5" fill="#fcd34d" fillOpacity="0.8" />
            {/* Line 8: closing + cursor */}
            <rect x="48" y="188" width="16" height="7" rx="3.5" fill="white" fillOpacity="0.85" />
            <rect x="72" y="186" width="3" height="11" rx="1.5" fill="white" fillOpacity="0.9">
              <animate attributeName="opacity" values="0.9;0.1;0.9" dur="1.1s" repeatCount="indefinite" />
            </rect>
            {/* Status bar */}
            <rect x="10" y="220" width="280" height="20" rx="0"
              fill="white" fillOpacity="0.05" />
            <circle cx="26" cy="230" r="4" fill="#28c941" fillOpacity="0.8" />
            <rect x="36" y="227" width="55" height="5" rx="2.5" fill="white" fillOpacity="0.3" />
            <rect x="220" y="227" width="40" height="5" rx="2.5" fill="white" fillOpacity="0.2" />
          </svg>
        </div>

        {/* Feature list */}
        <div className="relative z-10 space-y-3.5">
          {features.map((text) => (
            <div key={text} className="flex items-center gap-3">
              <span className="shrink-0 flex h-5 w-5 items-center justify-center rounded-full bg-white/15">
                <svg className="h-3 w-3 text-white" viewBox="0 0 12 12" fill="none">
                  <path d="M2 6l3 3 5-5" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round" />
                </svg>
              </span>
              <span className="text-white/85 text-sm font-bengali">{text}</span>
            </div>
          ))}
        </div>
      </aside>

      {/* ───── Right panel (form) ───── */}
      <main className="flex-1 flex items-center justify-center bg-gray-50 p-5 sm:p-10">
        <div className="w-full max-w-[26rem]">
          {/* Mobile-only brand header */}
          <div className="lg:hidden text-center mb-8">
            <Link href="/" className="text-3xl font-bold text-primary-700 font-bengali">
              অনুসিদ্ধান্ত
            </Link>
            <p className="mt-1.5 text-sm text-gray-500 font-bengali">
              যুক্তি দিয়ে জয় করো, বাংলায় শেখো
            </p>
          </div>

          {/* Card */}
          <div className="bg-white rounded-2xl shadow-sm border border-gray-100 p-8">
            {children}
          </div>
        </div>
      </main>
    </div>
  );
}
