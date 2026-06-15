'use client';

import { useEffect, useState } from 'react';
import type { LucideIcon } from 'lucide-react';
import { toBengaliNumber } from '@/lib/utils/format';

interface StatsCardProps {
  label: string;
  value: number;
  icon: LucideIcon;
  iconBg: string;
  iconColor: string;
  borderColor?: string;
  prefix?: string;
  suffix?: string;
}

function useCountUp(target: number, duration = 900) {
  const [count, setCount] = useState(0);
  useEffect(() => {
    if (target === 0) return;
    let frame = 0;
    const totalFrames = Math.round(duration / 16);
    const timer = setInterval(() => {
      frame++;
      const progress = frame / totalFrames;
      setCount(Math.floor(progress * target));
      if (frame >= totalFrames) {
        setCount(target);
        clearInterval(timer);
      }
    }, 16);
    return () => clearInterval(timer);
  }, [target, duration]);
  return count;
}

export function StatsCard({ label, value, icon: Icon, iconBg, iconColor, borderColor, prefix, suffix }: StatsCardProps) {
  const animated = useCountUp(value);

  return (
    <div className={`rounded-xl border bg-white p-5 shadow-sm transition-shadow hover:shadow-md ${borderColor ?? 'border-gray-100'}`}>
      <div className={`inline-flex h-10 w-10 items-center justify-center rounded-lg ${iconBg}`}>
        <Icon className={`h-5 w-5 ${iconColor}`} />
      </div>
      <p className="mt-3 text-2xl font-bold text-gray-900 font-bengali">
        {prefix ?? ''}{toBengaliNumber(animated)}{suffix ?? ''}
      </p>
      <p className="mt-0.5 text-sm text-gray-500 font-bengali">{label}</p>
    </div>
  );
}
