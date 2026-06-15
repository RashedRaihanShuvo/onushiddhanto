-- =============================================================
--  onushiddhanto — PostgreSQL Reference Schema
--  All tables use UUID PKs and Hibernate-compatible column names.
--  This file is executed at startup (spring.sql.init.mode=always)
--  after Hibernate ddl-auto runs, so every statement is guarded
--  with IF NOT EXISTS / ON CONFLICT to be idempotent.
-- =============================================================

-- Enable pgcrypto for gen_random_uuid() used in data.sql
CREATE EXTENSION IF NOT EXISTS pgcrypto;

-- ── ENUM TYPES ───────────────────────────────────────────────
-- PostgreSQL native enums give better storage; declared once here.
-- Hibernate is configured to use VARCHAR, so these are for DBA
-- reference only (Hibernate won't use them automatically).

-- =============================================================
--  users
-- =============================================================
CREATE TABLE IF NOT EXISTS users (
    id                     UUID         NOT NULL DEFAULT gen_random_uuid(),
    name                   VARCHAR(120) NOT NULL,
    username               VARCHAR(50)  NOT NULL,
    email                  VARCHAR(180) NOT NULL,
    password_hash          TEXT         NOT NULL,
    role                   VARCHAR(30)  NOT NULL,
    grade                  VARCHAR(100),
    institution            VARCHAR(200),
    overall_rating         INTEGER      NOT NULL DEFAULT 1200,
    enabled                BOOLEAN      NOT NULL DEFAULT TRUE,
    failed_login_attempts  INTEGER      NOT NULL DEFAULT 0,
    account_locked_until   TIMESTAMPTZ,
    created_at             TIMESTAMPTZ  NOT NULL,
    updated_at             TIMESTAMPTZ  NOT NULL,

    CONSTRAINT pk_users PRIMARY KEY (id),
    CONSTRAINT uq_users_email    UNIQUE (email),
    CONSTRAINT uq_users_username UNIQUE (username),
    CONSTRAINT chk_users_role   CHECK (role IN ('ADMIN', 'PROBLEM_SETTER', 'STUDENT')),
    CONSTRAINT chk_users_rating CHECK (overall_rating >= 0)
);

CREATE INDEX IF NOT EXISTS idx_users_email ON users (email);

-- =============================================================
--  student_profiles
-- =============================================================
CREATE TABLE IF NOT EXISTS student_profiles (
    id                      UUID    NOT NULL DEFAULT gen_random_uuid(),
    user_id                 UUID    NOT NULL,
    total_solved            INTEGER NOT NULL DEFAULT 0,
    total_submissions       INTEGER NOT NULL DEFAULT 0,
    contests_participated   INTEGER NOT NULL DEFAULT 0,
    avg_solve_time_seconds  INTEGER,
    created_at              TIMESTAMPTZ NOT NULL,
    updated_at              TIMESTAMPTZ NOT NULL,

    CONSTRAINT pk_student_profiles PRIMARY KEY (id),
    CONSTRAINT fk_student_profiles_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT uq_student_profiles_user UNIQUE (user_id),
    CONSTRAINT chk_student_solved CHECK (total_solved >= 0),
    CONSTRAINT chk_student_submissions CHECK (total_submissions >= 0)
);

CREATE INDEX IF NOT EXISTS idx_student_profiles_user_id ON student_profiles (user_id);

-- =============================================================
--  problems
-- =============================================================
CREATE TABLE IF NOT EXISTS problems (
    id                  UUID        NOT NULL DEFAULT gen_random_uuid(),
    title_bangla        VARCHAR(500) NOT NULL,
    question_bangla     TEXT        NOT NULL,
    explanation_bangla  TEXT,
    category            VARCHAR(30)  NOT NULL,
    difficulty          VARCHAR(20)  NOT NULL,
    problem_type        VARCHAR(20)  NOT NULL,
    difficulty_rating   INTEGER     NOT NULL,
    correct_answer      VARCHAR(500) NOT NULL,
    status              VARCHAR(20)  NOT NULL DEFAULT 'PUBLISHED',
    created_by_id       UUID        NOT NULL,
    active              BOOLEAN     NOT NULL DEFAULT TRUE,
    created_at          TIMESTAMPTZ NOT NULL,
    updated_at          TIMESTAMPTZ NOT NULL,

    CONSTRAINT pk_problems PRIMARY KEY (id),
    CONSTRAINT fk_problems_created_by FOREIGN KEY (created_by_id) REFERENCES users (id),
    CONSTRAINT chk_problems_category CHECK (category IN (
        'MATHEMATICAL_LOGIC', 'GEOMETRIC_ANALYSIS', 'ALGORITHMIC_THINKING',
        'DATA_INTERPRETATION', 'MENTAL_ABILITY'
    )),
    CONSTRAINT chk_problems_difficulty CHECK (difficulty IN (
        'BEGINNER', 'EASY', 'MEDIUM', 'HARD', 'EXPERT'
    )),
    CONSTRAINT chk_problems_type   CHECK (problem_type IN ('MCQ', 'SHORT_ANSWER')),
    CONSTRAINT chk_problems_rating CHECK (difficulty_rating BETWEEN 800 AND 3500),
    CONSTRAINT chk_problems_status CHECK (status IN ('DRAFT', 'PUBLISHED'))
);

CREATE INDEX IF NOT EXISTS idx_problems_category            ON problems (category);
CREATE INDEX IF NOT EXISTS idx_problems_difficulty          ON problems (difficulty);
CREATE INDEX IF NOT EXISTS idx_problems_difficulty_rating   ON problems (difficulty_rating);
CREATE INDEX IF NOT EXISTS idx_problems_category_diff_rating ON problems (category, difficulty_rating);
CREATE INDEX IF NOT EXISTS idx_problems_created_by          ON problems (created_by_id);
CREATE INDEX IF NOT EXISTS idx_problems_active              ON problems (active) WHERE active = TRUE;

-- =============================================================
--  problem_options
-- =============================================================
CREATE TABLE IF NOT EXISTS problem_options (
    id                  UUID        NOT NULL DEFAULT gen_random_uuid(),
    problem_id          UUID        NOT NULL,
    option_key          VARCHAR(1)  NOT NULL,
    option_text_bangla  TEXT        NOT NULL,
    is_correct          BOOLEAN     NOT NULL DEFAULT FALSE,
    created_at          TIMESTAMPTZ NOT NULL,
    updated_at          TIMESTAMPTZ NOT NULL,

    CONSTRAINT pk_problem_options PRIMARY KEY (id),
    CONSTRAINT fk_problem_options_problem FOREIGN KEY (problem_id) REFERENCES problems (id) ON DELETE CASCADE,
    CONSTRAINT uq_problem_option_key UNIQUE (problem_id, option_key),
    CONSTRAINT chk_option_key CHECK (option_key IN ('A', 'B', 'C', 'D'))
);

CREATE INDEX IF NOT EXISTS idx_problem_options_problem_id ON problem_options (problem_id);

-- =============================================================
--  contests
-- =============================================================
CREATE TABLE IF NOT EXISTS contests (
    id                  UUID        NOT NULL DEFAULT gen_random_uuid(),
    title               VARCHAR(300) NOT NULL,
    description_bangla  TEXT,
    start_time          TIMESTAMPTZ NOT NULL,
    end_time            TIMESTAMPTZ NOT NULL,
    duration_minutes    INTEGER     NOT NULL,
    status              VARCHAR(20)  NOT NULL DEFAULT 'UPCOMING',
    created_by_id       UUID        NOT NULL,
    created_at          TIMESTAMPTZ NOT NULL,
    updated_at          TIMESTAMPTZ NOT NULL,

    CONSTRAINT pk_contests PRIMARY KEY (id),
    CONSTRAINT fk_contests_created_by FOREIGN KEY (created_by_id) REFERENCES users (id),
    CONSTRAINT chk_contests_status CHECK (status IN ('UPCOMING', 'LIVE', 'ENDED')),
    CONSTRAINT chk_contests_times CHECK (end_time > start_time),
    CONSTRAINT chk_contests_duration CHECK (duration_minutes > 0)
);

CREATE INDEX IF NOT EXISTS idx_contests_status_start ON contests (status, start_time);
CREATE INDEX IF NOT EXISTS idx_contests_start_time   ON contests (start_time);
CREATE INDEX IF NOT EXISTS idx_contests_created_by   ON contests (created_by_id);

-- =============================================================
--  contest_problems
-- =============================================================
CREATE TABLE IF NOT EXISTS contest_problems (
    id              UUID    NOT NULL DEFAULT gen_random_uuid(),
    contest_id      UUID    NOT NULL,
    problem_id      UUID    NOT NULL,
    problem_order   INTEGER NOT NULL,
    point_value     INTEGER NOT NULL DEFAULT 100,
    created_at      TIMESTAMPTZ NOT NULL,
    updated_at      TIMESTAMPTZ NOT NULL,

    CONSTRAINT pk_contest_problems PRIMARY KEY (id),
    CONSTRAINT fk_contest_problems_contest FOREIGN KEY (contest_id) REFERENCES contests (id) ON DELETE CASCADE,
    CONSTRAINT fk_contest_problems_problem FOREIGN KEY (problem_id) REFERENCES problems (id),
    CONSTRAINT uq_contest_problem         UNIQUE (contest_id, problem_id),
    CONSTRAINT uq_contest_problem_order   UNIQUE (contest_id, problem_order),
    CONSTRAINT chk_problem_order          CHECK (problem_order >= 1),
    CONSTRAINT chk_point_value            CHECK (point_value >= 0)
);

CREATE INDEX IF NOT EXISTS idx_contest_problems_contest_id ON contest_problems (contest_id);
CREATE INDEX IF NOT EXISTS idx_contest_problems_problem_id ON contest_problems (problem_id);

-- =============================================================
--  submissions
-- =============================================================
CREATE TABLE IF NOT EXISTS submissions (
    id                  UUID        NOT NULL DEFAULT gen_random_uuid(),
    student_id          UUID        NOT NULL,
    problem_id          UUID        NOT NULL,
    contest_id          UUID,
    submitted_answer    VARCHAR(1000) NOT NULL,
    verdict             VARCHAR(20)  NOT NULL,
    time_taken_seconds  INTEGER     NOT NULL DEFAULT 0,
    rating_before       INTEGER     NOT NULL,
    rating_after        INTEGER     NOT NULL,
    rating_delta        INTEGER     NOT NULL,
    is_practice         BOOLEAN     NOT NULL DEFAULT FALSE,
    submitted_at        TIMESTAMPTZ NOT NULL,
    created_at          TIMESTAMPTZ NOT NULL,
    updated_at          TIMESTAMPTZ NOT NULL,

    CONSTRAINT pk_submissions PRIMARY KEY (id),
    CONSTRAINT fk_submissions_student FOREIGN KEY (student_id)  REFERENCES users (id),
    CONSTRAINT fk_submissions_problem FOREIGN KEY (problem_id)  REFERENCES problems (id),
    CONSTRAINT fk_submissions_contest FOREIGN KEY (contest_id)  REFERENCES contests (id),
    CONSTRAINT chk_submissions_verdict CHECK (verdict IN ('CORRECT', 'WRONG', 'SKIPPED')),
    CONSTRAINT chk_submissions_time    CHECK (time_taken_seconds >= 0)
);

CREATE INDEX IF NOT EXISTS idx_submissions_student_id      ON submissions (student_id);
CREATE INDEX IF NOT EXISTS idx_submissions_problem_id      ON submissions (problem_id);
CREATE INDEX IF NOT EXISTS idx_submissions_contest_id      ON submissions (contest_id);
CREATE INDEX IF NOT EXISTS idx_submissions_student_problem ON submissions (student_id, problem_id);
CREATE INDEX IF NOT EXISTS idx_submissions_student_contest ON submissions (student_id, contest_id);
CREATE INDEX IF NOT EXISTS idx_submissions_submitted_at    ON submissions (submitted_at);

-- =============================================================
--  rating_history
-- =============================================================
CREATE TABLE IF NOT EXISTS rating_history (
    id              UUID        NOT NULL DEFAULT gen_random_uuid(),
    student_id      UUID        NOT NULL,
    contest_id      UUID,
    submission_id   UUID,
    rating_before   INTEGER     NOT NULL,
    rating_after    INTEGER     NOT NULL,
    rating_delta    INTEGER     NOT NULL,
    category        VARCHAR(30),
    change_reason   VARCHAR(50)  NOT NULL,
    recorded_at     TIMESTAMPTZ NOT NULL,
    created_at      TIMESTAMPTZ NOT NULL,
    updated_at      TIMESTAMPTZ NOT NULL,

    CONSTRAINT pk_rating_history PRIMARY KEY (id),
    CONSTRAINT fk_rating_history_student    FOREIGN KEY (student_id)    REFERENCES users (id),
    CONSTRAINT fk_rating_history_contest    FOREIGN KEY (contest_id)    REFERENCES contests (id),
    CONSTRAINT fk_rating_history_submission FOREIGN KEY (submission_id) REFERENCES submissions (id)
);

CREATE INDEX IF NOT EXISTS idx_rating_history_student_id       ON rating_history (student_id);
CREATE INDEX IF NOT EXISTS idx_rating_history_student_recorded ON rating_history (student_id, recorded_at);
CREATE INDEX IF NOT EXISTS idx_rating_history_contest_id       ON rating_history (contest_id);
CREATE INDEX IF NOT EXISTS idx_rating_history_category         ON rating_history (category);

-- =============================================================
--  category_ratings
-- =============================================================
CREATE TABLE IF NOT EXISTS category_ratings (
    id          UUID    NOT NULL DEFAULT gen_random_uuid(),
    student_id  UUID    NOT NULL,
    category    VARCHAR(30) NOT NULL,
    rating      INTEGER NOT NULL DEFAULT 1200,
    created_at  TIMESTAMPTZ NOT NULL,
    updated_at  TIMESTAMPTZ NOT NULL,

    CONSTRAINT pk_category_ratings PRIMARY KEY (id),
    CONSTRAINT fk_category_ratings_student FOREIGN KEY (student_id) REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT uq_category_rating_student_category UNIQUE (student_id, category),
    CONSTRAINT chk_category_ratings_category CHECK (category IN (
        'MATHEMATICAL_LOGIC', 'GEOMETRIC_ANALYSIS', 'ALGORITHMIC_THINKING',
        'DATA_INTERPRETATION', 'MENTAL_ABILITY'
    )),
    CONSTRAINT chk_category_rating_value CHECK (rating >= 0)
);

CREATE INDEX IF NOT EXISTS idx_category_ratings_student_id     ON category_ratings (student_id);
CREATE INDEX IF NOT EXISTS idx_category_ratings_category_rating ON category_ratings (category, rating DESC);

-- =============================================================
--  contest_registrations  (added in phase 3)
-- =============================================================
CREATE TABLE IF NOT EXISTS contest_registrations (
    id              UUID        NOT NULL DEFAULT gen_random_uuid(),
    contest_id      UUID        NOT NULL,
    student_id      UUID        NOT NULL,
    registered_at   TIMESTAMPTZ NOT NULL,
    created_at      TIMESTAMPTZ NOT NULL,
    updated_at      TIMESTAMPTZ NOT NULL,

    CONSTRAINT pk_contest_registrations PRIMARY KEY (id),
    CONSTRAINT fk_contest_reg_contest FOREIGN KEY (contest_id) REFERENCES contests (id) ON DELETE CASCADE,
    CONSTRAINT fk_contest_reg_student FOREIGN KEY (student_id) REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT uq_contest_registration UNIQUE (contest_id, student_id)
);

CREATE INDEX IF NOT EXISTS idx_contest_reg_contest_id ON contest_registrations (contest_id);
CREATE INDEX IF NOT EXISTS idx_contest_reg_student_id ON contest_registrations (student_id);

-- =============================================================
--  Contest status migration: UPCOMING → SCHEDULED; add new states
-- =============================================================

-- Migrate any rows that still carry the old 'UPCOMING' value
UPDATE contests SET status = 'SCHEDULED' WHERE status = 'UPCOMING';

-- Drop and recreate the check constraint to include DRAFT, SCHEDULED, RATED
ALTER TABLE contests DROP CONSTRAINT IF EXISTS chk_contests_status;
ALTER TABLE contests
    ADD CONSTRAINT chk_contests_status
    CHECK (status IN ('DRAFT', 'SCHEDULED', 'LIVE', 'ENDED', 'RATED'));
