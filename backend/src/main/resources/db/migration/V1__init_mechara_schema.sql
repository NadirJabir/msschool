CREATE EXTENSION IF NOT EXISTS pgcrypto;

CREATE TABLE users (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    username VARCHAR(80) NOT NULL UNIQUE,
    password_hash VARCHAR(100) NOT NULL,
    role VARCHAR(30) NOT NULL CHECK (role IN ('SUPER_ADMIN','REGISTRAR','TEACHER','STUDENT','PARENT')),
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX idx_users_role_enabled ON users(role, enabled);

CREATE TABLE academic_years (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name VARCHAR(40) NOT NULL UNIQUE,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    is_current BOOLEAN NOT NULL DEFAULT FALSE,
    CONSTRAINT ck_academic_year_dates CHECK (end_date > start_date)
);
CREATE UNIQUE INDEX uq_academic_year_current ON academic_years(is_current) WHERE is_current = TRUE;
CREATE INDEX idx_academic_year_dates ON academic_years(start_date, end_date);

CREATE TABLE sections (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name VARCHAR(80) NOT NULL,
    grade SMALLINT NOT NULL CHECK (grade BETWEEN 9 AND 12),
    stream VARCHAR(30) NOT NULL CHECK (stream IN ('GENERAL','NATURAL_SCIENCE','SOCIAL_SCIENCE')),
    academic_year_id UUID NOT NULL REFERENCES academic_years(id),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_section_year_name UNIQUE (academic_year_id, name)
);
CREATE INDEX idx_sections_year_grade_stream ON sections(academic_year_id, grade, stream);

CREATE TABLE students (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL UNIQUE REFERENCES users(id),
    student_number VARCHAR(40) NOT NULL UNIQUE,
    first_name VARCHAR(100) NOT NULL,
    middle_name VARCHAR(100),
    last_name VARCHAR(100) NOT NULL,
    date_of_birth DATE,
    gender VARCHAR(20),
    section_id UUID NOT NULL REFERENCES sections(id),
    enrolled_on DATE NOT NULL DEFAULT CURRENT_DATE,
    active BOOLEAN NOT NULL DEFAULT TRUE
);
CREATE INDEX idx_students_section_active ON students(section_id, active);
CREATE INDEX idx_students_name ON students(last_name, first_name);

CREATE TABLE parent_students (
    parent_user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    student_id UUID NOT NULL REFERENCES students(id) ON DELETE CASCADE,
    relationship VARCHAR(40),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (parent_user_id, student_id)
);
CREATE INDEX idx_parent_students_student ON parent_students(student_id);

CREATE TABLE teachers (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL UNIQUE REFERENCES users(id),
    employee_number VARCHAR(40) NOT NULL UNIQUE,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE subjects (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    code VARCHAR(30) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL,
    grade SMALLINT NOT NULL CHECK (grade BETWEEN 9 AND 12),
    stream VARCHAR(30) NOT NULL CHECK (stream IN ('GENERAL','NATURAL_SCIENCE','SOCIAL_SCIENCE')),
    active BOOLEAN NOT NULL DEFAULT TRUE
);
CREATE INDEX idx_subjects_grade_stream ON subjects(grade, stream, active);

CREATE TABLE teaching_assignments (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    teacher_id UUID NOT NULL REFERENCES teachers(id),
    subject_id UUID NOT NULL REFERENCES subjects(id),
    section_id UUID NOT NULL REFERENCES sections(id),
    academic_year_id UUID NOT NULL REFERENCES academic_years(id),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_assignment UNIQUE (teacher_id, subject_id, section_id, academic_year_id)
);
CREATE INDEX idx_assignments_teacher ON teaching_assignments(teacher_id, academic_year_id);
CREATE INDEX idx_assignments_section ON teaching_assignments(section_id, subject_id);

CREATE TABLE assessments (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    assignment_id UUID NOT NULL REFERENCES teaching_assignments(id),
    title VARCHAR(120) NOT NULL,
    term SMALLINT NOT NULL CHECK (term BETWEEN 1 AND 4),
    weight NUMERIC(7,4) NOT NULL CHECK (weight > 0),
    max_raw_score NUMERIC(10,2) NOT NULL CHECK (max_raw_score > 0),
    is_locked BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX idx_assessments_assignment_term ON assessments(assignment_id, term);

CREATE TABLE student_scores (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    assessment_id UUID NOT NULL REFERENCES assessments(id) ON DELETE CASCADE,
    student_id UUID NOT NULL REFERENCES students(id),
    raw_score NUMERIC(10,2) NOT NULL CHECK (raw_score >= 0),
    remarks VARCHAR(500),
    entered_by UUID NOT NULL REFERENCES users(id),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_student_assessment_score UNIQUE (assessment_id, student_id)
);
CREATE INDEX idx_scores_student ON student_scores(student_id, assessment_id);

CREATE TABLE attendance_records (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    student_id UUID NOT NULL REFERENCES students(id),
    section_id UUID NOT NULL REFERENCES sections(id),
    attendance_date DATE NOT NULL,
    status VARCHAR(20) NOT NULL CHECK (status IN ('PRESENT','ABSENT','LATE','EXCUSED')),
    recorded_by UUID NOT NULL REFERENCES users(id),
    note VARCHAR(500),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_attendance_student_day UNIQUE (student_id, attendance_date)
);
CREATE INDEX idx_attendance_section_date ON attendance_records(section_id, attendance_date);
CREATE INDEX idx_attendance_student_date ON attendance_records(student_id, attendance_date);

CREATE TABLE notices (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    category VARCHAR(50) NOT NULL,
    title_en VARCHAR(200) NOT NULL,
    title_om VARCHAR(200),
    title_am VARCHAR(200),
    body_en TEXT NOT NULL,
    body_om TEXT,
    body_am TEXT,
    published BOOLEAN NOT NULL DEFAULT FALSE,
    published_at TIMESTAMPTZ,
    created_by UUID REFERENCES users(id),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX idx_notices_publication ON notices(published, published_at DESC);
CREATE INDEX idx_notices_category ON notices(category, published_at DESC);

CREATE TABLE audit_logs (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    actor_user_id UUID REFERENCES users(id),
    action VARCHAR(100) NOT NULL,
    entity_type VARCHAR(100) NOT NULL,
    entity_id UUID,
    details JSONB NOT NULL DEFAULT '{}'::jsonb,
    occurred_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX idx_audit_actor_time ON audit_logs(actor_user_id, occurred_at DESC);
CREATE INDEX idx_audit_entity ON audit_logs(entity_type, entity_id, occurred_at DESC);
