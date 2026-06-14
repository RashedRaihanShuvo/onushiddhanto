import { z } from 'zod';

export const problemFilterSchema = z.object({
  search: z.string().optional(),
  category: z.string().optional(),
  difficulty: z.string().optional(),
  type: z.enum(['MCQ', 'SHORT_ANSWER']).optional(),
});

export type ProblemFilterValues = z.infer<typeof problemFilterSchema>;
