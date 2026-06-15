import { NextResponse, type NextRequest } from 'next/server';

const PROTECTED_PREFIXES = ['/dashboard', '/problems', '/contests', '/leaderboard', '/profile'];
const ADMIN_PREFIX = '/admin';
const AUTH_PAGES = ['/login', '/register'];

export function middleware(request: NextRequest) {
  const { pathname } = request.nextUrl;

  // Read auth state from cookie that the client sets after login
  const accessToken = request.cookies.get('accessToken')?.value;
  const userRole = request.cookies.get('userRole')?.value;

  const isLoggedIn = !!accessToken;

  // Redirect logged-in users away from auth pages
  if (AUTH_PAGES.some((p) => pathname.startsWith(p)) && isLoggedIn) {
    return NextResponse.redirect(new URL('/dashboard', request.url));
  }

  // Protect main pages
  if (PROTECTED_PREFIXES.some((p) => pathname.startsWith(p)) && !isLoggedIn) {
    const loginUrl = new URL('/login', request.url);
    loginUrl.searchParams.set('next', pathname);
    return NextResponse.redirect(loginUrl);
  }

  // Admin area — ADMIN sees everything, PROBLEM_SETTER only /admin/problems
  if (pathname.startsWith(ADMIN_PREFIX)) {
    if (!isLoggedIn) {
      return NextResponse.redirect(new URL('/login', request.url));
    }
    const isAdmin = userRole === 'ADMIN';
    const isProblemSetter = userRole === 'PROBLEM_SETTER';
    if (!isAdmin && !isProblemSetter) {
      return NextResponse.redirect(new URL('/dashboard', request.url));
    }
    if (isProblemSetter && !pathname.startsWith('/admin/problems')) {
      return NextResponse.redirect(new URL('/admin/problems', request.url));
    }
  }

  return NextResponse.next();
}

export const config = {
  matcher: [
    '/dashboard/:path*',
    '/problems/:path*',
    '/contests/:path*',
    '/leaderboard/:path*',
    '/profile/:path*',
    '/admin/:path*',
    '/login',
    '/register',
  ],
};
