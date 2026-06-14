'use client';

interface Props {
  size?: 'sm' | 'md' | 'lg';
  text?: string;
}

const sizeMap = { sm: 'h-4 w-4', md: 'h-8 w-8', lg: 'h-12 w-12' };

export function LoadingSpinner({ size = 'md', text }: Props) {
  return (
    <div className="flex flex-col items-center justify-center gap-3 py-8">
      <div
        className={`${sizeMap[size]} animate-spin rounded-full border-4 border-primary-200 border-t-primary-700`}
      />
      {text && <p className="text-sm text-gray-500 font-bengali">{text}</p>}
    </div>
  );
}
