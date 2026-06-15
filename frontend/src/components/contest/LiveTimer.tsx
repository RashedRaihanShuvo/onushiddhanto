'use client';

import { useState, useEffect } from 'react';
import { cn } from '@/lib/utils';
import { formatCountdown } from '@/lib/utils/format';

interface Props {
  endTime: string;
  size?: 'sm' | 'lg';
  className?: string;
}

export function LiveTimer({ endTime, size = 'lg', className = '' }: Props) {
  const [secondsLeft, setSecondsLeft] = useState(() =>
    Math.max(0, Math.floor((new Date(endTime).getTime() - Date.now()) / 1000))
  );

  useEffect(() => {
    if (secondsLeft <= 0) return;
    const id = setInterval(() => {
      setSecondsLeft((s) => {
        if (s <= 1) {
          clearInterval(id);
          setTimeout(() => window.location.reload(), 1500);
          return 0;
        }
        return s - 1;
      });
    }, 1000);
    return () => clearInterval(id);
  // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  const isLastTenMin = secondsLeft > 0 && secondsLeft <= 600;
  const isDone = secondsLeft === 0;

  const sizeClass =
    size === 'lg'
      ? 'text-3xl sm:text-4xl font-mono font-bold tabular-nums tracking-tight'
      : 'text-base font-mono font-semibold tabular-nums';

  if (isDone) {
    return (
      <span className={cn('font-bengali font-bold animate-pulse text-red-600', sizeClass, className)}>
        সময় শেষ!
      </span>
    );
  }

  return (
    <span
      className={cn(
        sizeClass,
        isLastTenMin ? 'text-red-600 animate-pulse' : 'text-gray-900',
        className,
      )}
    >
      {formatCountdown(secondsLeft)}
    </span>
  );
}
