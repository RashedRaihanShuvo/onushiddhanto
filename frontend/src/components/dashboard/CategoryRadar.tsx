'use client';

import {
  RadarChart,
  PolarGrid,
  PolarAngleAxis,
  PolarRadiusAxis,
  Radar,
  ResponsiveContainer,
  Tooltip,
} from 'recharts';
import type { CategoryRating } from '@/lib/types/dashboard.types';
import { toBengaliNumber } from '@/lib/utils/format';

interface CategoryRadarProps {
  data: CategoryRating[];
}

function CustomTooltip({ active, payload }: { active?: boolean; payload?: { payload: CategoryRating; value: number }[] }) {
  if (!active || !payload?.length) return null;
  return (
    <div className="rounded-lg border border-gray-200 bg-white p-2.5 shadow-lg">
      <p className="text-sm font-bold text-gray-900 font-bengali">{payload[0].payload.category}</p>
      <p className="text-sm text-primary-700 font-bengali">রেটিং: {toBengaliNumber(payload[0].value)}</p>
    </div>
  );
}

export function CategoryRadar({ data }: CategoryRadarProps) {
  if (!data || data.length === 0) {
    return (
      <div className="flex h-52 items-center justify-center rounded-lg bg-gray-50">
        <p className="text-sm text-gray-400 font-bengali">ডেটা নেই</p>
      </div>
    );
  }

  return (
    <ResponsiveContainer width="100%" height={240}>
      <RadarChart data={data} margin={{ top: 10, right: 30, left: 30, bottom: 10 }}>
        <PolarGrid stroke="#e5e7eb" />
        <PolarAngleAxis
          dataKey="category"
          tick={{ fontSize: 11, fontFamily: 'Noto Sans Bengali, Inter, sans-serif', fill: '#6b7280' }}
        />
        <PolarRadiusAxis
          angle={30}
          domain={[0, 2000]}
          tickCount={5}
          tickFormatter={(v) => (v === 0 ? '' : toBengaliNumber(v))}
          tick={{ fontSize: 10, fill: '#9ca3af' }}
        />
        <Radar
          name="রেটিং"
          dataKey="rating"
          stroke="#006A4E"
          fill="#006A4E"
          fillOpacity={0.2}
          strokeWidth={2}
        />
        <Tooltip content={<CustomTooltip />} />
      </RadarChart>
    </ResponsiveContainer>
  );
}
