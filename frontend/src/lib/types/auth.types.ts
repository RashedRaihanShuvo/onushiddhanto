export type UserRole = 'STUDENT' | 'PROBLEM_SETTER' | 'ADMIN';

export interface User {
  userId: string;       // UUID
  name: string;
  username: string;
  email: string;
  role: UserRole;
  overallRating?: number;
}

// Matches backend AuthResponse (flat structure — no nested "user" object)
export interface AuthResponse {
  userId: string;
  accessToken: string;
  refreshToken: string;
  tokenType: string;
  expiresInMs: number;
  name: string;
  username: string;
  email: string;
  role: UserRole;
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

export interface ApiErrorResponse {
  timestamp: string;
  status: number;
  error: string;
  message: string;
  path: string;
  fieldErrors?: Record<string, string>;
}
