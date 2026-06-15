'use client';

import {
  AreaChart,
  Area,
  XAxis,
  YAxis,
  CartesianGrid,
  Tooltip,
  ResponsiveContainer,
} from 'recharts';
import type { RatingPoint } from '@/lib/types/dashboard.types';
import { getRatingInfo } from '@/lib/utils/rating';
import { toBengaliNumber } from '@/lib/utils/format';

interface RatingGraphProps {
  data: RatingPoint[];
}

function CustomTooltip({ active, payload }: { active?: boolean; payload?: { payload: RatingPoint }[] }) {
  if (!active || !payload?.length) return null;
  const point = payload[0].payload;
  const info = getRatingInfo(point.rating);
  const contestLabel = point.contestName ?? point.contestTitle;

  return (
    <div className="rounded-lg border border-gray-200 bg-white p-3 shadow-lg">
      {contestLabel && (
        <p className="mb-1 text-xs text-gray-500 font-bengali">{contestLabel}</p>
      )}
      <p className={`text-lg font-bold font-bengali ${info.color}`}>
        {toBengaliNumber(point.rating)}
      </p>
      {point.ratingChange !== undefined && (
        <p className={`text-sm font-semibold font-bengali ${point.ratingChange >= 0 ? 'text-green-600' : 'text-red-500'}`}>
          {point.ratingChange >= 0 ? '+' : ''}{toBengaliNumber(point.ratingChange)}
        </p>
      )}
      <p className="mt-1 text-xs text-gray-400 font-bengali">{info.tier}</p>
    </div>
  );
}

function CustomDot(props: { cx?: number; cy?: number; payload?: RatingPoint }) {
  const { cx, cy, payload } = props;
  if (!payload) return null;
  const info = getRatingInfo(payload.rating);
  return (
    <circle
      cx={cx}
      cy={cy}
      r={5}
      fill={info.hex}
      stroke="white"
      strokeWidth={2}
    />
  );
}

function formatXDate(dateStr: string) {
  try {
    const d = new Date(dateStr);
    return d.toLocaleDateString('bn-BD', { month: 'short', day: 'numeric' });
  } catch {
    return dateStr;
  }
}

export function RatingGraph({ data }: RatingGraphProps) {
  if (!data || data.length === 0) {
    return (
      <div className="flex h-52 items-center justify-center rounded-lg bg-gray-50">
        <p className="text-sm text-gray-400 font-bengali">কোনো কনটেস্ট ইতিহাস নেই</p>
      </div>
    );
  }

  const ratings = data.map((d) => d.rating);
  const minY = Math.max(0, Math.min(...ratings) - 100);
  const maxY = Math.max(...ratings) + 100;
  const lastRating = data[data.length - 1]?.rating ?? 1000;
  const lineColor = getRatingInfo(lastRating).hex;

  return (
    <ResponsiveContainer width="100%" height={220}>
      <AreaChart data={data} margin={{ top: 8, right: 8, left: -10, bottom: 0 }}>
        <defs>
          <linearGradient id="ratingGrad" x1="0" y1="0" x2="0" y2="1">
            <stop offset="5%" stopColor={lineColor} stopOpacity={0.25} />
            <stop offset="95%" stopColor={lineColor} stopOpacity={0} />
          </linearGradient>
        </defs>
        <CartesianGrid strokeDasharray="3 3" stroke="#f3f4f6" vertical={false} />
        <XAxis
          dataKey="date"
          tickFormatter={formatXDate}
          tick={{ fontSize: 11, fontFamily: 'Noto Sans Bengali, Inter, sans-serif', fill: '#9ca3af' }}
          tickLine={false}
          axisLine={false}
          interval="preserveStartEnd"
        />
        <YAxis
          domain={[minY, maxY]}
          tickFormatter={(v) => toBengaliNumber(v)}
          tick={{ fontSize: 11, fontFamily: 'Noto Sans Bengali, Inter, sans-serif', fill: '#9ca3af' }}
          tickLine={false}
          axisLine={false}
          width={48}
        />
        <Tooltip content={<CustomTooltip />} />
        <Area
          type="monotone"
          dataKey="rating"
          stroke={lineColor}
          strokeWidth={2.5}
          fill="url(#ratingGrad)"
          dot={<CustomDot />}
          activeDot={{ r: 7, fill: lineColor, stroke: 'white', strokeWidth: 2 }}
        />
      </AreaChart>
    </ResponsiveContainer>
  );
}
