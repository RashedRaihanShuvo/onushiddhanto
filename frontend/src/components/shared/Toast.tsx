'use client';

import { useEffect, useRef } from 'react';
import { X, CheckCircle2, AlertCircle } from 'lucide-react';

export interface ToastData {
  message: string;
  type: 'success' | 'error';
}

interface ToastProps extends ToastData {
  onClose: () => void;
  duration?: number;
}

export function Toast({ message, type, onClose, duration = 4000 }: ToastProps) {
  const onCloseRef = useRef(onClose);
  onCloseRef.current = onClose;

  useEffect(() => {
    const timer = setTimeout(() => onCloseRef.current(), duration);
    return () => clearTimeout(timer);
  }, [message, duration]);

  const isError = type === 'error';

  return (
    <div
      role="alert"
      className={`fixed top-5 right-5 z-50 flex items-start gap-3 max-w-sm w-[calc(100vw-2.5rem)] sm:w-full rounded-xl shadow-lg border p-4 animate-fade-in ${
        isError
          ? 'bg-red-50 border-red-200 text-red-800'
          : 'bg-green-50 border-green-200 text-green-800'
      }`}
    >
      {isError
        ? <AlertCircle className="h-5 w-5 mt-0.5 shrink-0" />
        : <CheckCircle2 className="h-5 w-5 mt-0.5 shrink-0" />
      }
      <p className="flex-1 text-sm font-medium font-bengali leading-relaxed">{message}</p>
      <button
        onClick={onClose}
        className="shrink-0 opacity-60 hover:opacity-100 transition-opacity"
        aria-label="বন্ধ করুন"
      >
        <X className="h-4 w-4" />
      </button>
    </div>
  );
}
