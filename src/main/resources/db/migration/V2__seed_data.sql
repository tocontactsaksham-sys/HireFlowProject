-- V2__seed_data.sql
-- Demo data inserted on startup in dev.
-- Passwords are BCrypt hash of: password123

INSERT INTO users (name, email, password, role, created_at, created_by) VALUES
    ('Super Admin',    'admin@hireflow.com',     '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'ADMIN',     NOW(), 'system'),
    ('Alice Recruiter','alice@techcorp.com',      '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'RECRUITER', NOW(), 'system'),
    ('Bob Recruiter',  'bob@startup.io',          '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'RECRUITER', NOW(), 'system'),
    ('Riya Candidate', 'riya@gmail.com',          '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'CANDIDATE', NOW(), 'system'),
    ('Dev Candidate',  'dev@gmail.com',           '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'CANDIDATE', NOW(), 'system');

INSERT INTO companies (name, description, location, website, recruiter_id, created_at, created_by) VALUES
    ('TechCorp India',  'Leading software product company',           'Bangalore, India', 'https://techcorp.com',   2, NOW(), 'system'),
    ('Startup.io',      'Fast-growing SaaS startup',                  'Mumbai, India',    'https://startup.io',     3, NOW(), 'system'),
    ('FinTech Solutions','Digital payment and banking solutions',      'Pune, India',      'https://fintech.com',    2, NOW(), 'system');

INSERT INTO job_posts (title, description, location, min_salary, max_salary, active, company_id, created_at, created_by) VALUES
    ('Backend Developer – Java',
     'Build and maintain microservices using Spring Boot. 2+ years of Java experience required.',
     'Bangalore, India', 800000, 1400000, TRUE, 1, NOW(), 'system'),

    ('Frontend Developer – React',
     'Develop responsive UIs with React and TypeScript. Portfolio required.',
     'Remote',           700000, 1200000, TRUE, 1, NOW(), 'system'),

    ('Full Stack Engineer',
     'Work across Spring Boot backend and Next.js frontend in a small, agile team.',
     'Mumbai, India',    900000, 1600000, TRUE, 2, NOW(), 'system'),

    ('DevOps Engineer',
     'Manage CI/CD pipelines, Kubernetes clusters, and AWS infrastructure.',
     'Pune, India',      1000000, 1800000, TRUE, 3, NOW(), 'system'),

    ('Junior Java Developer',
     'Great opportunity for freshers. Training provided. Spring Boot preferred.',
     'Hyderabad, India', 400000, 700000,  TRUE, 2, NOW(), 'system');

INSERT INTO applications (status, cover_letter, candidate_id, job_post_id, applied_at, created_by) VALUES
    ('PENDING',  'I am very passionate about backend development and have 1 year of experience with Spring Boot.', 4, 1, NOW(), 'system'),
    ('ACCEPTED', 'Excited to bring my React skills to TechCorp!',                                                 4, 2, NOW(), 'system'),
    ('PENDING',  'I believe I am a great fit for this full stack role.',                                           5, 3, NOW(), 'system'),
    ('REJECTED', 'I have hands-on experience with Kubernetes and AWS.',                                            5, 4, NOW(), 'system');
