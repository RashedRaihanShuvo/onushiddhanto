import { z } from 'zod';

// ─── Problem Schema ─────────────────────────────────────────────────────────

export const problemSchema = z
  .object({
    titleBangla: z
      .string()
      .min(3, 'শিরোনাম কমপক্ষে ৩ অক্ষরের হতে হবে')
      .max(500, 'শিরোনাম সর্বোচ্চ ৫০০ অক্ষর'),
    questionBangla: z.string().min(10, 'বিবরণ কমপক্ষে ১০ অক্ষরের হতে হবে'),
    explanationBangla: z.string().optional(),
    category: z.string().min(1, 'ক্যাটাগরি নির্বাচন করুন'),
    difficulty: z.enum(['BEGINNER', 'EASY', 'MEDIUM', 'HARD', 'EXPERT'], {
      message: 'কঠিনতা স্তর নির্বাচন করুন',
    }),
    difficultyRating: z
      .number({ message: 'রেটিং সংখ্যা দিন' })
      .min(800, 'রেটিং সর্বনিম্ন ৮০০')
      .max(3500, 'রেটিং সর্বোচ্চ ৩৫০০'),
    problemType: z.enum(['MCQ', 'SHORT_ANSWER'], {
      message: 'সমস্যার ধরন নির্বাচন করুন',
    }),
    // Flat MCQ fields — transformed to options[] before API submission
    optionA: z.string().optional(),
    optionB: z.string().optional(),
    optionC: z.string().optional(),
    optionD: z.string().optional(),
    correctOption: z.enum(['A', 'B', 'C', 'D']).optional(),
  })
  .refine(
    (data) => {
      if (data.problemType !== 'MCQ') return true;
      return !!(data.optionA?.trim() && data.optionB?.trim() && data.optionC?.trim() && data.optionD?.trim());
    },
    { message: 'সব ৪টি অপশন পূরণ করুন', path: ['optionA'] },
  )
  .refine(
    (data) => {
      if (data.problemType !== 'MCQ') return true;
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
    .max(300, 'শিরোনাম সর্বোচ্চ ৩০০ অক্ষর'),
  descriptionBangla: z.string().optional(),
  startTime: z.string().min(1, 'শুরুর তারিখ ও সময় দিন'),
  endTime: z.string().min(1, 'শেষের তারিখ ও সময় দিন'),
});

export type ContestFormValues = z.infer<typeof contestSchema>;
