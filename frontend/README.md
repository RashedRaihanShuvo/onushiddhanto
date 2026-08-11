# onushiddhanto — Frontend

অনুসিদ্ধান্ত প্ল্যাটফর্মের Next.js 14 (App Router) frontend।

> সম্পূর্ণ প্রজেক্ট ডকুমেন্টেশন (টেক স্ট্যাক, API রেফারেন্স, ডিপ্লয়মেন্ট) আছে
> [রুট README](../README.md)-এ।

## দ্রুত শুরু

```bash
cp .env.local.example .env.local   # Windows PowerShell: Copy-Item .env.local.example .env.local
npm install
npm run dev
```

খুলুন → [http://localhost:3000](http://localhost:3000)

> ⚠️ Backend (`http://localhost:8080`) আলাদাভাবে চালু থাকতে হবে —
> দেখুন [backend সেটআপ](../README.md#-লোকাল-সেটআপ)।

## এনভায়রনমেন্ট ভেরিয়েবল

`.env.local` ফাইলে:

```env
NEXT_PUBLIC_API_URL=http://localhost:8080/api
NEXT_PUBLIC_APP_NAME=অনুসিদ্ধান্ত
```

## স্ক্রিপ্ট

| কমান্ড | কাজ |
|--------|------|
| `npm run dev` | ডেভেলপমেন্ট সার্ভার |
| `npm run build` | প্রোডাকশন বিল্ড (type-check সহ) |
| `npm run start` | বিল্ড করা অ্যাপ চালানো |
| `npm run lint` | ESLint |

## টেক স্ট্যাক

TypeScript 5 · Tailwind CSS 3.4 · shadcn/ui + Base UI · TanStack Query v5 ·
Zustand 5 · React Hook Form + Zod · Axios · Recharts · Noto Sans Bengali

## ফোল্ডার স্ট্রাকচার

```
src/
├── app/              # App Router — (auth), (main), admin route groups
├── components/       # admin, contest, dashboard, problem, layout, shared, ui
└── lib/
    ├── api/          # axios client + endpoint modules
    ├── hooks/        # TanStack Query hooks
    ├── store/        # Zustand stores
    ├── types/        # TypeScript types
    ├── validators/   # Zod schemas
    └── utils/        # format, rating helpers
```
