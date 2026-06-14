const BN_DIGITS = ['০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯'];

export function toBengaliNumber(n: number): string {
  return String(n).replace(/\d/g, (d) => BN_DIGITS[parseInt(d)]);
}

export function formatDate(iso: string): string {
  const d = new Date(iso);
  return d.toLocaleDateString('bn-BD', {
    year: 'numeric',
    month: 'long',
    day: 'numeric',
  });
}

export function formatDateTime(iso: string): string {
  const d = new Date(iso);
  return d.toLocaleString('bn-BD', {
    year: 'numeric',
    month: 'short',
    day: 'numeric',
    hour: '2-digit',
    minute: '2-digit',
  });
}

export function formatDuration(startIso: string, endIso: string): string {
  const diffMs = new Date(endIso).getTime() - new Date(startIso).getTime();
  const minutes = Math.floor(diffMs / 60000);
  const hours = Math.floor(minutes / 60);
  const mins = minutes % 60;
  if (hours === 0) return `${toBengaliNumber(mins)} মিনিট`;
  return `${toBengaliNumber(hours)} ঘণ্টা ${mins > 0 ? toBengaliNumber(mins) + ' মিনিট' : ''}`;
}

export function formatCountdown(secondsLeft: number): string {
  const h = Math.floor(secondsLeft / 3600);
  const m = Math.floor((secondsLeft % 3600) / 60);
  const s = secondsLeft % 60;
  const pad = (n: number) => String(n).padStart(2, '0');
  return `${pad(h)}:${pad(m)}:${pad(s)}`;
}

export function formatAccuracy(solved: number, attempted: number): string {
  if (attempted === 0) return '০%';
  return `${toBengaliNumber(Math.round((solved / attempted) * 100))}%`;
}
