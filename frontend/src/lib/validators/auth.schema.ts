import { z } from 'zod';

export const GRADES = [
  { value: '৬ষ্ঠ', label: '৬ষ্ঠ শ্রেণী' },
  { value: '৭ম', label: '৭ম শ্রেণী' },
  { value: '৮ম', label: '৮ম শ্রেণী' },
  { value: '৯ম', label: '৯ম শ্রেণী' },
  { value: '১০ম', label: '১০ম শ্রেণী' },
  { value: 'একাদশ', label: 'একাদশ শ্রেণী' },
  { value: 'দ্বাদশ', label: 'দ্বাদশ শ্রেণী' },
] as const;

export const loginSchema = z.object({
  email: z
    .string()
    .min(1, 'ইমেইল দিন')
    .email('সঠিক ইমেইল ঠিকানা দিন'),
  password: z
    .string()
    .min(1, 'পাসওয়ার্ড দিন'),
});

export const registerSchema = z
  .object({
    name: z
      .string()
      .min(2, 'নাম কমপক্ষে ২ অক্ষরের হতে হবে')
      .max(100, 'নাম সর্বোচ্চ ১০০ অক্ষর'),
    email: z
      .string()
      .min(1, 'ইমেইল দিন')
      .email('সঠিক ইমেইল ঠিকানা দিন'),
    password: z
      .string()
      .min(8, 'পাসওয়ার্ড কমপক্ষে ৮ অক্ষরের হতে হবে')
      .max(100, 'পাসওয়ার্ড সর্বোচ্চ ১০০ অক্ষর'),
    confirmPassword: z
      .string()
      .min(1, 'পাসওয়ার্ড নিশ্চিত করুন'),
    grade: z
      .string()
      .min(1, 'শ্রেণী নির্বাচন করুন'),
    institution: z
      .string()
      .min(2, 'প্রতিষ্ঠানের নাম দিন')
      .max(200, 'প্রতিষ্ঠানের নাম সর্বোচ্চ ২০০ অক্ষর'),
  })
  .refine((data) => data.password === data.confirmPassword, {
    message: 'পাসওয়ার্ড মিলছে না',
    path: ['confirmPassword'],
  });

export type LoginFormValues = z.infer<typeof loginSchema>;
export type RegisterFormValues = z.infer<typeof registerSchema>;
