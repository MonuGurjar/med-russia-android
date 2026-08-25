-- ============================================================================
-- MEDRUSSIA SUPABASE PRODUCTION DATABASE SCHEMA & INITIALIZATION SCRIPT
-- Copy and run this script in your Supabase Dashboard -> SQL Editor (New Query)
-- ============================================================================

-- 1. USERS & PROFILES TABLE (Linked with Supabase Auth)
CREATE TABLE IF NOT EXISTS public.users (
    id UUID PRIMARY KEY REFERENCES auth.users(id) ON DELETE CASCADE,
    email TEXT NOT NULL,
    name TEXT NOT NULL,
    phone TEXT,
    neet_score INT,
    budget TEXT,
    shortlisted_universities JSONB DEFAULT '[]'::jsonb,
    documents JSONB,
    created_at TIMESTAMPTZ DEFAULT NOW(),
    updated_at TIMESTAMPTZ DEFAULT NOW()
);

-- Alias/Compatibility table for profiles
CREATE TABLE IF NOT EXISTS public.profiles (
    id UUID PRIMARY KEY REFERENCES auth.users(id) ON DELETE CASCADE,
    email TEXT UNIQUE,
    username TEXT UNIQUE,
    full_name TEXT,
    phone TEXT,
    role TEXT DEFAULT 'student' CHECK (role IN ('student', 'staff', 'admin')),
    avatar_url TEXT,
    created_at TIMESTAMPTZ DEFAULT NOW(),
    updated_at TIMESTAMPTZ DEFAULT NOW()
);

-- 2. UNIVERSITIES TABLE (40 Russian Medical Universities)
CREATE TABLE IF NOT EXISTS public.universities (
    id TEXT PRIMARY KEY,
    name TEXT NOT NULL,
    city TEXT NOT NULL,
    annual_tuition_rub BIGINT NOT NULL DEFAULT 0,
    annual_hostel_rub BIGINT NOT NULL DEFAULT 0,
    ranking TEXT,
    image_url TEXT,
    is_nmc_recognized BOOLEAN DEFAULT TRUE,
    has_indian_mess BOOLEAN DEFAULT TRUE,
    established_year INT,
    course_duration_years NUMERIC DEFAULT 6.0,
    description TEXT,
    website_url TEXT,
    created_at TIMESTAMPTZ DEFAULT NOW()
);

-- 3. OFFICIAL ADMISSION APPLICATIONS TABLE
CREATE TABLE IF NOT EXISTS public.applications (
    id TEXT PRIMARY KEY,
    student_id UUID NOT NULL REFERENCES public.users(id) ON DELETE CASCADE,
    student_name TEXT NOT NULL,
    dob TEXT,
    gender TEXT,
    phone TEXT,
    whatsapp TEXT,
    email TEXT,
    guardian_name TEXT,
    guardian_phone TEXT,
    city_state TEXT,
    board_12th TEXT,
    pcb_percentage TEXT,
    neet_status TEXT,
    neet_score TEXT,
    category TEXT,
    selected_university_id TEXT REFERENCES public.universities(id) ON DELETE SET NULL,
    intake_batch TEXT DEFAULT 'September 2026 Batch',
    hostel_sharing TEXT DEFAULT '2-Sharing (Standard)',
    indian_mess BOOLEAN DEFAULT TRUE,
    status TEXT DEFAULT 'submitted', -- 'submitted', 'under_review', 'invitation_issued', 'visa_apostille', 'campus_arrival'
    current_step INT DEFAULT 1,
    total_steps INT DEFAULT 5,
    step_title TEXT DEFAULT 'Application Dossier Submitted & Under Review',
    remarks TEXT,
    created_at TIMESTAMPTZ DEFAULT NOW(),
    updated_at TIMESTAMPTZ DEFAULT NOW()
);

-- 4. KYC & OFFICIAL ISSUED DOCUMENTS VAULT TABLE
CREATE TABLE IF NOT EXISTS public.vault_documents (
    id TEXT PRIMARY KEY,
    user_id UUID NOT NULL REFERENCES public.users(id) ON DELETE CASCADE,
    doc_type TEXT NOT NULL, -- 'passport', 'marksheet_10', 'marksheet_12', 'neet_scorecard', 'medical_fitness', 'admission_letter', 'invitation_letter', 'visa', etc.
    file_name TEXT NOT NULL,
    file_url TEXT NOT NULL,
    file_size TEXT,
    status TEXT DEFAULT 'uploaded', -- 'uploaded', 'under_review', 'verified', 'rejected', 'available', 'processing'
    is_issued_by_admin BOOLEAN DEFAULT FALSE,
    ref_number TEXT,
    issuing_authority TEXT,
    reviewer_remarks TEXT,
    created_at TIMESTAMPTZ DEFAULT NOW(),
    updated_at TIMESTAMPTZ DEFAULT NOW()
);

-- 5. COUNSELOR & AI DIRECT CHATS TABLE
CREATE TABLE IF NOT EXISTS public.direct_chats (
    id TEXT PRIMARY KEY,
    sender_id TEXT NOT NULL,
    receiver_id TEXT NOT NULL,
    sender_name TEXT,
    message_text TEXT NOT NULL,
    attachment_url TEXT,
    is_read BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMPTZ DEFAULT NOW()
);

-- ============================================================================
-- ROW LEVEL SECURITY (RLS) POLICIES
-- ============================================================================

ALTER TABLE public.users ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.profiles ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.universities ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.applications ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.vault_documents ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.direct_chats ENABLE ROW LEVEL SECURITY;

-- Users / Profiles policies
CREATE POLICY "Users can view own record" ON public.users FOR SELECT USING (auth.uid() = id);
CREATE POLICY "Users can insert own record" ON public.users FOR INSERT WITH CHECK (auth.uid() = id);
CREATE POLICY "Users can update own record" ON public.users FOR UPDATE USING (auth.uid() = id);

CREATE POLICY "Public profiles are viewable by everyone" ON public.profiles FOR SELECT USING (true);
CREATE POLICY "Users can insert their own profile" ON public.profiles FOR INSERT WITH CHECK (auth.uid() = id);
CREATE POLICY "Users can update their own profile" ON public.profiles FOR UPDATE USING (auth.uid() = id);

-- Universities: Public read-only
CREATE POLICY "Universities are viewable by everyone" ON public.universities FOR SELECT USING (true);

-- Applications: Students can only view & create their own
CREATE POLICY "Students view own applications" ON public.applications FOR SELECT USING (auth.uid() = student_id);
CREATE POLICY "Students insert own applications" ON public.applications FOR INSERT WITH CHECK (auth.uid() = student_id);
CREATE POLICY "Students update own applications" ON public.applications FOR UPDATE USING (auth.uid() = student_id);

-- Vault Documents: Students view & upload own documents
CREATE POLICY "Students view own documents" ON public.vault_documents FOR SELECT USING (auth.uid() = user_id);
CREATE POLICY "Students upload own documents" ON public.vault_documents FOR ALL USING (auth.uid() = user_id);

-- Direct Chats: Users view messages sent by or to them
CREATE POLICY "Users view own chats" ON public.direct_chats FOR SELECT USING (auth.uid()::text = sender_id OR auth.uid()::text = receiver_id);
CREATE POLICY "Users insert chats" ON public.direct_chats FOR INSERT WITH CHECK (auth.uid()::text = sender_id);

-- ============================================================================
-- AUTOMATIC USER SYNC TRIGGER
-- ============================================================================

CREATE OR REPLACE FUNCTION public.handle_new_user()
RETURNS TRIGGER AS $$
BEGIN
    INSERT INTO public.users (id, email, name, phone)
    VALUES (
        NEW.id,
        NEW.email,
        COALESCE(NEW.raw_user_meta_data->>'full_name', split_part(NEW.email, '@', 1)),
        NEW.raw_user_meta_data->>'phone'
    )
    ON CONFLICT (id) DO UPDATE
    SET email = EXCLUDED.email,
        name = COALESCE(EXCLUDED.name, public.users.name);

    INSERT INTO public.profiles (id, email, full_name, phone)
    VALUES (
        NEW.id,
        NEW.email,
        COALESCE(NEW.raw_user_meta_data->>'full_name', split_part(NEW.email, '@', 1)),
        NEW.raw_user_meta_data->>'phone'
    )
    ON CONFLICT (id) DO UPDATE
    SET email = EXCLUDED.email,
        full_name = COALESCE(EXCLUDED.full_name, public.profiles.full_name);

    RETURN NEW;
END;
$$ LANGUAGE plpgsql SECURITY DEFINER;

CREATE OR REPLACE TRIGGER on_auth_user_created
    AFTER INSERT ON auth.users
    FOR EACH ROW EXECUTE FUNCTION public.handle_new_user();

-- ============================================================================
-- SEED DATA: COMPLETE 40 NMC-RECOGNIZED RUSSIAN MEDICAL UNIVERSITIES
-- ============================================================================

INSERT INTO public.universities (id, name, city, annual_tuition_rub, annual_hostel_rub, ranking, image_url, is_nmc_recognized, has_indian_mess, established_year, course_duration_years, description)
VALUES 
(
    'bashkir', 'Bashkir State Medical University', 'Ufa, Russia', 
    340000, 40000, '#1 Popular for Indians', 
    'https://images.unsplash.com/photo-1541339907198-e08756dedf3f?auto=format&fit=crop&w=600&q=80',
    TRUE, TRUE, 1932, 6.0,
    'One of the oldest and most prominent medical universities in Russia with over 1500+ Indian students enrolled.'
),
(
    'kazan', 'Kazan Federal University', 'Kazan, Russia', 
    460000, 50000, 'Top 10 Russia', 
    'https://images.unsplash.com/photo-1562774053-701939374585?auto=format&fit=crop&w=600&q=80',
    TRUE, TRUE, 1804, 6.0,
    'A premier federal research university located in the student-friendly cultural capital of Kazan.'
),
(
    'sechenov', 'Sechenov First Moscow State Medical University', 'Moscow, Russia', 
    780000, 90000, 'Premier Institute', 
    'https://images.unsplash.com/photo-1576091160399-112ba8d25d1d?auto=format&fit=crop&w=600&q=80',
    TRUE, TRUE, 1758, 6.0,
    'The oldest and most prestigious medical school in Russia, renowned for world-class clinical facilities in Moscow.'
),
(
    'orel', 'Orel State Medical University', 'Orel, Russia', 
    280000, 30000, 'Best Budget', 
    'https://images.unsplash.com/photo-1582719508461-905c673771fd?auto=format&fit=crop&w=600&q=80',
    TRUE, TRUE, 1931, 6.0,
    'High quality medical education at one of the most cost-effective tuition structures in the Russian Federation.'
),
(
    'kursk', 'Kursk State Medical University', 'Kursk, Russia', 
    390000, 45000, 'English Pioneer', 
    'https://images.unsplash.com/photo-1519452635265-7b1fbfd1e4e0?auto=format&fit=crop&w=600&q=80',
    TRUE, TRUE, 1935, 6.0,
    'First university in Russia to offer complete English-medium MBBS courses, with thousands of successful Indian alumni.'
),
(
    'samara', 'Samara State Medical University', 'Samara, Russia', 
    350000, 38000, 'Clinical Pioneer', 
    'https://images.unsplash.com/photo-1516549655169-df83a0774514?auto=format&fit=crop&w=600&q=80',
    TRUE, TRUE, 1919, 6.0,
    'Home to advanced 3D virtual anatomical dissection tables and cutting-edge biomedical research centers.'
),
(
    'pirogov', 'Pirogov Russian National Research Medical University', 'Moscow, Russia', 
    650000, 80000, 'Top Research Hub', 
    'https://images.unsplash.com/photo-1584515979956-d9f6e5d09982?auto=format&fit=crop&w=600&q=80',
    TRUE, TRUE, 1906, 6.0,
    'One of the largest medical universities in Europe, located in Moscow with extensive clinical hospital network.'
),
(
    'pavlov', 'Pavlov First Saint Petersburg State Medical University', 'Saint Petersburg, Russia', 
    590000, 75000, 'St. Petersburg Flagship', 
    'https://images.unsplash.com/photo-1517486808906-6ca8b3f04846?auto=format&fit=crop&w=600&q=80',
    TRUE, TRUE, 1897, 6.0,
    'Historic medical institution in Saint Petersburg with world-class faculty and specialized surgical departments.'
),
(
    'kazan_state', 'Kazan State Medical University', 'Kazan, Russia', 
    430000, 45000, 'Top Medical School', 
    'https://images.unsplash.com/photo-1523240795612-9a054b0db644?auto=format&fit=crop&w=600&q=80',
    TRUE, TRUE, 1814, 6.0,
    'Over 200 years of clinical excellence, highly popular among international students with dedicated Indian mess.'
),
(
    'crimea', 'Crimea Federal University (Medical Academy)', 'Simferopol, Crimea', 
    320000, 35000, 'High FMGE Pass', 
    'https://images.unsplash.com/photo-1523050854058-8df90110c9f1?auto=format&fit=crop&w=600&q=80',
    TRUE, TRUE, 1931, 6.0,
    'Sub-tropical pleasant climate, extensive clinical training, and historically one of the highest FMGE passing percentages.'
),
(
    'altai', 'Altai State Medical University', 'Barnaul, Russia', 
    290000, 30000, 'Best Value', 
    'https://images.unsplash.com/photo-1546410531-bb4caa6b424d?auto=format&fit=crop&w=600&q=80',
    TRUE, TRUE, 1954, 6.0,
    'Affordable fee structure, modern simulation centers, and a large thriving Indian student community.'
),
(
    'volgograd', 'Volgograd State Medical University', 'Volgograd, Russia', 
    360000, 40000, 'Top Indian Hub', 
    'https://images.unsplash.com/photo-1571260899304-425eee4c7efc?auto=format&fit=crop&w=600&q=80',
    TRUE, TRUE, 1935, 6.0,
    'Decades of experience in training Indian doctors with recognized teaching hospitals across Volgograd.'
),
(
    'orenburg', 'Orenburg State Medical University', 'Orenburg, Russia', 
    310000, 35000, 'Practical Focus', 
    'https://images.unsplash.com/photo-1564981797816-1043664bf78d?auto=format&fit=crop&w=600&q=80',
    TRUE, TRUE, 1944, 6.0,
    'High standard of practical medical education with 8 associated clinical hospitals and modern hostel facilities.'
),
(
    'smolensk', 'Smolensk State Medical University', 'Smolensk, Russia', 
    370000, 42000, 'Western Russia Hub', 
    'https://images.unsplash.com/photo-1524178232363-1fb2b075b655?auto=format&fit=crop&w=600&q=80',
    TRUE, TRUE, 1920, 6.0,
    'Strategically located between Moscow and Western Europe, offering high faculty-to-student ratios.'
),
(
    'tver', 'Tver State Medical University', 'Tver, Russia', 
    380000, 45000, 'Near Moscow', 
    'https://images.unsplash.com/photo-1509062522246-3755977927d7?auto=format&fit=crop&w=600&q=80',
    TRUE, TRUE, 1936, 6.0,
    'Located only 160 km from Moscow, featuring excellent English-medium professors and Indian dining.'
),
(
    'mechnikov', 'North-Western State Medical University (Mechnikov)', 'Saint Petersburg, Russia', 
    550000, 70000, 'Top Research St. Pete', 
    'https://images.unsplash.com/photo-1513542789411-b6a5d4f31634?auto=format&fit=crop&w=600&q=80',
    TRUE, TRUE, 1907, 6.0,
    'Premier research and clinical medical academy in Saint Petersburg named after Nobel Laureate I.I. Mechnikov.'
),
(
    'fefu', 'Far Eastern Federal University (Biomedicine)', 'Vladivostok, Russia', 
    420000, 50000, 'Ultra-Modern Campus', 
    'https://images.unsplash.com/photo-1541829070764-84a7d30dd3f3?auto=format&fit=crop&w=600&q=80',
    TRUE, TRUE, 1899, 6.0,
    'World-class island campus with robotic surgery training suites and ultra-modern medical centers.'
),
(
    'ural', 'Ural State Medical University', 'Yekaterinburg, Russia', 
    375000, 40000, 'Ural Leader', 
    'https://images.unsplash.com/photo-1498243691581-b145c3f54a5a?auto=format&fit=crop&w=600&q=80',
    TRUE, TRUE, 1930, 6.0,
    'The premier medical institute in the Ural region located in Russia''s fourth-largest metropolitan city.'
),
(
    'siberian', 'Siberian State Medical University', 'Tomsk, Russia', 
    360000, 38000, 'Top 3 Medical Russia', 
    'https://images.unsplash.com/photo-1522202176988-66273c2fd55f?auto=format&fit=crop&w=600&q=80',
    TRUE, TRUE, 1888, 6.0,
    'Consistently ranked among the top 3 specialized medical universities in the entire Russian Federation.'
),
(
    'yaroslavl', 'Yaroslavl State Medical University', 'Yaroslavl, Russia', 
    340000, 36000, 'Golden Ring Hub', 
    'https://images.unsplash.com/photo-1517245386807-bb43f82c33c4?auto=format&fit=crop&w=600&q=80',
    TRUE, TRUE, 1944, 6.0,
    'Located in the UNESCO World Heritage city of Yaroslavl, offering peaceful student life and strong clinical mentors.'
),
(
    'ryazan', 'Ryazan State Medical University', 'Ryazan, Russia', 
    365000, 40000, 'Pavlov Legacy', 
    'https://images.unsplash.com/photo-1531482615713-2afd69097998?auto=format&fit=crop&w=600&q=80',
    TRUE, TRUE, 1943, 6.0,
    'Named after Academician I.P. Pavlov, known for strong international student support and proximity to Moscow.'
),
(
    'ivanovo', 'Ivanovo State Medical Academy', 'Ivanovo, Russia', 
    315000, 32000, 'Safe Student City', 
    'https://images.unsplash.com/photo-1427504494785-3a9ca7044f45?auto=format&fit=crop&w=600&q=80',
    TRUE, TRUE, 1930, 6.0,
    'Cozy, student-friendly city with affordable living costs and high clinical patient exposure.'
),
(
    'saratov', 'Saratov State Medical University', 'Saratov, Russia', 
    350000, 38000, 'Volga Medical Leader', 
    'https://images.unsplash.com/photo-1513258496099-48168024aec0?auto=format&fit=crop&w=600&q=80',
    TRUE, TRUE, 1909, 6.0,
    'One of the oldest universities on the Volga river with massive university-owned hospital complexes.'
),
(
    'voronezh', 'Voronezh State Medical University', 'Voronezh, Russia', 
    370000, 40000, 'Central Russia Hub', 
    'https://images.unsplash.com/photo-1581056771107-24ca5f033842?auto=format&fit=crop&w=600&q=80',
    TRUE, TRUE, 1918, 6.0,
    'Named after N.N. Burdenko, offering comprehensive medical training and state-of-the-art diagnostic labs.'
),
(
    'rostov', 'Rostov State Medical University', 'Rostov-on-Don, Russia', 
    380000, 45000, 'Southern Capital Hub', 
    'https://images.unsplash.com/photo-1516321318423-f06f85e504b3?auto=format&fit=crop&w=600&q=80',
    TRUE, TRUE, 1915, 6.0,
    'The largest medical education center in Southern Russia with warm weather and excellent campus hostels.'
),
(
    'kemerovo', 'Kemerovo State Medical University', 'Kemerovo, Russia', 
    295000, 30000, 'Affordable Siberia', 
    'https://images.unsplash.com/photo-1507679799987-c73779587ccf?auto=format&fit=crop&w=600&q=80',
    TRUE, TRUE, 1956, 6.0,
    'High quality medical training at very reasonable tuition costs, welcoming international students for decades.'
),
(
    'novosibirsk', 'Novosibirsk State Medical University', 'Novosibirsk, Russia', 
    410000, 48000, 'Scientific Capital', 
    'https://images.unsplash.com/photo-1532094349884-543bc11b234d?auto=format&fit=crop&w=600&q=80',
    TRUE, TRUE, 1935, 6.0,
    'Located in Russia''s premier science hub of Novosibirsk, with heavy emphasis on cutting-edge clinical research.'
),
(
    'astrakhan', 'Astrakhan State Medical University', 'Astrakhan, Russia', 
    330000, 35000, 'Warm Climate', 
    'https://images.unsplash.com/photo-1527689368864-3a821dbccc34?auto=format&fit=crop&w=600&q=80',
    TRUE, TRUE, 1918, 6.0,
    'Located on the Caspian Sea coast, offering warm weather, dedicated Indian mess, and century-old medical heritage.'
),
(
    'chuvash', 'Chuvash State University (Medical Faculty)', 'Cheboksary, Russia', 
    275000, 28000, 'Super Budget', 
    'https://images.unsplash.com/photo-1517486808906-6ca8b3f04846?auto=format&fit=crop&w=600&q=80',
    TRUE, TRUE, 1967, 6.0,
    'One of the cleanest and safest cities in Russia, featuring low living costs and recognized medical faculty.'
),
(
    'dagestan', 'Dagestan State Medical University', 'Makhachkala, Russia', 
    260000, 25000, 'Lowest Budget', 
    'https://images.unsplash.com/photo-1541339907198-e08756dedf3f?auto=format&fit=crop&w=600&q=80',
    TRUE, TRUE, 1932, 6.0,
    'Most cost-effective government medical university in Russia with strong surgical and clinical training.'
),
(
    'izhevsk', 'Izhevsk State Medical Academy', 'Izhevsk, Russia', 
    325000, 34000, 'Indian Community Favorite', 
    'https://images.unsplash.com/photo-1523240795612-9a054b0db644?auto=format&fit=crop&w=600&q=80',
    TRUE, TRUE, 1933, 6.0,
    'Over 1000+ Indian students, Indian food mess on campus, and experienced professors delivering English-medium MBBS.'
),
(
    'kuban', 'Kuban State Medical University', 'Krasnodar, Russia', 
    390000, 45000, 'Warmest South', 
    'https://images.unsplash.com/photo-1562774053-701939374585?auto=format&fit=crop&w=600&q=80',
    TRUE, TRUE, 1920, 6.0,
    'Located in sunny Krasnodar near the Black Sea, known for warm winters and premier surgical facilities.'
),
(
    'northern', 'Northern State Medical University', 'Arkhangelsk, Russia', 
    345000, 38000, 'International Heritage', 
    'https://images.unsplash.com/photo-1519452635265-7b1fbfd1e4e0?auto=format&fit=crop&w=600&q=80',
    TRUE, TRUE, 1932, 6.0,
    'One of the first universities in Russia to train international students in English, highly reputable alumni network.'
),
(
    'pacific', 'Pacific State Medical University', 'Vladivostok, Russia', 
    380000, 40000, 'Maritime Hub', 
    'https://images.unsplash.com/photo-1516549655169-df83a0774514?auto=format&fit=crop&w=600&q=80',
    TRUE, TRUE, 1958, 6.0,
    'Leading medical training center of the Russian Pacific coast with specialized hyperbaric and clinical centers.'
),
(
    'perm', 'Perm State Medical University', 'Perm, Russia', 
    370000, 42000, 'Academic Leader', 
    'https://images.unsplash.com/photo-1582719508461-905c673771fd?auto=format&fit=crop&w=600&q=80',
    TRUE, TRUE, 1916, 6.0,
    'Renowned for clinical diagnostics, holding numerous patents and active student exchange programs.'
),
(
    'pskov', 'Pskov State University (Medical Faculty)', 'Pskov, Russia', 
    290000, 30000, 'EU Border Modern', 
    'https://images.unsplash.com/photo-1576091160399-112ba8d25d1d?auto=format&fit=crop&w=600&q=80',
    TRUE, TRUE, 2011, 6.0,
    'Located near the European border, featuring brand-new simulation clinics, smart classrooms, and Indian dining.'
),
(
    'tula', 'Tula State University (Medical Institute)', 'Tula, Russia', 
    335000, 35000, '2 Hrs from Moscow', 
    'https://images.unsplash.com/photo-1546410531-bb4caa6b424d?auto=format&fit=crop&w=600&q=80',
    TRUE, TRUE, 1930, 6.0,
    'Just 2 hours direct train from Moscow, providing convenient travel and well-equipped clinical teaching hospitals.'
),
(
    'tyumen', 'Tyumen State Medical University', 'Tyumen, Russia', 
    360000, 38000, 'High-Tech Center', 
    'https://images.unsplash.com/photo-1571260899304-425eee4c7efc?auto=format&fit=crop&w=600&q=80',
    TRUE, TRUE, 1963, 6.0,
    'Ultra-modern robotic and surgical simulation hospital units in one of Russia''s most prosperous cities.'
),
(
    'ulyanovsk', 'Ulyanovsk State University (Medical Faculty)', 'Ulyanovsk, Russia', 
    310000, 32000, 'Volga Research Hub', 
    'https://images.unsplash.com/photo-1564981797816-1043664bf78d?auto=format&fit=crop&w=600&q=80',
    TRUE, TRUE, 1988, 6.0,
    'Large government campus with English-medium curriculum, comfortable student dormitories, and Indian food options.'
),
(
    'mordovia', 'Mordovia State University (Medical Faculty)', 'Saransk, Russia', 
    295000, 30000, 'FIFA Host Infrastructure', 
    'https://images.unsplash.com/photo-1524178232363-1fb2b075b655?auto=format&fit=crop&w=600&q=80',
    TRUE, TRUE, 1957, 6.0,
    'Benefited from modern FIFA World Cup infrastructure, clean student hostels, and affordable tuition fees.'
)
ON CONFLICT (id) DO NOTHING;
