# onushiddhanto (অনুসিদ্ধান্ত)

> "কোডিং ও ভাষার বাধা ছাড়াই বাংলাদেশের স্কুল-কলেজের শিক্ষার্থীদের জন্য প্রথম লজিক্যাল প্রবলেম সলভিং প্ল্যাটফর্ম।"

![Java](https://img.shields.io/badge/Java-21-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.4.1-brightgreen)
![Next.js](https://img.shields.io/badge/Next.js-14.2-black)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-blue)

## 📖 প্রজেক্ট পরিচিতি

**onushiddhanto** হলো বাংলাদেশের ষষ্ঠ থেকে দ্বাদশ শ্রেণির শিক্ষার্থীদের জন্য একটি বাংলা ভাষার
লজিক্যাল প্রবলেম সলভিং প্ল্যাটফর্ম। এখানে শিক্ষার্থীরা **কোনো কোডিং ছাড়াই** গণিত, যুক্তি এবং
অ্যালগরিদমিক চিন্তার সমস্যা নিজেদের একাডেমিক লেভেল ও কারিকুলাম অনুযায়ী সমাধান করতে পারবে।

Codeforces-অনুপ্রাণিত rating system, লাইভ কনটেস্ট, ক্যাটাগরি-ভিত্তিক দুর্বলতা বিশ্লেষণ এবং
personalized problem recommendation — সবকিছুই সম্পূর্ণ বাংলা ইন্টারফেসে।

## 🗂️ রিপোজিটরি স্ট্রাকচার

এটি একটি **monorepo** — একই রিপোতে backend ও frontend দুটোই আছে।

```
onushiddhanto/
├── backend/         # Spring Boot 3.4.1 REST API (Java 21, Maven)
├── frontend/        # Next.js 14 App Router (TypeScript, Tailwind)
├── render.yaml      # Render.com Blueprint — backend deploy
├── build_pptx.py    # একাডেমিক ডিফেন্স প্রেজেন্টেশন জেনারেটর
└── README.md
```

## 🛠️ টেক স্ট্যাক

### Backend

| স্তর | প্রযুক্তি |
|------|-----------|
| Language / Runtime | Java 21 |
| Framework | Spring Boot 3.4.1 (Web, Data JPA, Validation) |
| Database | PostgreSQL 16 |
| Security | Spring Security 6 + JWT (jjwt 0.12.x) + BCrypt (strength 12) |
| Rate limiting | Bucket4j 8.10.x (login / submission / general — আলাদা bucket) |
| Caching | Caffeine (in-process, named caches) |
| Mapping / Boilerplate | MapStruct 1.6.3, Lombok |
| Testing | JUnit 5, Testcontainers |
| Build | Maven (wrapper সহ — `mvnw` / `mvnw.cmd`) |

### Frontend

| স্তর | প্রযুক্তি |
|------|-----------|
| Framework | Next.js 14.2 (App Router) |
| Language | TypeScript 5 |
| Styling | Tailwind CSS 3.4 + shadcn/ui + Base UI |
| Server state | TanStack Query v5 |
| Client state | Zustand 5 |
| Forms / Validation | React Hook Form 7 + Zod 4 |
| HTTP | Axios (interceptor-এ auto token refresh) |
| Charts | Recharts 3 |
| Icons / Font | lucide-react, Noto Sans Bengali |

### Infrastructure

| স্তর | প্রযুক্তি |
|------|-----------|
| Backend hosting | Render.com (Docker, free tier) |
| Frontend hosting | Vercel |
| Database | Neon.tech / Supabase (managed PostgreSQL) |
| Local dev | Docker Compose (PostgreSQL 16-alpine) |

## ✅ ইমপ্লিমেন্টেড ফিচার

| Phase | মডিউল | স্ট্যাটাস |
|-------|--------|-----------|
| 1 | JWT Auth (Register / Login / Refresh / Logout), Rate Limiting, Account Lock | ✅ সম্পন্ন |
| 2 | Problem Management (MCQ + Short Answer), Recommendation Engine | ✅ সম্পন্ন |
| 3 | Submission System, Elo-style Category Rating, Contest Rating Engine | ✅ সম্পন্ন |
| 4 | Live Contest System, Real-time Leaderboard, ContestScheduler | ✅ সম্পন্ন |
| 5 | Student Dashboard, Profile Module, Global Leaderboard | ✅ সম্পন্ন |
| 6 | Next.js Frontend — সব পেজ, Admin Panel, Charts | ✅ সম্পন্ন |
| 7 | Deployment — Render (backend) + Vercel (frontend) | 🚧 চলমান |

## 📂 ফোল্ডার স্ট্রাকচার

### Backend — `backend/src/main/java/com/onushiddhanto/`

```
├── OnushiddhantoApplication.java
├── config/        # SecurityConfig, CacheConfig, CorsConfig,
│                  #   JwtProperties, RateLimitFilter, RateLimitProperties
├── controller/    # Auth, Problem, Submission, Contest, Profile,
│                  #   Dashboard, Leaderboard
├── service/       # interface + impl/ (Auth, Problem, Submission, Contest, Rating,
│                  #   Recommendation, Leaderboard, GlobalLeaderboard, Profile, Dashboard)
├── repository/    # User, Problem, Submission, Contest, CategoryRating, RatingHistory,
│                  #   StudentProfile, ContestRegistration, ContestProblem, RefreshToken
├── entity/        # BaseEntity, User, Problem, ProblemOption, Contest, ContestProblem,
│                  #   ContestRegistration, Submission, StudentProfile, CategoryRating,
│                  #   RatingHistory, RefreshToken
├── dto/
│   ├── request/   # Register, Login, UpdateProfile, CreateProblem, CreateContest, Submission…
│   └── response/  # Auth, Profile, Dashboard, Leaderboard, Problem, Submission, Contest…
├── enums/         # Role, Category, Difficulty, ProblemType, ProblemStatus,
│                  #   ContestStatus, Verdict
├── exception/     # Custom exceptions + GlobalExceptionHandler
├── scheduler/     # ContestScheduler (SCHEDULED→LIVE→ENDED transitions)
├── security/      # JwtService, JwtAuthenticationFilter, CustomUserDetailsService
├── specification/ # ProblemSpecification (dynamic filtering)
└── util/          # RatingUtil
```

`backend/src/main/resources/` — `application.properties` (common),
`application-dev.properties`, `application-prod.properties`,
`schema.sql` (idempotent), `data.sql` (seed problems)।

### Frontend — `frontend/src/`

```
├── app/
│   ├── (auth)/            # login, register  — আলাদা layout
│   ├── (main)/            # dashboard, problems, problems/[id],
│   │                      #   contests, contests/[id], leaderboard,
│   │                      #   profile/[username]
│   ├── admin/             # admin dashboard, problems (list/new/edit),
│   │                      #   contests (list/new/edit)
│   ├── fonts/
│   ├── layout.tsx
│   └── page.tsx           # ল্যান্ডিং পেজ
├── components/
│   ├── admin/             # ProblemForm, ContestForm, ContestProblemManager
│   ├── contest/           # ContestCard, Leaderboard, LiveTimer, ProblemPanel
│   ├── dashboard/         # CategoryRadar, RatingGraph, RecentSubmissions,
│   │                      #   StatsCard, UpcomingContests, WeakTopics
│   ├── problem/           # ProblemCard, RecommendedProblems, VerdictDisplay
│   ├── layout/            # Navbar, Footer
│   ├── shared/            # EmptyState, ErrorBoundary, LoadingSpinner, Toast
│   └── ui/                # shadcn/ui primitives
└── lib/
    ├── api/               # axios client + auth, problem, submission,
    │                      #   contest, dashboard, admin API
    ├── hooks/             # useAuth, useProblems, useContest, useDashboard, useAdmin
    ├── store/             # auth.store, contest.store (Zustand)
    ├── types/             # auth, problem, contest, dashboard types
    ├── validators/        # Zod schemas
    └── utils/             # format, rating helpers
```

## ✅ প্রয়োজনীয়তা

| টুল | ভার্সন | কেন দরকার |
|-----|--------|------------|
| **JDK** | 21 | Backend build ও run |
| **Node.js** | 18.17+ (LTS 20 প্রস্তাবিত) | Frontend |
| **PostgreSQL** | 16 | Database (অথবা Docker দিয়ে) |
| **Docker + Compose** | সর্বশেষ | লোকাল DB চালানোর সহজ উপায় (ঐচ্ছিক) |
| **Git** | সর্বশেষ | Version control |

## 🚀 লোকাল সেটআপ

### ১. রিপোজিটরি ক্লোন

```bash
git clone https://github.com/RashedRaihanShuvo/onushiddhanto.git
cd onushiddhanto
```

### ২. Backend সেটআপ

```bash
cd backend
cp .env.example .env       # Windows PowerShell: Copy-Item .env.example .env
```

`.env` ফাইলে অন্তত `JWT_SECRET` এবং ডেটাবেজ পাসওয়ার্ড সেট করুন:

```bash
openssl rand -base64 48    # শক্তিশালী JWT secret তৈরি
```

> **নোট:** `docker-compose.yml` এবং `.env.example` দুটোই `backend/` ফোল্ডারে আছে — রুটে নয়।

#### ২ক. পুরোটা Docker দিয়ে (সবচেয়ে সহজ)

```bash
docker-compose up --build      # backend/ ফোল্ডার থেকে
```

#### ২খ. শুধু DB Docker-এ, অ্যাপ লোকালি

```bash
docker-compose up -d postgres
./mvnw spring-boot:run          # Windows: mvnw.cmd spring-boot:run
```

#### ২গ. বিল্ড (jar তৈরি)

```bash
./mvnw clean package            # Windows: mvnw.cmd clean package
java -jar target/onushiddhanto-0.0.1-SNAPSHOT.jar
```

Backend চালু হবে → `http://localhost:8080`

`dev` প্রোফাইলে `schema.sql` + `data.sql` স্বয়ংক্রিয়ভাবে চলে, তাই প্রথমবারেই sample
problem seed হয়ে যাবে। Rate limit dev-এ শিথিল করা আছে (১০০০ req/sec) যাতে টেস্টিং সহজ হয়।

### ৩. Frontend সেটআপ

নতুন টার্মিনালে:

```bash
cd frontend
cp .env.local.example .env.local   # Windows PowerShell: Copy-Item .env.local.example .env.local
npm install
npm run dev
```

Frontend চালু হবে → `http://localhost:3000`

`.env.local`-এ থাকবে:

```env
NEXT_PUBLIC_API_URL=http://localhost:8080/api
NEXT_PUBLIC_APP_NAME=অনুসিদ্ধান্ত
```

### ৪. প্রোডাকশন বিল্ড টেস্ট (frontend)

```bash
npm run build && npm run start
```

## 🔌 API এন্ডপয়েন্ট

সব endpoint-এর base path: `/api`। সুরক্ষিত endpoint-এ header লাগবে —
`Authorization: Bearer <accessToken>`

### Auth — `/api/auth`

| Method | Path | বর্ণনা | Auth |
|--------|------|--------|------|
| POST | `/register` | নতুন অ্যাকাউন্ট তৈরি | Public |
| POST | `/login` | লগইন → JWT pair | Public |
| POST | `/refresh` | access token রিনিউ | Public |
| POST | `/logout` | refresh token বাতিল | Public |

```bash
# রেজিস্ট্রেশন (username optional — না দিলে নাম থেকে auto-generate)
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"name":"রাকিব","username":"rakib_47","email":"rakib@example.com","password":"secret123"}'

# লগইন
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"rakib@example.com","password":"secret123"}'
```

---

### Profile — `/api/profile`

| Method | Path | বর্ণনা | Auth |
|--------|------|--------|------|
| GET | `/me` | নিজের সম্পূর্ণ profile (email, avgSolveTime সহ) | ✅ |
| PUT | `/me` | profile update (name, username, grade, institution, bio) | ✅ |
| GET | `/{username}` | অন্যের public profile | Public |

---

### Dashboard — `/api/dashboard`

| Method | Path | বর্ণনা | Cache |
|--------|------|--------|-------|
| GET | `/` | সম্পূর্ণ dashboard — একটি call-এ সব data | 5 min |
| GET | `/stats` | compact stats snapshot | 5 min |
| GET | `/activity` | last 30 দিনের daily activity | — |
| GET | `/improvement` | last 6 মাসের rating graph data | 10 min |
| GET | `/weak-topics` | কোন category-তে দুর্বল | 10 min |

`GET /api/dashboard` একটি call-এ দেয়: overall rating, global rank, category ratings,
total solved (category breakdown), current streak, last 10 submissions, upcoming contests,
5 recommended problems, 6-month rating history।

---

### Problems — `/api/problems`

| Method | Path | বর্ণনা | Auth |
|--------|------|--------|------|
| GET | `/` | সব problem (filter: category, difficulty, type, status) | Public |
| GET | `/{id}` | একটি problem | Public |
| GET | `/random` | random problem | ✅ |
| GET | `/recommended?limit=5` | personalized recommendations | ✅ |
| POST | `/` | নতুন problem তৈরি | ADMIN / PROBLEM_SETTER |
| PUT | `/{id}` | problem update | ADMIN / PROBLEM_SETTER |
| DELETE | `/{id}` | problem delete | ADMIN / PROBLEM_SETTER |
| POST | `/{id}/publish` | DRAFT → PUBLISHED | ADMIN |

---

### Submissions — `/api/submissions`

| Method | Path | বর্ণনা | Auth |
|--------|------|--------|------|
| POST | `/practice` | practice submit → instant verdict + rating | ✅ |
| POST | `/contest/{contestId}` | contest submit (LIVE only) | ✅ |
| GET | `/my` | নিজের submission history | ✅ |
| GET | `/my/stats` | accuracy, avg time, category ratings | ✅ |
| GET | `/problem/{problemId}` | একটি problem-এ নিজের সব attempt | ✅ |

---

### Contests — `/api/contests`

| Method | Path | বর্ণনা | Auth |
|--------|------|--------|------|
| GET | `/` | contest list (filter by status) | Public |
| GET | `/upcoming` | আসন্ন contest | Public |
| GET | `/{id}` | contest detail | Public |
| GET | `/{id}/problems` | contest-এর problems (LIVE/ENDED/RATED) | Public |
| GET | `/{id}/leaderboard` | contest leaderboard | Public |
| POST | `/{id}/register` | contest-এ register | ✅ |
| GET | `/{id}/my-status` | নিজের participation status | ✅ |
| POST | `/` | নতুন contest তৈরি | ADMIN |
| PUT | `/{id}` | contest update | ADMIN |
| POST | `/{id}/problems` | problem add | ADMIN |
| DELETE | `/{id}/problems/{pid}` | problem remove | ADMIN |
| POST | `/{id}/schedule` | DRAFT → SCHEDULED | ADMIN |
| POST | `/{id}/cancel` | contest বাতিল | ADMIN |
| POST | `/{id}/calculate-ratings` | rating calculate (ENDED → RATED) | ADMIN |
| GET | `/{id}/stats` | participant stats | ADMIN |

---

### Global Leaderboard — `/api/leaderboard`

| Method | Path | বর্ণনা | Cache |
|--------|------|--------|-------|
| GET | `/` | overall rating leaderboard (paginated) | 10 min |
| GET | `/category/{cat}` | category-wise leaderboard | 10 min |
| GET | `/my-rank` | নিজের global rank ও category ranks | — |

---

## 🖥️ Frontend পেজসমূহ

| রুট | বর্ণনা | Auth |
|-----|--------|------|
| `/` | ল্যান্ডিং পেজ | Public |
| `/login`, `/register` | অথেনটিকেশন | Public |
| `/dashboard` | স্ট্যাটস, rating graph, weak topics, recommendations | ✅ |
| `/problems` | ফিল্টারসহ problem list | Public |
| `/problems/[id]` | problem solve + instant verdict | ✅ |
| `/contests` | contest list (upcoming / live / past) | Public |
| `/contests/[id]` | live timer, problem panel, leaderboard | ✅ |
| `/leaderboard` | global ও category leaderboard | Public |
| `/profile/[username]` | public profile | Public |
| `/admin` | admin dashboard | ADMIN |
| `/admin/problems`, `/admin/problems/new`, `/admin/problems/[id]/edit` | problem CRUD | ADMIN / PROBLEM_SETTER |
| `/admin/contests`, `/admin/contests/new`, `/admin/contests/[id]/edit` | contest CRUD | ADMIN |

## 🏆 Rating System

**Practice submissions:** Category sub-rating Elo formula — CORRECT: min +5 gain,
WRONG: −10 penalty। Overall rating অপরিবর্তিত থাকে।

**Contest rating (Codeforces-inspired):**
- Score = difficultyRating + time bonus (≤ +200) − wrong penalty (×50 per attempt)
- seed = expected rank from pre-contest Elo
- delta = (seed − actual rank) × 400 / N, clamped ±300
- rating < 1000 হলে delta × 1.5 (beginner boost)

**৫টি Category** (`enums/Category.java`):

| Enum | বাংলা নাম |
|------|-----------|
| `MATHEMATICAL_LOGIC` | গাণিতিক যুক্তি ও ধারা |
| `GEOMETRIC_ANALYSIS` | জ্যামিতিক বিশ্লেষণ ও অনুসিদ্ধান্ত |
| `ALGORITHMIC_THINKING` | অ্যালগরিদমিক চিন্তাধারা |
| `DATA_INTERPRETATION` | উপাত্ত বিশ্লেষণ |
| `MENTAL_ABILITY` | মানসিক দক্ষতা |

**৫টি Difficulty** (`enums/Difficulty.java`):

| Enum | বাংলা নাম | Rating floor |
|------|-----------|--------------|
| `BEGINNER` | শিক্ষানবিশ | 800 |
| `EASY` | সহজ | 1000 |
| `MEDIUM` | মাঝারি | 1300 |
| `HARD` | কঠিন | 1600 |
| `EXPERT` | দক্ষ | 1900 |

**৩টি Role:** `ADMIN`, `PROBLEM_SETTER`, `STUDENT`
(Spring Security authority = `"ROLE_" + name()`)

## 🔐 এনভায়রনমেন্ট ভেরিয়েবল

### Backend (`backend/.env`)

| ভেরিয়েবল | বর্ণনা | ডিফল্ট |
|-----------|--------|--------|
| `SPRING_PROFILES_ACTIVE` | অ্যাকটিভ প্রোফাইল (`dev` / `prod`) | `dev` |
| `SERVER_PORT` | পোর্ট | `8080` |
| `DB_URL` | PostgreSQL JDBC URL | `jdbc:postgresql://localhost:5432/onushiddhanto` |
| `DB_USERNAME` | ডেটাবেজ ইউজার | `onushiddhanto` |
| `DB_PASSWORD` | ডেটাবেজ পাসওয়ার্ড | — |
| `JWT_SECRET` | Base64 signing secret (≥256 bit) | dev-এ fallback আছে, prod-এ **বাধ্যতামূলক** |
| `JWT_EXPIRATION_MS` | Access token মেয়াদ | `900000` (15 min) |
| `JWT_REFRESH_EXPIRATION_MS` | Refresh token মেয়াদ | `604800000` (7 days) |
| `CORS_ALLOWED_ORIGINS` | Frontend origins (কমা-বিভক্ত) | `http://localhost:3000` |
| `RATE_LIMIT_ENABLED` | Rate limit চালু/বন্ধ | `true` |
| `POSTGRES_DB` / `POSTGRES_USER` / `POSTGRES_PASSWORD` | docker-compose-এর DB init | `onushiddhanto` |

### Frontend (`frontend/.env.local`)

| ভেরিয়েবল | বর্ণনা | ডিফল্ট |
|-----------|--------|--------|
| `NEXT_PUBLIC_API_URL` | Backend API base URL (`/api` সহ) | `http://localhost:8080/api` |
| `NEXT_PUBLIC_APP_NAME` | অ্যাপের প্রদর্শিত নাম | `অনুসিদ্ধান্ত` |

> `.env` ও `.env.local` **কখনোই** কমিট করবেন না — `.gitignore`-এ ইতিমধ্যে যুক্ত আছে।
> শুধু `.env.example` / `.env.local.example` কমিট হয়।

## ☁️ ডিপ্লয়মেন্ট

### Backend → Render.com

রুটে `render.yaml` (Blueprint) আছে, যা `backend/Dockerfile` ব্যবহার করে multi-stage build করে।

1. Render Dashboard → **New → Blueprint** → এই রিপো সিলেক্ট করুন।
2. `sync: false` চিহ্নিত env var-গুলো ম্যানুয়ালি সেট করুন:
   - `DB_URL` — **JDBC ফরম্যাটে**, Neon-এর psql URL নয়
     - Neon দেয়: `postgresql://user:pass@host/db?sslmode=require`
     - রূপান্তর করুন: `jdbc:postgresql://host/db?sslmode=require`
   - `DB_USERNAME`, `DB_PASSWORD`
   - `JWT_SECRET` — `openssl rand -base64 64`
3. `CORS_ALLOWED_ORIGINS` সেট করুন আপনার Vercel URL-এ।
4. Render ডিফল্ট ব্রাঞ্চে push হলেই auto-deploy করে।

> ⚠️ **জানা সমস্যা:** `render.yaml`-এ `healthCheckPath: /actuator/health` দেওয়া আছে এবং
> `application.properties`-এ actuator endpoint expose করা আছে, কিন্তু
> `spring-boot-starter-actuator` dependency `pom.xml`-এ **নেই**। ফলে health check ফেল করবে।
> সমাধান: pom.xml-এ actuator starter যোগ করুন, অথবা `healthCheckPath` বাদ দিন।

### Frontend → Vercel

1. Vercel Dashboard → **Add New → Project** → এই রিপো ইমপোর্ট করুন।
2. **Root Directory** সেট করুন `frontend`।
3. Environment Variables যোগ করুন:
   - `NEXT_PUBLIC_API_URL` = `https://<your-render-app>.onrender.com/api`
   - `NEXT_PUBLIC_APP_NAME` = `অনুসিদ্ধান্ত`
4. Deploy। `frontend/vercel.json`-এ build/install command ইতিমধ্যে ঠিক করা আছে।

> Render-এর free tier ১৫ মিনিট নিষ্ক্রিয় থাকলে ঘুমিয়ে যায় — প্রথম request-এ
> ৩০–৬০ সেকেন্ড cold start লাগতে পারে।

### Production চেকলিস্ট

- [ ] `SPRING_PROFILES_ACTIVE=prod`
- [ ] শক্তিশালী, র‍্যান্ডম `JWT_SECRET` (dev fallback ব্যবহার করবেন না)
- [ ] `CORS_ALLOWED_ORIGINS`-এ শুধু আসল frontend domain
- [ ] Schema স্থিতিশীল হলে `spring.jpa.hibernate.ddl-auto=validate` করুন
- [ ] HTTPS বাধ্যতামূলক (Render/Vercel ডিফল্টেই দেয়)

## 🧪 টেস্টিং

```bash
cd backend
./mvnw test                     # Windows: mvnw.cmd test
```

```bash
cd frontend
npm run lint
npm run build                   # type-check + production build
```

## 🤝 কন্ট্রিবিউশন

1. রিপো fork করুন
2. ফিচার ব্রাঞ্চ তৈরি করুন — `git checkout -b feature/my-feature`
3. কমিট করুন — [Conventional Commits](https://www.conventionalcommits.org/) ফরম্যাটে
   (`feat:`, `fix:`, `docs:`, `refactor:`, `chore:`)
4. Push করে Pull Request খুলুন

## 📝 লাইসেন্স

একাডেমিক প্রজেক্ট — লাইসেন্স পরবর্তীতে নির্ধারিত হবে।

---

**ডেভেলপার:** [Rashed Raihan Shuvo](https://github.com/RashedRaihanShuvo)
