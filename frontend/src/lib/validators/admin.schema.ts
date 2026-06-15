import { z } from 'zod';

// ─── Problem Schema ─────────────────────────────────────────────────────────

export const problemSchema = z
  .object({
    title: z
      .string()
      .min(3, 'শিরোনাম কমপক্ষে ৩ অক্ষরের হতে হবে')
      .max(200, 'শিরোনাম সর্বোচ্চ ২০০ অক্ষর'),
    statement: z.string().min(10, 'বিবরণ কমপক্ষে ১০ অক্ষরের হতে হবে'),
    category: z.string().min(1, 'ক্যাটাগরি নির্বাচন করুন'),
    difficultyLevel: z.enum(['EASY', 'MEDIUM', 'HARD'], {
      message: 'কঠিনতা স্তর নির্বাচন করুন',
    }),
    difficulty: z
      .number({ message: 'রেটিং সংখ্যা দিন' })
      .min(800, 'রেটিং সর্বনিম্ন ৮০০')
      .max(2000, 'রেটিং সর্বোচ্চ ২০০০'),
    type: z.enum(['MCQ', 'SHORT_ANSWER'], {
      message: 'সমস্যার ধরন নির্বাচন করুন',
    }),
    // Flat MCQ fields — transformed to options[] before API submission
    optionA: z.string().optional(),
    optionB: z.string().optional(),
    optionC: z.string().optional(),
    optionD: z.string().optional(),
    correctOption: z.enum(['A', 'B', 'C', 'D']).optional(),
    explanation: z.string().optional(),
  })
  .refine(
    (data) => {
      if (data.type !== 'MCQ') return true;
      return !!(data.optionA?.trim() && data.optionB?.trim() && data.optionC?.trim() && data.optionD?.trim());
    },
    { message: 'সব ৪টি অপশন পূরণ করুন', path: ['optionA'] },
  )
  .refine(
    (data) => {
      if (data.type !== 'MCQ') return true;
      return !!data.correctOption;
    },
    { message: 'সঠিক উত্তর নির্বাচন করুন', path: ['correctOption'] },
  );

export type ProblemFormValues = z.infer<typeof problemSchema>;

// ─── Contest Schema ─────────────────────────────────────────────────────────

export const contestSchema = z.object({
  title: z
    .string()
    .min(3, 'শিরোনাম কমপক্ষে ৩ অক্ষরের হতে হবে')
    .max(200, 'শিরোনাম সর্বোচ্চ ২০০ অক্ষর'),
  description: z.string().min(10, 'বিবরণ কমপক্ষে ১০ অক্ষরের হতে হবে'),
  startTime: z.string().min(1, 'শুরুর তারিখ ও সময় দিন'),
  durationMinutes: z
    .number({ message: 'সময়কাল সংখ্যা দিন' })
    .min(15, 'সময়কাল কমপক্ষে ১৫ মিনিট')
    .max(600, 'সময়কাল সর্বোচ্চ ৬০০ মিনিট'),
});

export type ContestFormValues = z.infer<typeof contestSchema>;
