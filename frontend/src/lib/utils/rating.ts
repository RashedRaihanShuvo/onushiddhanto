export type RatingTier = 'নতুন' | 'শিক্ষানবিশ' | 'উদীয়মান' | 'দক্ষ' | 'বিশেষজ্ঞ' | 'মাস্টার';

export interface RatingInfo {
  tier: RatingTier;
  color: string;         // Tailwind text color class
  bgColor: string;       // Tailwind bg color class
  borderColor: string;   // Tailwind border color class
  hex: string;           // Hex for charts/SVG
}

export function getRatingInfo(rating: number): RatingInfo {
  if (rating < 1000) {
    return { tier: 'নতুন', color: 'text-gray-500', bgColor: 'bg-gray-100', borderColor: 'border-gray-400', hex: '#6B7280' };
  }
  if (rating < 1200) {
    return { tier: 'শিক্ষানবিশ', color: 'text-green-600', bgColor: 'bg-green-100', borderColor: 'border-green-500', hex: '#16A34A' };
  }
  if (rating < 1400) {
    return { tier: 'উদীয়মান', color: 'text-cyan-600', bgColor: 'bg-cyan-100', borderColor: 'border-cyan-500', hex: '#0891B2' };
  }
  if (rating < 1600) {
    return { tier: 'দক্ষ', color: 'text-blue-600', bgColor: 'bg-blue-100', borderColor: 'border-blue-500', hex: '#2563EB' };
  }
  if (rating < 1800) {
    return { tier: 'বিশেষজ্ঞ', color: 'text-purple-600', bgColor: 'bg-purple-100', borderColor: 'border-purple-500', hex: '#9333EA' };
  }
  return { tier: 'মাস্টার', color: 'text-red-600', bgColor: 'bg-red-100', borderColor: 'border-red-500', hex: '#DC2626' };
}

export function getRatingColor(rating: number): string {
  return getRatingInfo(rating).hex;
}

export function getRatingLabel(rating: number): RatingTier {
  return getRatingInfo(rating).tier;
}

export function getDifficultyInfo(difficulty: number): { label: string; color: string } {
  if (difficulty < 1200) return { label: 'সহজ', color: 'text-green-600' };
  if (difficulty < 1600) return { label: 'মধ্যম', color: 'text-yellow-600' };
  if (difficulty < 2000) return { label: 'কঠিন', color: 'text-orange-600' };
  return { label: 'অতি কঠিন', color: 'text-red-600' };
}
