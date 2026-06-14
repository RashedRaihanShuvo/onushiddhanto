# onushiddhanto (অনুসিদ্ধান্ত)

> "কোডিং ও ভাষার বাধা ছাড়াই বাংলাদেশের স্কুল-কলেজের শিক্ষার্থীদের জন্য প্রথম লজিক্যাল প্রবলেম সলভিং প্ল্যাটফর্ম।"

## 📖 প্রজেক্ট পরিচিতি

**onushiddhanto** হলো বাংলাদেশের ষষ্ঠ থেকে দ্বাদশ শ্রেণির শিক্ষার্থীদের জন্য একটি বাংলা ভাষার
লজিক্যাল প্রবলেম সলভিং প্ল্যাটফর্ম। এখানে শিক্ষার্থীরা **কোনো কোডিং ছাড়াই** গণিত, যুক্তি এবং
অ্যালগরিদমিক চিন্তার সমস্যা নিজেদের একাডেমিক লেভেল ও কারিকুলাম অনুযায়ী সমাধান করতে পারবে।

মূল ফিচার: অনবোর্ডিং অ্যাসেসমেন্ট, ডাইনামিক রেটিং (ওভারঅল ও ক্যাটাগরি-ভিত্তিক), স্মার্ট প্রবলেম
রিকমেন্ডেশন, এবং নিয়মিত লাইভ কনটেস্ট।

> এই রিপোজিটরিতে বর্তমানে **ব্যাকএন্ড স্ক্যাফোল্ড + কাজ করা JWT অথেন্টিকেশন** আছে। প্রবলেম,
> সাবমিশন, কনটেস্ট, রেটিং ইত্যাদি মডিউল পরবর্তী ধাপে যুক্ত হবে।

## 🛠️ টেক স্ট্যাক

| স্তর | প্রযুক্তি |
|------|-----------|
| Backend | Java 21, Spring Boot 3.4.x |
| Database | PostgreSQL 16 |
| Security | Spring Security + JWT (jjwt 0.12.x) + BCrypt |
| Rate limiting | Bucket4j |
| Mapping / Boilerplate | MapStruct, Lombok |
| Build | Maven (wrapper সহ) |
| Deployment | Docker (Render / Koyeb), Cloud DB: Neon / Supabase |

## 📂 ফোল্ডার স্ট্রাকচার

```
src/main/java/com/onushiddhanto/
├── OnushiddhantoApplication.java   # এন্ট্রি পয়েন্ট
├── config/        # SecurityConfig, JwtProperties, CorsConfig, RateLimit
├── controller/    # REST কন্ট্রোলার (AuthController)
├── service/       # বিজনেস লজিক (interface + impl/)
├── repository/    # JPA রিপোজিটরি
├── entity/        # ডেটাবেজ এনটিটি (BaseEntity, User)
├── dto/
│   ├── request/   # RegisterRequest, LoginRequest
│   └── response/  # AuthResponse, ApiErrorResponse
├── enums/         # Role, Category, Difficulty
├── exception/     # কাস্টম exception + GlobalExceptionHandler
├── security/      # JwtService, JwtAuthenticationFilter, UserDetailsService
└── util/          # হেল্পার ইউটিলিটি
```

## ✅ প্রয়োজনীয়তা

- **Java 21** (JDK)
- **Docker** ও **Docker Compose** (লোকাল PostgreSQL এবং অ্যাপ চালানোর সহজ উপায়)
- অথবা লোকালি ইনস্টল করা **PostgreSQL 16** (Docker ব্যবহার না করলে)

> Maven আলাদাভাবে ইনস্টল করার দরকার নেই — প্রজেক্টে Maven wrapper (`./mvnw`) দেওয়া আছে।

## 🚀 লোকাল সেটআপ

### ১. রিপোজিটরি ক্লোন ও এনভায়রনমেন্ট ফাইল তৈরি

```bash
# .env তৈরি করুন
cp .env.example .env       # Windows PowerShell: copy .env.example .env
```

`.env` ফাইল খুলে অন্তত `JWT_SECRET` এবং ডেটাবেজ পাসওয়ার্ড সেট করুন।
একটি শক্তিশালী JWT secret তৈরি করতে:

```bash
openssl rand -base64 48
```

### ২ক. পুরোটা Docker দিয়ে চালানো (সবচেয়ে সহজ)

```bash
docker-compose up --build
```

এতে PostgreSQL এবং Spring Boot অ্যাপ — দুটোই উঠে যাবে। অ্যাপ পাওয়া যাবে
`http://localhost:8080` এ।

### ২খ. শুধু DB Docker-এ, অ্যাপ লোকালি

```bash
# শুধু ডেটাবেজ চালু করুন
docker-compose up -d postgres

# অ্যাপ চালান (Linux/macOS)
./mvnw spring-boot:run

# অ্যাপ চালান (Windows)
mvnw.cmd spring-boot:run
```

### ৩. বিল্ড (jar তৈরি)

```bash
./mvnw clean package          # Windows: mvnw.cmd clean package
```

## 🔌 API এন্ডপয়েন্ট

বেস পাথ: `/api/auth`

### রেজিস্ট্রেশন

```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"name":"রাকিব","email":"rakib@example.com","password":"secret123"}'
```

### লগইন

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"rakib@example.com","password":"secret123"}'
```

দুটোই সফল হলে একটি JWT টোকেন রিটার্ন করবে। সুরক্ষিত এন্ডপয়েন্টে কল করার সময়
হেডারে দিন:

```
Authorization: Bearer <token>
```

## 🔐 এনভায়রনমেন্ট ভেরিয়েবল

| ভেরিয়েবল | বর্ণনা | ডিফল্ট |
|-----------|--------|--------|
| `SPRING_PROFILES_ACTIVE` | অ্যাকটিভ প্রোফাইল (`dev`/`prod`) | `dev` |
| `SERVER_PORT` | অ্যাপের পোর্ট | `8080` |
| `DB_URL` | PostgreSQL JDBC URL | `jdbc:postgresql://localhost:5432/onushiddhanto` |
| `DB_USERNAME` | ডেটাবেজ ইউজার | `onushiddhanto` |
| `DB_PASSWORD` | ডেটাবেজ পাসওয়ার্ড | — |
| `JWT_SECRET` | Base64 এনকোডেড signing secret (≥256 bit) | — |
| `JWT_EXPIRATION_MS` | টোকেনের মেয়াদ (মিলিসেকেন্ড) | `86400000` |
| `CORS_ALLOWED_ORIGINS` | অনুমোদিত ফ্রন্টএন্ড অরিজিন (কমা দিয়ে) | `http://localhost:3000` |
| `RATE_LIMIT_ENABLED` | রেট লিমিট চালু/বন্ধ | `true` |
| `RATE_LIMIT_CAPACITY` | বাকেটের সর্বোচ্চ রিকোয়েস্ট | `1` |
| `RATE_LIMIT_REFILL_SECONDS` | বাকেট রিফিল হওয়ার সময় (সেকেন্ড) | `5` |

## ☁️ ডিপ্লয়মেন্ট নোট

- **অ্যাপ:** `Dockerfile` দিয়ে যেকোনো কন্টেইনার হোস্টে (Render.com / Koyeb ফ্রি টিয়ার) ডিপ্লয়
  করা যাবে। প্রয়োজনীয় env ভেরিয়েবলগুলো হোস্টিং ড্যাশবোর্ডে সেট করুন।
- **ডেটাবেজ:** প্রোডাকশনে **Neon.tech** বা **Supabase** এর ফ্রি PostgreSQL ব্যবহার করুন —
  শুধু `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` আপডেট করুন।
- **প্রোডাকশন:** `SPRING_PROFILES_ACTIVE=prod` সেট করুন এবং `JWT_SECRET` অবশ্যই একটি শক্তিশালী
  গোপন মান দিন। HTTPS/DDoS সুরক্ষার জন্য ডোমেইন **Cloudflare** এর সাথে কানেক্ট করার পরিকল্পনা।

## 📝 লাইসেন্স

প্রোপোজাল পর্যায়ের প্রজেক্ট — লাইসেন্স পরবর্তীতে নির্ধারিত হবে।
