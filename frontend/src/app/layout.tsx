import type { Metadata } from 'next';
import { Inter } from 'next/font/google';
import '@fontsource/noto-sans-bengali/400.css';
import '@fontsource/noto-sans-bengali/700.css';
import './globals.css';
import { Providers } from './providers';

const inter = Inter({ subsets: ['latin'], variable: '--font-sans' });

export const metadata: Metadata = {
  title: 'অনুসিদ্ধান্ত',
  description: 'বাংলাদেশের শিক্ষার্থীদের জন্য যুক্তি চর্চার প্ল্যাটফর্ম',
  keywords: ['বাংলা', 'সমস্যা সমাধান', 'প্রতিযোগিতা', 'শিক্ষা'],
};

export default function RootLayout({
  children,
}: {
  children: React.ReactNode;
}) {
  return (
    <html lang="bn" className={inter.variable}>
      <body className="min-h-screen bg-gray-50 font-bengali antialiased">
        <Providers>{children}</Providers>
      </body>
    </html>
  );
}
