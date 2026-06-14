import { z } from 'zod';

export const loginSchema = z.object({
  email: z
    .string()
    .min(1, 'ইমেইল দিন')
    .email('সঠিক ইমেইল দিন'),
  password: z
    .string()
    .min(1, 'পাসওয়ার্ড দিন'),
});

export const registerSchema = z.object({
  name: z
    .string()
    .min(2, 'নাম কমপক্ষে ২ অক্ষরের হতে হবে')
    .max(100, 'নাম সর্বোচ্চ ১০০ অক্ষর'),
  username: z
    .string()
    .min(3, 'ইউজারনেম কমপক্ষে ৩ অক্ষর')
    .max(30, 'ইউজারনেম সর্বোচ্চ ৩০ অক্ষর')
    .regex(/^[a-zA-Z0-9_]+$/, 'ইউজারনেমে শুধু ইংরেজি অক্ষর, সংখ্যা ও _ ব্যবহার করুন')
    .optional()
    .or(z.literal('')),
  email: z
    .string()
    .min(1, 'ইমেইল দিন')
    .email('সঠিক ইমেইল দিন'),
  password: z
    .string()
    .min(6, 'পাসওয়ার্ড কমপক্ষে ৬ অক্ষর')
    .max(100, 'পাসওয়ার্ড সর্বোচ্চ ১০০ অক্ষর'),
  confirmPassword: z.string().min(1, 'পাসওয়ার্ড নিশ্চিত করুন'),
}).refine((data) => data.password === data.confirmPassword, {
  message: 'পাসওয়ার্ড মিলছে না',
  path: ['confirmPassword'],
});

export type LoginFormValues = z.infer<typeof loginSchema>;
export type RegisterFormValues = z.infer<typeof registerSchema>;
