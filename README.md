# onushiddhanto (অনুসিদ্ধান্ত)

> "কোডিং ও ভাষার বাধা ছাড়াই বাংলাদেশের স্কুল-কলেজের শিক্ষার্থীদের জন্য প্রথম লজিক্যাল প্রবলেম সলভিং প্ল্যাটফর্ম।"

## 📖 প্রজেক্ট পরিচিতি

**onushiddhanto** হলো বাংলাদেশের ষষ্ঠ থেকে দ্বাদশ শ্রেণির শিক্ষার্থীদের জন্য একটি বাংলা ভাষার
লজিক্যাল প্রবলেম সলভিং প্ল্যাটফর্ম। এখানে শিক্ষার্থীরা **কোনো কোডিং ছাড়াই** গণিত, যুক্তি এবং
অ্যালগরিদমিক চিন্তার সমস্যা নিজেদের একাডেমিক লেভেল ও কারিকুলাম অনুযায়ী সমাধান করতে পারবে।

## 🛠️ টেক স্ট্যাক

| স্তর | প্রযুক্তি |
|------|-----------|
| Backend | Java 21, Spring Boot 3.4.1 |
| Database | PostgreSQL 16 |
| Security | Spring Security 6 + JWT (jjwt 0.12.x) + BCrypt (strength 12) |
| Rate limiting | Bucket4j 8.10.x |
| Caching | Caffeine (in-process, 8 named caches) |
| Mapping / Boilerplate | MapStruct, Lombok |
| Build | Maven (wrapper সহ) |
| Deployment | Docker, Cloud DB: Neon / Supabase |

## ✅ ইমপ্লিমেন্টেড ফিচার

| Phase | মডিউল | স্ট্যাটাস |
|-------|--------|-----------|
| 1 | JWT Auth (Register / Login / Refresh / Logout), Rate Limiting, Account Lock | ✅ সম্পন্ন |
| 2 | Problem Management (MCQ + Short Answer), Recommendation Engine | ✅ সম্পন্ন |
| 3 | Submission System, Elo-style Category Rating, Contest Rating Engine | ✅ সম্পন্ন |
| 4 | Live Contest System, Real-time Leaderboard, ContestScheduler | ✅ সম্পন্ন |
| 5 | Student Dashboard, Profile Module, Global Leaderboard | ✅ সম্পন্ন |

## 📂 ফোল্ডার স্ট্রাকচার

```
src/main/java/com/onushiddhanto/
├── OnushiddhantoApplication.java
├── config/        # SecurityConfig, CacheConfig, JwtProperties, CorsConfig, RateLimitFilter
├── controller/    # Auth, Problem, Submission, Contest, Profile, Dashboard, Leaderboard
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
├── enums/         # Role, Category, Difficulty, ProblemType, ProblemStatus, ContestStatus, Verdict
├── exception/     # Custom exceptions + GlobalExceptionHandler
├── scheduler/     # ContestScheduler (SCHEDULED→LIVE→ENDED transitions)
├── security/      # JwtService, JwtAuthenticationFilter, CustomUserDetailsService
├── specification/ # ProblemSpecification (dynamic filtering)
└── util/          # RatingUtil
```

## ✅ প্রয়োজনীয়তা

- **Java 21** (JDK)
- **Docker** ও **Docker Compose** (লোকাল PostgreSQL এবং অ্যাপ চালানোর সহজ উপায়)
- অথবা লোকালি ইনস্টল করা **PostgreSQL 16**

## 🚀 লোকাল সেটআপ

### ১. রিপোজিটরি ক্লোন ও এনভায়রনমেন্ট ফাইল তৈরি

```bash
cp .env.example .env       # Windows: copy .env.example .env
```

`.env` ফাইলে অন্তত `JWT_SECRET` এবং ডেটাবেজ পাসওয়ার্ড সেট করুন:

```bash
openssl rand -base64 48    # শক্তিশালী JWT secret তৈরি
```

### ২ক. পুরোটা Docker দিয়ে (সবচেয়ে সহজ)

```bash
docker-compose up --build
```

### ২খ. শুধু DB Docker-এ, অ্যাপ লোকালি

```bash
docker-compose up -d postgres
./mvnw spring-boot:run          # Windows: mvnw.cmd spring-boot:run
```

### ৩. বিল্ড (jar তৈরি)

```bash
./mvnw clean package            # Windows: mvnw.cmd clean package
```

## 🔌 API এন্ডপয়েন্ট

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

সুরক্ষিত endpoint-এ কল করার সময়: `Authorization: Bearer <accessToken>`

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

`GET /api/dashboard` একটি call-এ দেয়: overall rating, global rank, category ratings, total solved (category breakdown), current streak, last 10 submissions, upcoming contests, 5 recommended problems, 6-month rating history।

---

### Problems — `/api/problems`

| Method | Path | বর্ণনা | Auth |
|--------|------|--------|------|
| GET | `/` | সব problem (filter: category, difficulty, type) | Public |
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

## 🏆 Rating System

**Practice submissions:** Category sub-rating Elo formula — CORRECT: min +5 gain, WRONG: −10 penalty। Overall rating অপরিবর্তিত।

**Contest rating (Codeforces-inspired):**
- Score = difficultyRating + time bonus (≤+200) − wrong penalty (×50 per attempt)
- seed = expected rank from pre-contest Elo
- delta = (seed − actual rank) × 400 / N, clamped ±300
- rating < 1000 হলে delta × 1.5 (beginner boost)

**5টি Category:** গাণিতিক যুক্তি, জ্যামিতিক বিশ্লেষণ, অ্যালগরিদমিক চিন্তাধারা, উপাত্ত বিশ্লেষণ, মানসিক দক্ষতা

**5টি Difficulty:** Beginner (800), Easy (1000), Medium (1300), Hard (1600), Expert (1900)

---

## 🔐 এনভায়রনমেন্ট ভেরিয়েবল

| ভেরিয়েবল | বর্ণনা | ডিফল্ট |
|-----------|--------|--------|
| `SPRING_PROFILES_ACTIVE` | অ্যাকটিভ প্রোফাইল | `dev` |
| `SERVER_PORT` | পোর্ট | `8080` |
| `DB_URL` | PostgreSQL JDBC URL | `jdbc:postgresql://localhost:5432/onushiddhanto` |
| `DB_USERNAME` | ডেটাবেজ ইউজার | `onushiddhanto` |
| `DB_PASSWORD` | ডেটাবেজ পাসওয়ার্ড | — |
| `JWT_SECRET` | Base64 signing secret (≥256 bit) | — |
| `JWT_EXPIRATION_MS` | Access token মেয়াদ | `900000` (15 min) |
| `JWT_REFRESH_EXPIRATION_MS` | Refresh token মেয়াদ | `604800000` (7 days) |
| `CORS_ALLOWED_ORIGINS` | Frontend origins | `http://localhost:3000` |
| `RATE_LIMIT_ENABLED` | Rate limit চালু/বন্ধ | `true` |

## ☁️ ডিপ্লয়মেন্ট নোট

- **অ্যাপ:** `Dockerfile` দিয়ে Render.com / Koyeb ফ্রি টিয়ারে deploy করুন।
- **ডেটাবেজ:** Production-এ **Neon.tech** বা **Supabase** ফ্রি PostgreSQL।
- **Production:** `SPRING_PROFILES_ACTIVE=prod`, শক্তিশালী `JWT_SECRET`, এবং HTTPS।

## 📝 লাইসেন্স

প্রোপোজাল পর্যায়ের প্রজেক্ট — লাইসেন্স পরবর্তীতে নির্ধারিত হবে।
