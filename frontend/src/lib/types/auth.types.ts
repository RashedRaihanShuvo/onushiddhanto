export type UserRole = 'STUDENT' | 'PROBLEM_SETTER' | 'ADMIN';

export interface User {
  userId: number;
  name: string;
  username: string;
  email: string;
  role: UserRole;
  rating: number;
  avatarUrl?: string;
}

export interface AuthTokens {
  accessToken: string;
  refreshToken: string;
}

export interface LoginRequest {
  email: string;
  password: string;
}

export interface RegisterRequest {
  name: string;
  email: string;
  password: string;
  username?: string;
  grade: string;
  institution: string;
}

export interface AuthResponse {
  user: User;
  accessToken: string;
  refreshToken: string;
}

export interface ApiErrorResponse {
  timestamp: string;
  status: number;
  error: string;
  message: string;
  path: string;
  fieldErrors?: Record<string, string>;
}
