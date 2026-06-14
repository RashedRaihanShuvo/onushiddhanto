import Link from 'next/link';
import { BookOpen, Trophy, Brain, ArrowRight, CheckCircle, Users, Star } from 'lucide-react';

const features = [
  {
    icon: Brain,
    title: 'কোডিং ছাড়া',
    description:
      'প্রোগ্রামিং না জেনেও সমস্যা সমাধান করো। MCQ ও সংক্ষিপ্ত উত্তরের মাধ্যমে যুক্তিশক্তি বাড়াও।',
    color: 'bg-emerald-100 text-emerald-700',
  },
  {
    icon: BookOpen,
    title: 'সম্পূর্ণ বাংলায়',
    description:
      'সব প্রশ্ন ও ব্যাখ্যা বাংলায়। মাতৃভাষায় শেখো, মাতৃভাষায় এগিয়ে যাও।',
    color: 'bg-blue-100 text-blue-700',
  },
  {
    icon: Trophy,
    title: 'কারিকুলাম অনুযায়ী',
    description:
      'বাংলাদেশের স্কুল-কলেজের পাঠ্যক্রম অনুসরণ করে সাজানো বিষয়ভিত্তিক সমস্যার সংগ্রহ।',
    color: 'bg-amber-100 text-amber-700',
  },
];

const stats = [
  { label: 'সক্রিয় শিক্ষার্থী', value: '৫,০০০+', icon: Users },
  { label: 'সমস্যার সংগ্রহ', value: '১,২০০+', icon: BookOpen },
  { label: 'প্রতিযোগিতা আয়োজিত', value: '৫০+', icon: Trophy },
  { label: 'সর্বোচ্চ রেটিং', value: '২,৪০০', icon: Star },
];

export default function LandingPage() {
  return (
    <div className="min-h-screen bg-white">
      {/* Top nav */}
      <header className="border-b border-gray-100 px-4 py-4">
        <div className="mx-auto flex max-w-7xl items-center justify-between">
          <span className="text-2xl font-bold text-primary-700 font-bengali">অনুসিদ্ধান্ত</span>
          <div className="flex items-center gap-3">
            <Link
              href="/login"
              className="rounded-md px-4 py-2 text-sm font-medium text-gray-600 hover:bg-gray-100 transition-colors font-bengali"
            >
              লগইন
            </Link>
            <Link
              href="/register"
              className="rounded-md bg-primary-700 px-4 py-2 text-sm font-medium text-white hover:bg-primary-800 transition-colors font-bengali"
            >
              নিবন্ধন
            </Link>
          </div>
        </div>
      </header>

      {/* Hero */}
      <section className="relative overflow-hidden bg-gradient-to-br from-primary-700 via-primary-800 to-primary-900 py-24 px-4">
        <div className="absolute inset-0 opacity-10">
          <div className="absolute top-10 left-10 h-64 w-64 rounded-full bg-white blur-3xl" />
          <div className="absolute bottom-10 right-10 h-64 w-64 rounded-full bg-secondary-400 blur-3xl" />
        </div>
        <div className="relative mx-auto max-w-4xl text-center">
          <div className="mb-4 inline-flex items-center gap-2 rounded-full bg-white/10 px-4 py-1.5 text-sm text-white/80 font-bengali">
            <CheckCircle className="h-4 w-4 text-secondary-400" />
            বাংলাদেশের প্রথম যুক্তি চর্চার প্ল্যাটফর্ম
          </div>
          <h1 className="mt-4 text-4xl font-bold leading-tight text-white sm:text-5xl lg:text-6xl font-bengali">
            যুক্তি দিয়ে জয় করো,
            <span className="block text-secondary-400">বাংলায় শেখো</span>
          </h1>
          <p className="mt-6 text-lg text-white/80 max-w-2xl mx-auto font-bengali leading-relaxed">
            কোডিং ছাড়াই সমস্যা সমাধান করো। গণিত, বিজ্ঞান, যুক্তি — সব বিষয়ের সমস্যা বাংলায়।
            প্রতিযোগিতায় অংশ নাও, র‍্যাংকিং বাড়াও, সেরা হও।
          </p>
          <div className="mt-10 flex flex-wrap items-center justify-center gap-4">
            <Link
              href="/register"
              className="flex items-center gap-2 rounded-lg bg-secondary-500 px-8 py-3.5 text-base font-bold text-white shadow-lg hover:bg-secondary-600 transition-all hover:scale-105 font-bengali"
            >
              এখনই শুরু করো
              <ArrowRight className="h-5 w-5" />
            </Link>
            <Link
              href="/problems"
              className="flex items-center gap-2 rounded-lg border-2 border-white/30 bg-white/10 px-8 py-3.5 text-base font-medium text-white hover:bg-white/20 transition-all font-bengali"
            >
              সমস্যা দেখো
            </Link>
          </div>
        </div>
      </section>

      {/* Stats */}
      <section className="border-b border-gray-100 bg-gray-50 py-12 px-4">
        <div className="mx-auto max-w-5xl grid grid-cols-2 gap-6 sm:grid-cols-4">
          {stats.map(({ label, value, icon: Icon }) => (
            <div key={label} className="text-center">
              <div className="mx-auto mb-2 flex h-10 w-10 items-center justify-center rounded-full bg-primary-100">
                <Icon className="h-5 w-5 text-primary-700" />
              </div>
              <p className="text-2xl font-bold text-primary-700 font-bengali">{value}</p>
              <p className="mt-1 text-sm text-gray-500 font-bengali">{label}</p>
            </div>
          ))}
        </div>
      </section>

      {/* Features */}
      <section className="py-20 px-4">
        <div className="mx-auto max-w-6xl">
          <div className="text-center mb-12">
            <h2 className="text-3xl font-bold text-gray-900 font-bengali">কেন অনুসিদ্ধান্ত?</h2>
            <p className="mt-3 text-gray-500 font-bengali">তোমার শেখার পথকে সহজ করতে আমরা প্রস্তুত</p>
          </div>
          <div className="grid gap-8 sm:grid-cols-3">
            {features.map(({ icon: Icon, title, description, color }) => (
              <div
                key={title}
                className="group rounded-2xl border border-gray-100 bg-white p-8 shadow-sm hover:shadow-md transition-shadow"
              >
                <div className={`mb-4 inline-flex h-12 w-12 items-center justify-center rounded-xl ${color}`}>
                  <Icon className="h-6 w-6" />
                </div>
                <h3 className="mb-2 text-xl font-bold text-gray-900 font-bengali">{title}</h3>
                <p className="text-gray-500 font-bengali leading-relaxed">{description}</p>
              </div>
            ))}
          </div>
        </div>
      </section>

      {/* CTA */}
      <section className="bg-primary-700 py-16 px-4">
        <div className="mx-auto max-w-3xl text-center">
          <h2 className="text-3xl font-bold text-white font-bengali">
            আজই যোগ দাও হাজারো শিক্ষার্থীর সাথে
          </h2>
          <p className="mt-4 text-white/80 font-bengali">
            বিনামূল্যে নিবন্ধন করো এবং প্রথম দিন থেকেই শেখা শুরু করো।
          </p>
          <Link
            href="/register"
            className="mt-8 inline-flex items-center gap-2 rounded-lg bg-secondary-500 px-8 py-3.5 text-base font-bold text-white hover:bg-secondary-600 transition-all hover:scale-105 font-bengali"
          >
            বিনামূল্যে শুরু করো
            <ArrowRight className="h-5 w-5" />
          </Link>
        </div>
      </section>

      {/* Footer */}
      <footer className="bg-gray-900 py-8 px-4 text-center">
        <p className="text-gray-400 text-sm font-bengali">
          © ২০২৬ অনুসিদ্ধান্ত — সকল স্বত্ব সংরক্ষিত
        </p>
      </footer>
    </div>
  );
}
