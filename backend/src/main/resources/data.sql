-- =============================================================
--  onushiddhanto — Initial Seed Data
--  Password for ALL seed accounts: Admin@123
--  BCrypt hash (strength 10) — regenerate with:
--    new BCryptPasswordEncoder(10).encode("Admin@123")
--  Hash used here: $2b$10$WzoR6R.G4lCQfNXnXzQBEOyUwNUB7gV2/8RqMkj6FecJRk44QqXzW
-- =============================================================

-- ── USERS ────────────────────────────────────────────────────

INSERT INTO users (id, name, email, password_hash, role, username, failed_login_attempts, overall_rating, enabled, created_at, updated_at)
VALUES
    ('00000000-0000-0000-0000-000000000001',
     'প্ল্যাটফর্ম এডমিন',
     'admin@onushiddhanto.com',
     '$2b$10$WzoR6R.G4lCQfNXnXzQBEOyUwNUB7gV2/8RqMkj6FecJRk44QqXzW',
     'ADMIN', 'admin', 0, 1200, TRUE, NOW(), NOW()),

    ('00000000-0000-0000-0000-000000000002',
     'প্রশ্ন প্রণেতা',
     'setter@onushiddhanto.com',
     '$2b$10$WzoR6R.G4lCQfNXnXzQBEOyUwNUB7gV2/8RqMkj6FecJRk44QqXzW',
     'PROBLEM_SETTER', 'setter', 0, 1200, TRUE, NOW(), NOW())

ON CONFLICT (id) DO NOTHING;

-- =============================================================
--  PROBLEMS & OPTIONS
--  15 Bengali MCQ problems — 3 per category
--  Difficulty ratings: EASY≈1000, MEDIUM≈1300, HARD≈1600
-- =============================================================

-- ─────────────────────────────────────────────────────────────
--  CATEGORY: MATHEMATICAL_LOGIC (গাণিতিক যুক্তি ও ধারা)
-- ─────────────────────────────────────────────────────────────

-- Problem ML-1 (EASY, 1000)
INSERT INTO problems (id, title_bangla, question_bangla, explanation_bangla,
                      category, difficulty, problem_type, difficulty_rating,
                      correct_answer, status, created_by_id, active, created_at, updated_at)
VALUES ('10000000-0000-0000-0000-000000000001',
        'ধারার পরবর্তী সংখ্যা',
        '২, ৪, ৮, ১৬, __ — পরবর্তী সংখ্যাটি কত?',
        'প্রতিটি সংখ্যা আগেরটির দ্বিগুণ। সুতরাং ১৬ × ২ = ৩২।',
        'MATHEMATICAL_LOGIC', 'EASY', 'MCQ', 1000,
        'B', 'PUBLISHED', '00000000-0000-0000-0000-000000000002', TRUE, NOW(), NOW())
ON CONFLICT (id) DO NOTHING;

INSERT INTO problem_options (id, problem_id, option_key, option_text_bangla, is_correct, created_at, updated_at)
VALUES
    ('10000000-0000-0000-0000-000000000011', '10000000-0000-0000-0000-000000000001', 'A', '২৪', FALSE, NOW(), NOW()),
    ('10000000-0000-0000-0000-000000000012', '10000000-0000-0000-0000-000000000001', 'B', '৩২', TRUE,  NOW(), NOW()),
    ('10000000-0000-0000-0000-000000000013', '10000000-0000-0000-0000-000000000001', 'C', '৪০', FALSE, NOW(), NOW()),
    ('10000000-0000-0000-0000-000000000014', '10000000-0000-0000-0000-000000000001', 'D', '৬৪', FALSE, NOW(), NOW())
ON CONFLICT (id) DO NOTHING;

-- Problem ML-2 (MEDIUM, 1300)
INSERT INTO problems (id, title_bangla, question_bangla, explanation_bangla,
                      category, difficulty, problem_type, difficulty_rating,
                      correct_answer, status, created_by_id, active, created_at, updated_at)
VALUES ('10000000-0000-0000-0000-000000000002',
        'ফিবোনাচি ধারা',
        '১, ১, ২, ৩, ৫, ৮, ১৩, __ — পরবর্তী সংখ্যাটি কত?',
        'ফিবোনাচি ধারায় প্রতিটি সংখ্যা তার আগের দুটি সংখ্যার যোগফল। ৮ + ১৩ = ২১।',
        'MATHEMATICAL_LOGIC', 'MEDIUM', 'MCQ', 1300,
        'C', 'PUBLISHED', '00000000-0000-0000-0000-000000000002', TRUE, NOW(), NOW())
ON CONFLICT (id) DO NOTHING;

INSERT INTO problem_options (id, problem_id, option_key, option_text_bangla, is_correct, created_at, updated_at)
VALUES
    ('10000000-0000-0000-0000-000000000021', '10000000-0000-0000-0000-000000000002', 'A', '১৮', FALSE, NOW(), NOW()),
    ('10000000-0000-0000-0000-000000000022', '10000000-0000-0000-0000-000000000002', 'B', '২০', FALSE, NOW(), NOW()),
    ('10000000-0000-0000-0000-000000000023', '10000000-0000-0000-0000-000000000002', 'C', '২১', TRUE,  NOW(), NOW()),
    ('10000000-0000-0000-0000-000000000024', '10000000-0000-0000-0000-000000000002', 'D', '২৬', FALSE, NOW(), NOW())
ON CONFLICT (id) DO NOTHING;

-- Problem ML-3 (HARD, 1600)
INSERT INTO problems (id, title_bangla, question_bangla, explanation_bangla,
                      category, difficulty, problem_type, difficulty_rating,
                      correct_answer, status, created_by_id, active, created_at, updated_at)
VALUES ('10000000-0000-0000-0000-000000000003',
        'বীজগাণিতিক ধারার যোগফল',
        '১ + ২ + ৩ + … + ১০০ = ?',
        'গাউসের সূত্র: n(n+1)/2 = 100 × 101 / 2 = ৫০৫০।',
        'MATHEMATICAL_LOGIC', 'HARD', 'MCQ', 1600,
        'D', 'PUBLISHED', '00000000-0000-0000-0000-000000000002', TRUE, NOW(), NOW())
ON CONFLICT (id) DO NOTHING;

INSERT INTO problem_options (id, problem_id, option_key, option_text_bangla, is_correct, created_at, updated_at)
VALUES
    ('10000000-0000-0000-0000-000000000031', '10000000-0000-0000-0000-000000000003', 'A', '৪৯৫০', FALSE, NOW(), NOW()),
    ('10000000-0000-0000-0000-000000000032', '10000000-0000-0000-0000-000000000003', 'B', '৫১০০', FALSE, NOW(), NOW()),
    ('10000000-0000-0000-0000-000000000033', '10000000-0000-0000-0000-000000000003', 'C', '৫০০০', FALSE, NOW(), NOW()),
    ('10000000-0000-0000-0000-000000000034', '10000000-0000-0000-0000-000000000003', 'D', '৫০৫০', TRUE,  NOW(), NOW())
ON CONFLICT (id) DO NOTHING;

-- ─────────────────────────────────────────────────────────────
--  CATEGORY: GEOMETRIC_ANALYSIS (জ্যামিতিক বিশ্লেষণ ও অনুসিদ্ধান্ত)
-- ─────────────────────────────────────────────────────────────

-- Problem GA-1 (EASY, 1000)
INSERT INTO problems (id, title_bangla, question_bangla, explanation_bangla,
                      category, difficulty, problem_type, difficulty_rating,
                      correct_answer, status, created_by_id, active, created_at, updated_at)
VALUES ('20000000-0000-0000-0000-000000000001',
        'ত্রিভুজের কোণের যোগফল',
        'একটি ত্রিভুজের তিনটি কোণের যোগফল কত ডিগ্রি?',
        'যেকোনো ত্রিভুজের অন্তঃকোণগুলির যোগফল সর্বদা ১৮০°।',
        'GEOMETRIC_ANALYSIS', 'EASY', 'MCQ', 1000,
        'B', 'PUBLISHED', '00000000-0000-0000-0000-000000000002', TRUE, NOW(), NOW())
ON CONFLICT (id) DO NOTHING;

INSERT INTO problem_options (id, problem_id, option_key, option_text_bangla, is_correct, created_at, updated_at)
VALUES
    ('20000000-0000-0000-0000-000000000011', '20000000-0000-0000-0000-000000000001', 'A', '৯০°',  FALSE, NOW(), NOW()),
    ('20000000-0000-0000-0000-000000000012', '20000000-0000-0000-0000-000000000001', 'B', '১৮০°', TRUE,  NOW(), NOW()),
    ('20000000-0000-0000-0000-000000000013', '20000000-0000-0000-0000-000000000001', 'C', '২৭০°', FALSE, NOW(), NOW()),
    ('20000000-0000-0000-0000-000000000014', '20000000-0000-0000-0000-000000000001', 'D', '৩৬০°', FALSE, NOW(), NOW())
ON CONFLICT (id) DO NOTHING;

-- Problem GA-2 (MEDIUM, 1300)
INSERT INTO problems (id, title_bangla, question_bangla, explanation_bangla,
                      category, difficulty, problem_type, difficulty_rating,
                      correct_answer, status, created_by_id, active, created_at, updated_at)
VALUES ('20000000-0000-0000-0000-000000000002',
        'বৃত্তের ক্ষেত্রফল',
        'একটি বৃত্তের ব্যাসার্ধ ৭ সেমি হলে তার ক্ষেত্রফল কত? (π = ২২/৭)',
        'ক্ষেত্রফল = πr² = (22/7) × 7² = (22/7) × 49 = 22 × 7 = ১৫৪ বর্গ সেমি।',
        'GEOMETRIC_ANALYSIS', 'MEDIUM', 'MCQ', 1300,
        'A', 'PUBLISHED', '00000000-0000-0000-0000-000000000002', TRUE, NOW(), NOW())
ON CONFLICT (id) DO NOTHING;

INSERT INTO problem_options (id, problem_id, option_key, option_text_bangla, is_correct, created_at, updated_at)
VALUES
    ('20000000-0000-0000-0000-000000000021', '20000000-0000-0000-0000-000000000002', 'A', '১৫৪ বর্গ সেমি', TRUE,  NOW(), NOW()),
    ('20000000-0000-0000-0000-000000000022', '20000000-0000-0000-0000-000000000002', 'B', '১৪৪ বর্গ সেমি', FALSE, NOW(), NOW()),
    ('20000000-0000-0000-0000-000000000023', '20000000-0000-0000-0000-000000000002', 'C', '১৩২ বর্গ সেমি', FALSE, NOW(), NOW()),
    ('20000000-0000-0000-0000-000000000024', '20000000-0000-0000-0000-000000000002', 'D', '১৭৬ বর্গ সেমি', FALSE, NOW(), NOW())
ON CONFLICT (id) DO NOTHING;

-- Problem GA-3 (HARD, 1600)
INSERT INTO problems (id, title_bangla, question_bangla, explanation_bangla,
                      category, difficulty, problem_type, difficulty_rating,
                      correct_answer, status, created_by_id, active, created_at, updated_at)
VALUES ('20000000-0000-0000-0000-000000000003',
        'পিথাগোরাসের উপপাদ্য',
        'একটি সমকোণী ত্রিভুজের দুটি সমকোণ-সংলগ্ন বাহু যথাক্রমে ৬ সেমি ও ৮ সেমি। অতিভুজের দৈর্ঘ্য কত?',
        'পিথাগোরাসের সূত্র: c² = a² + b² = 36 + 64 = 100, তাই c = ১০ সেমি।',
        'GEOMETRIC_ANALYSIS', 'HARD', 'MCQ', 1600,
        'C', 'PUBLISHED', '00000000-0000-0000-0000-000000000002', TRUE, NOW(), NOW())
ON CONFLICT (id) DO NOTHING;

INSERT INTO problem_options (id, problem_id, option_key, option_text_bangla, is_correct, created_at, updated_at)
VALUES
    ('20000000-0000-0000-0000-000000000031', '20000000-0000-0000-0000-000000000003', 'A', '৭ সেমি',  FALSE, NOW(), NOW()),
    ('20000000-0000-0000-0000-000000000032', '20000000-0000-0000-0000-000000000003', 'B', '১২ সেমি', FALSE, NOW(), NOW()),
    ('20000000-0000-0000-0000-000000000033', '20000000-0000-0000-0000-000000000003', 'C', '১০ সেমি', TRUE,  NOW(), NOW()),
    ('20000000-0000-0000-0000-000000000034', '20000000-0000-0000-0000-000000000003', 'D', '১৪ সেমি', FALSE, NOW(), NOW())
ON CONFLICT (id) DO NOTHING;

-- ─────────────────────────────────────────────────────────────
--  CATEGORY: ALGORITHMIC_THINKING (অ্যালগরিদমিক চিন্তাধারা)
-- ─────────────────────────────────────────────────────────────

-- Problem AT-1 (EASY, 1000)
INSERT INTO problems (id, title_bangla, question_bangla, explanation_bangla,
                      category, difficulty, problem_type, difficulty_rating,
                      correct_answer, status, created_by_id, active, created_at, updated_at)
VALUES ('30000000-0000-0000-0000-000000000001',
        'লুপ গণনা',
        'নিচের লুপটি কতবার চলবে?
for i = 1 to 5:
    print(i)',
        'লুপটি i = 1, 2, 3, 4, 5 — মোট ৫ বার চলবে।',
        'ALGORITHMIC_THINKING', 'EASY', 'MCQ', 1000,
        'A', 'PUBLISHED', '00000000-0000-0000-0000-000000000002', TRUE, NOW(), NOW())
ON CONFLICT (id) DO NOTHING;

INSERT INTO problem_options (id, problem_id, option_key, option_text_bangla, is_correct, created_at, updated_at)
VALUES
    ('30000000-0000-0000-0000-000000000011', '30000000-0000-0000-0000-000000000001', 'A', '৫ বার', TRUE,  NOW(), NOW()),
    ('30000000-0000-0000-0000-000000000012', '30000000-0000-0000-0000-000000000001', 'B', '৪ বার', FALSE, NOW(), NOW()),
    ('30000000-0000-0000-0000-000000000013', '30000000-0000-0000-0000-000000000001', 'C', '৬ বার', FALSE, NOW(), NOW()),
    ('30000000-0000-0000-0000-000000000014', '30000000-0000-0000-0000-000000000001', 'D', '১ বার', FALSE, NOW(), NOW())
ON CONFLICT (id) DO NOTHING;

-- Problem AT-2 (MEDIUM, 1300)
INSERT INTO problems (id, title_bangla, question_bangla, explanation_bangla,
                      category, difficulty, problem_type, difficulty_rating,
                      correct_answer, status, created_by_id, active, created_at, updated_at)
VALUES ('30000000-0000-0000-0000-000000000002',
        'প্যাটার্ন অনুসন্ধান',
        '৩×৩ গ্রিডে ১ থেকে ৯ পর্যন্ত সংখ্যা এমনভাবে সাজানো যে প্রতিটি সারি, কলাম ও কর্ণের যোগফল সমান। এই যোগফল কত?',
        'যাদু বর্গে: মোট = 1+2+…+9 = 45; ৩টি সারি আছে, তাই প্রতিটি সারির যোগফল = 45 ÷ 3 = ১৫।',
        'ALGORITHMIC_THINKING', 'MEDIUM', 'MCQ', 1300,
        'B', 'PUBLISHED', '00000000-0000-0000-0000-000000000002', TRUE, NOW(), NOW())
ON CONFLICT (id) DO NOTHING;

INSERT INTO problem_options (id, problem_id, option_key, option_text_bangla, is_correct, created_at, updated_at)
VALUES
    ('30000000-0000-0000-0000-000000000021', '30000000-0000-0000-0000-000000000002', 'A', '১২', FALSE, NOW(), NOW()),
    ('30000000-0000-0000-0000-000000000022', '30000000-0000-0000-0000-000000000002', 'B', '১৫', TRUE,  NOW(), NOW()),
    ('30000000-0000-0000-0000-000000000023', '30000000-0000-0000-0000-000000000002', 'C', '১৮', FALSE, NOW(), NOW()),
    ('30000000-0000-0000-0000-000000000024', '30000000-0000-0000-0000-000000000002', 'D', '২০', FALSE, NOW(), NOW())
ON CONFLICT (id) DO NOTHING;

-- Problem AT-3 (HARD, 1600)
INSERT INTO problems (id, title_bangla, question_bangla, explanation_bangla,
                      category, difficulty, problem_type, difficulty_rating,
                      correct_answer, status, created_by_id, active, created_at, updated_at)
VALUES ('30000000-0000-0000-0000-000000000003',
        'পুনরাবৃত্তিমূলক অ্যালগরিদম',
        'f(n) = f(n-1) + f(n-2), f(1)=1, f(2)=1। f(7) = ?',
        'f(3)=2, f(4)=3, f(5)=5, f(6)=8, f(7) = f(6)+f(5) = 8+5 = ১৩।',
        'ALGORITHMIC_THINKING', 'HARD', 'MCQ', 1600,
        'D', 'PUBLISHED', '00000000-0000-0000-0000-000000000002', TRUE, NOW(), NOW())
ON CONFLICT (id) DO NOTHING;

INSERT INTO problem_options (id, problem_id, option_key, option_text_bangla, is_correct, created_at, updated_at)
VALUES
    ('30000000-0000-0000-0000-000000000031', '30000000-0000-0000-0000-000000000003', 'A', '৮',  FALSE, NOW(), NOW()),
    ('30000000-0000-0000-0000-000000000032', '30000000-0000-0000-0000-000000000003', 'B', '১১', FALSE, NOW(), NOW()),
    ('30000000-0000-0000-0000-000000000033', '30000000-0000-0000-0000-000000000003', 'C', '১২', FALSE, NOW(), NOW()),
    ('30000000-0000-0000-0000-000000000034', '30000000-0000-0000-0000-000000000003', 'D', '১৩', TRUE,  NOW(), NOW())
ON CONFLICT (id) DO NOTHING;

-- ─────────────────────────────────────────────────────────────
--  CATEGORY: DATA_INTERPRETATION (উপাত্ত বিশ্লেষণ)
-- ─────────────────────────────────────────────────────────────

-- Problem DI-1 (EASY, 1000)
INSERT INTO problems (id, title_bangla, question_bangla, explanation_bangla,
                      category, difficulty, problem_type, difficulty_rating,
                      correct_answer, status, created_by_id, active, created_at, updated_at)
VALUES ('40000000-0000-0000-0000-000000000001',
        'গড় নির্ণয়',
        '৫ জন শিক্ষার্থীর প্রাপ্ত নম্বর: ৭০, ৮০, ৯০, ৬০, ১০০। তাদের গড় নম্বর কত?',
        'গড় = মোট ÷ সংখ্যা = (70+80+90+60+100) ÷ 5 = 400 ÷ 5 = ৮০।',
        'DATA_INTERPRETATION', 'EASY', 'MCQ', 1000,
        'C', 'PUBLISHED', '00000000-0000-0000-0000-000000000002', TRUE, NOW(), NOW())
ON CONFLICT (id) DO NOTHING;

INSERT INTO problem_options (id, problem_id, option_key, option_text_bangla, is_correct, created_at, updated_at)
VALUES
    ('40000000-0000-0000-0000-000000000011', '40000000-0000-0000-0000-000000000001', 'A', '৭৫', FALSE, NOW(), NOW()),
    ('40000000-0000-0000-0000-000000000012', '40000000-0000-0000-0000-000000000001', 'B', '৭৮', FALSE, NOW(), NOW()),
    ('40000000-0000-0000-0000-000000000013', '40000000-0000-0000-0000-000000000001', 'C', '৮০', TRUE,  NOW(), NOW()),
    ('40000000-0000-0000-0000-000000000014', '40000000-0000-0000-0000-000000000001', 'D', '৮৫', FALSE, NOW(), NOW())
ON CONFLICT (id) DO NOTHING;

-- Problem DI-2 (MEDIUM, 1300)
INSERT INTO problems (id, title_bangla, question_bangla, explanation_bangla,
                      category, difficulty, problem_type, difficulty_rating,
                      correct_answer, status, created_by_id, active, created_at, updated_at)
VALUES ('40000000-0000-0000-0000-000000000002',
        'বার চার্ট বিশ্লেষণ',
        'একটি বার চার্টে সোমবার ৫০, মঙ্গলবার ৭০, বুধবার ৪০, বৃহস্পতিবার ৯০ এবং শুক্রবার ৬০ জন ব্যবহারকারী ছিলেন। কোন দিনটিতে সবচেয়ে বেশি ব্যবহারকারী ছিলেন?',
        'বৃহস্পতিবার ৯০ জন — যা সর্বোচ্চ।',
        'DATA_INTERPRETATION', 'MEDIUM', 'MCQ', 1300,
        'D', 'PUBLISHED', '00000000-0000-0000-0000-000000000002', TRUE, NOW(), NOW())
ON CONFLICT (id) DO NOTHING;

INSERT INTO problem_options (id, problem_id, option_key, option_text_bangla, is_correct, created_at, updated_at)
VALUES
    ('40000000-0000-0000-0000-000000000021', '40000000-0000-0000-0000-000000000002', 'A', 'সোমবার',    FALSE, NOW(), NOW()),
    ('40000000-0000-0000-0000-000000000022', '40000000-0000-0000-0000-000000000002', 'B', 'মঙ্গলবার',  FALSE, NOW(), NOW()),
    ('40000000-0000-0000-0000-000000000023', '40000000-0000-0000-0000-000000000002', 'C', 'বুধবার',    FALSE, NOW(), NOW()),
    ('40000000-0000-0000-0000-000000000024', '40000000-0000-0000-0000-000000000002', 'D', 'বৃহস্পতিবার', TRUE, NOW(), NOW())
ON CONFLICT (id) DO NOTHING;

-- Problem DI-3 (HARD, 1600)
INSERT INTO problems (id, title_bangla, question_bangla, explanation_bangla,
                      category, difficulty, problem_type, difficulty_rating,
                      correct_answer, status, created_by_id, active, created_at, updated_at)
VALUES ('40000000-0000-0000-0000-000000000003',
        'শতকরা পরিবর্তন',
        'একটি দোকানে গত মাসে ২০০ টি পণ্য বিক্রি হয়েছিল। এই মাসে ২৫০ টি বিক্রি হয়েছে। বিক্রয় কত শতাংশ বৃদ্ধি পেয়েছে?',
        'বৃদ্ধি = (250-200)/200 × 100 = 50/200 × 100 = ২৫%।',
        'DATA_INTERPRETATION', 'HARD', 'MCQ', 1600,
        'B', 'PUBLISHED', '00000000-0000-0000-0000-000000000002', TRUE, NOW(), NOW())
ON CONFLICT (id) DO NOTHING;

INSERT INTO problem_options (id, problem_id, option_key, option_text_bangla, is_correct, created_at, updated_at)
VALUES
    ('40000000-0000-0000-0000-000000000031', '40000000-0000-0000-0000-000000000003', 'A', '২০%', FALSE, NOW(), NOW()),
    ('40000000-0000-0000-0000-000000000032', '40000000-0000-0000-0000-000000000003', 'B', '২৫%', TRUE,  NOW(), NOW()),
    ('40000000-0000-0000-0000-000000000033', '40000000-0000-0000-0000-000000000003', 'C', '৩০%', FALSE, NOW(), NOW()),
    ('40000000-0000-0000-0000-000000000034', '40000000-0000-0000-0000-000000000003', 'D', '৫০%', FALSE, NOW(), NOW())
ON CONFLICT (id) DO NOTHING;

-- ─────────────────────────────────────────────────────────────
--  CATEGORY: MENTAL_ABILITY (মানসিক দক্ষতা)
-- ─────────────────────────────────────────────────────────────

-- Problem MA-1 (EASY, 1000)
INSERT INTO problems (id, title_bangla, question_bangla, explanation_bangla,
                      category, difficulty, problem_type, difficulty_rating,
                      correct_answer, status, created_by_id, active, created_at, updated_at)
VALUES ('50000000-0000-0000-0000-000000000001',
        'দিক নির্ধারণ',
        'রাহেল উত্তর দিকে ৫ কিমি হেঁটে, তারপর পূর্ব দিকে ৩ কিমি হাঁটলেন। এখন তিনি শুরুর স্থান থেকে কোন দিকে আছেন?',
        'উত্তরে ৫ কিমি, তারপর পূর্বে ৩ কিমি — অর্থাৎ শুরুর স্থান থেকে উত্তর-পূর্ব দিকে।',
        'MENTAL_ABILITY', 'EASY', 'MCQ', 1000,
        'C', 'PUBLISHED', '00000000-0000-0000-0000-000000000002', TRUE, NOW(), NOW())
ON CONFLICT (id) DO NOTHING;

INSERT INTO problem_options (id, problem_id, option_key, option_text_bangla, is_correct, created_at, updated_at)
VALUES
    ('50000000-0000-0000-0000-000000000011', '50000000-0000-0000-0000-000000000001', 'A', 'উত্তর',      FALSE, NOW(), NOW()),
    ('50000000-0000-0000-0000-000000000012', '50000000-0000-0000-0000-000000000001', 'B', 'পূর্ব',      FALSE, NOW(), NOW()),
    ('50000000-0000-0000-0000-000000000013', '50000000-0000-0000-0000-000000000001', 'C', 'উত্তর-পূর্ব', TRUE, NOW(), NOW()),
    ('50000000-0000-0000-0000-000000000014', '50000000-0000-0000-0000-000000000001', 'D', 'দক্ষিণ-পূর্ব', FALSE, NOW(), NOW())
ON CONFLICT (id) DO NOTHING;

-- Problem MA-2 (MEDIUM, 1300)
INSERT INTO problems (id, title_bangla, question_bangla, explanation_bangla,
                      category, difficulty, problem_type, difficulty_rating,
                      correct_answer, status, created_by_id, active, created_at, updated_at)
VALUES ('50000000-0000-0000-0000-000000000002',
        'আত্মীয়তার সম্পর্ক',
        'রিমার বাবার একমাত্র ভাইয়ের মেয়ে রিমার কী হয়?',
        'রিমার বাবার ভাই = রিমার চাচা। চাচার মেয়ে = রিমার চাচাতো বোন।',
        'MENTAL_ABILITY', 'MEDIUM', 'MCQ', 1300,
        'A', 'PUBLISHED', '00000000-0000-0000-0000-000000000002', TRUE, NOW(), NOW())
ON CONFLICT (id) DO NOTHING;


INSERT INTO problem_options (id, problem_id, option_key, option_text_bangla, is_correct, created_at, updated_at)
VALUES
    ('50000000-0000-0000-0000-000000000021', '50000000-0000-0000-0000-000000000002', 'A', 'চাচাতো বোন', TRUE,  NOW(), NOW()),
    ('50000000-0000-0000-0000-000000000022', '50000000-0000-0000-0000-000000000002', 'B', 'মামাতো বোন', FALSE, NOW(), NOW()),
    ('50000000-0000-0000-0000-000000000023', '50000000-0000-0000-0000-000000000002', 'C', 'ফুফাতো বোন', FALSE, NOW(), NOW()),
    ('50000000-0000-0000-0000-000000000024', '50000000-0000-0000-0000-000000000002', 'D', 'খালাতো বোন', FALSE, NOW(), NOW())
ON CONFLICT (id) DO NOTHING;

-- Problem MA-3 (HARD, 1600)
INSERT INTO problems (id, title_bangla, question_bangla, explanation_bangla,
                      category, difficulty, problem_type, difficulty_rating,
                      correct_answer, status, created_by_id, active, created_at, updated_at)
VALUES ('50000000-0000-0000-0000-000000000003',
        'ভেন ডায়াগ্রাম',
        '৬০ জন শিক্ষার্থীর মধ্যে ৩৫ জন গণিত, ৩০ জন বিজ্ঞান পছন্দ করে এবং ১০ জন উভয়ই পছন্দ করে। শুধুমাত্র গণিত অথবা শুধুমাত্র বিজ্ঞান পছন্দ করে এমন শিক্ষার্থী কতজন?',
        'শুধু গণিত = 35-10 = 25; শুধু বিজ্ঞান = 30-10 = 20; মোট = 25+20 = ৪৫ জন।',
        'MENTAL_ABILITY', 'HARD', 'MCQ', 1600,
        'D', 'PUBLISHED', '00000000-0000-0000-0000-000000000002', TRUE, NOW(), NOW())
ON CONFLICT (id) DO NOTHING;

INSERT INTO problem_options (id, problem_id, option_key, option_text_bangla, is_correct, created_at, updated_at)
VALUES
    ('50000000-0000-0000-0000-000000000031', '50000000-0000-0000-0000-000000000003', 'A', '৩৫', FALSE, NOW(), NOW()),
    ('50000000-0000-0000-0000-000000000032', '50000000-0000-0000-0000-000000000003', 'B', '৪০', FALSE, NOW(), NOW()),
    ('50000000-0000-0000-0000-000000000033', '50000000-0000-0000-0000-000000000003', 'C', '৫৫', FALSE, NOW(), NOW()),
    ('50000000-0000-0000-0000-000000000034', '50000000-0000-0000-0000-000000000003', 'D', '৪৫', TRUE,  NOW(), NOW())
ON CONFLICT (id) DO NOTHING;
