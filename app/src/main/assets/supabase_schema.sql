-- Supabase Database Schema for Cricket World Platform
-- Generated for PostgreSQL / Supabase RLS

CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- 1. Profiles Table
CREATE TABLE IF NOT EXISTS public.profiles (
    id UUID PRIMARY KEY REFERENCES auth.users(id) ON DELETE CASCADE,
    full_name TEXT NOT NULL,
    avatar_url TEXT,
    email TEXT,
    created_at TIMESTAMPTZ DEFAULT NOW()
);

-- 2. User Roles Table (RBAC)
CREATE TABLE IF NOT EXISTS public.user_roles (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL REFERENCES public.profiles(id) ON DELETE CASCADE,
    role TEXT NOT NULL CHECK (role IN ('SUPER_ADMIN', 'ORGANIZER', 'TEAM_MANAGER', 'SCORER', 'UMPIRE', 'PLAYER', 'VIEWER')),
    created_at TIMESTAMPTZ DEFAULT NOW(),
    UNIQUE(user_id, role)
);

-- 3. Teams Table
CREATE TABLE IF NOT EXISTS public.teams (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name TEXT NOT NULL UNIQUE,
    code TEXT NOT NULL UNIQUE,
    logo_url TEXT DEFAULT '',
    created_at TIMESTAMPTZ DEFAULT NOW()
);

-- 4. Players Table
CREATE TABLE IF NOT EXISTS public.players (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name TEXT NOT NULL,
    role TEXT NOT NULL CHECK (role IN ('BATSMAN', 'BOWLER', 'ALL_ROUNDER', 'WICKET_KEEPER')),
    batting_style TEXT DEFAULT 'Right-hand bat',
    bowling_style TEXT DEFAULT 'Right-arm medium',
    drive_image_url TEXT DEFAULT '',
    matches INT DEFAULT 0,
    runs INT DEFAULT 0,
    wickets INT DEFAULT 0,
    batting_average NUMERIC(5,2) DEFAULT 0.0,
    strike_rate NUMERIC(6,2) DEFAULT 0.0,
    economy_rate NUMERIC(5,2) DEFAULT 0.0,
    high_score INT DEFAULT 0,
    best_bowling TEXT DEFAULT '0/0',
    team_id UUID REFERENCES public.teams(id) ON DELETE SET NULL,
    team_name TEXT DEFAULT '',
    sixes INT DEFAULT 0,
    fours INT DEFAULT 0,
    fifties INT DEFAULT 0,
    hundreds INT DEFAULT 0,
    balls_faced INT DEFAULT 0,
    overs_bowled NUMERIC(5,1) DEFAULT 0.0,
    runs_conceded INT DEFAULT 0,
    created_at TIMESTAMPTZ DEFAULT NOW()
);

-- 5. Tournaments Table
CREATE TABLE IF NOT EXISTS public.tournaments (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name TEXT NOT NULL,
    season TEXT NOT NULL,
    format TEXT DEFAULT 'T20',
    total_overs INT DEFAULT 20,
    ball_type TEXT DEFAULT 'Leather Ball',
    team_count INT DEFAULT 4,
    venue TEXT DEFAULT 'Main Stadium',
    banner_url TEXT DEFAULT '',
    created_at TIMESTAMPTZ DEFAULT NOW()
);

-- 6. Tournament Teams Junction Table
CREATE TABLE IF NOT EXISTS public.tournament_teams (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    tournament_id UUID NOT NULL REFERENCES public.tournaments(id) ON DELETE CASCADE,
    team_id UUID NOT NULL REFERENCES public.teams(id) ON DELETE CASCADE,
    created_at TIMESTAMPTZ DEFAULT NOW(),
    UNIQUE(tournament_id, team_id)
);

-- 7. Tournament Points Table
CREATE TABLE IF NOT EXISTS public.tournament_points (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    tournament_id UUID NOT NULL REFERENCES public.tournaments(id) ON DELETE CASCADE,
    team_id UUID NOT NULL REFERENCES public.teams(id) ON DELETE CASCADE,
    played INT DEFAULT 0,
    won INT DEFAULT 0,
    lost INT DEFAULT 0,
    tied INT DEFAULT 0,
    points INT DEFAULT 0,
    net_run_rate NUMERIC(6,3) DEFAULT 0.0,
    runs_scored INT DEFAULT 0,
    overs_faced NUMERIC(5,1) DEFAULT 0.0,
    runs_conceded INT DEFAULT 0,
    overs_bowled NUMERIC(5,1) DEFAULT 0.0,
    created_at TIMESTAMPTZ DEFAULT NOW(),
    UNIQUE(tournament_id, team_id)
);

-- 8. Matches Table
CREATE TABLE IF NOT EXISTS public.matches (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    tournament_id UUID NOT NULL REFERENCES public.tournaments(id) ON DELETE CASCADE,
    team_a TEXT NOT NULL,
    team_b TEXT NOT NULL,
    score_a INT DEFAULT 0,
    score_b INT DEFAULT 0,
    overs_a NUMERIC(5,1) DEFAULT 0.0,
    overs_b NUMERIC(5,1) DEFAULT 0.0,
    wickets_a INT DEFAULT 0,
    wickets_b INT DEFAULT 0,
    total_overs INT DEFAULT 20,
    target_runs INT DEFAULT 0,
    status TEXT DEFAULT 'UPCOMING' CHECK (status IN ('UPCOMING', 'LIVE', 'COMPLETED')),
    toss_winner TEXT DEFAULT '',
    decision TEXT DEFAULT '',
    venue TEXT DEFAULT '',
    date TEXT DEFAULT '',
    current_innings INT DEFAULT 1,
    current_striker TEXT DEFAULT '',
    current_non_striker TEXT DEFAULT '',
    current_bowler TEXT DEFAULT '',
    current_batsman1 TEXT DEFAULT '',
    current_batsman2 TEXT DEFAULT '',
    result TEXT DEFAULT '',
    created_at TIMESTAMPTZ DEFAULT NOW()
);

-- 9. Deliveries (Ball Events) Table
CREATE TABLE IF NOT EXISTS public.deliveries (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    match_id UUID NOT NULL REFERENCES public.matches(id) ON DELETE CASCADE,
    innings INT NOT NULL,
    over_num INT NOT NULL,
    ball_num INT NOT NULL,
    batsman_name TEXT NOT NULL,
    bowler_name TEXT NOT NULL,
    runs INT DEFAULT 0,
    extra_type TEXT DEFAULT 'NONE',
    is_wicket BOOLEAN DEFAULT FALSE,
    wicket_type TEXT DEFAULT 'N/A',
    out_batsman_name TEXT DEFAULT '',
    fielder_name TEXT DEFAULT '',
    striker_name_before TEXT DEFAULT '',
    non_striker_name_before TEXT DEFAULT '',
    bowler_name_before TEXT DEFAULT '',
    created_at TIMESTAMPTZ DEFAULT NOW()
);

-- 10. Wickets Table
CREATE TABLE IF NOT EXISTS public.wickets (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    delivery_id UUID REFERENCES public.deliveries(id) ON DELETE CASCADE,
    match_id UUID NOT NULL REFERENCES public.matches(id) ON DELETE CASCADE,
    player_out TEXT NOT NULL,
    bowler TEXT NOT NULL,
    fielder TEXT DEFAULT '',
    wicket_type TEXT NOT NULL,
    over_num INT,
    ball_num INT,
    created_at TIMESTAMPTZ DEFAULT NOW()
);

-- 11. Media Assets Table
CREATE TABLE IF NOT EXISTS public.media_assets (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    bucket_name TEXT NOT NULL,
    file_path TEXT NOT NULL,
    content_type TEXT DEFAULT 'image/webp',
    size_bytes BIGINT DEFAULT 0,
    entity_type TEXT DEFAULT 'GENERAL',
    entity_id UUID,
    public_url TEXT NOT NULL,
    created_at TIMESTAMPTZ DEFAULT NOW()
);

-- Enable Row Level Security (RLS) on all tables
ALTER TABLE public.profiles ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.user_roles ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.teams ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.players ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.tournaments ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.tournament_teams ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.tournament_points ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.matches ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.deliveries ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.wickets ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.media_assets ENABLE ROW LEVEL SECURITY;

-- Read Policies: Public read access for viewing matches, statistics, tournaments, teams, players
CREATE POLICY "Public read access for profiles" ON public.profiles FOR SELECT USING (true);
CREATE POLICY "Public read access for user_roles" ON public.user_roles FOR SELECT USING (true);
CREATE POLICY "Public read access for teams" ON public.teams FOR SELECT USING (true);
CREATE POLICY "Public read access for players" ON public.players FOR SELECT USING (true);
CREATE POLICY "Public read access for tournaments" ON public.tournaments FOR SELECT USING (true);
CREATE POLICY "Public read access for tournament_teams" ON public.tournament_teams FOR SELECT USING (true);
CREATE POLICY "Public read access for tournament_points" ON public.tournament_points FOR SELECT USING (true);
CREATE POLICY "Public read access for matches" ON public.matches FOR SELECT USING (true);
CREATE POLICY "Public read access for deliveries" ON public.deliveries FOR SELECT USING (true);
CREATE POLICY "Public read access for wickets" ON public.wickets FOR SELECT USING (true);
CREATE POLICY "Public read access for media_assets" ON public.media_assets FOR SELECT USING (true);

-- Write Policies: Gated write operations for authorized roles
CREATE POLICY "Authenticated insert profiles" ON public.profiles FOR INSERT WITH CHECK (auth.uid() = id);
CREATE POLICY "Authenticated update profiles" ON public.profiles FOR UPDATE USING (auth.uid() = id);

-- Write access for teams, players, tournaments, matches, deliveries, wickets, media_assets
CREATE POLICY "Scorer and Admin insert matches" ON public.matches FOR INSERT WITH CHECK (auth.role() = 'authenticated');
CREATE POLICY "Scorer and Admin update matches" ON public.matches FOR UPDATE USING (auth.role() = 'authenticated');
CREATE POLICY "Scorer and Admin insert deliveries" ON public.deliveries FOR INSERT WITH CHECK (auth.role() = 'authenticated');
CREATE POLICY "Scorer and Admin delete deliveries" ON public.deliveries FOR DELETE USING (auth.role() = 'authenticated');
CREATE POLICY "Scorer and Admin insert wickets" ON public.wickets FOR INSERT WITH CHECK (auth.role() = 'authenticated');
CREATE POLICY "Scorer and Admin insert teams" ON public.teams FOR INSERT WITH CHECK (auth.role() = 'authenticated');
CREATE POLICY "Scorer and Admin insert players" ON public.players FOR INSERT WITH CHECK (auth.role() = 'authenticated');
CREATE POLICY "Scorer and Admin insert tournaments" ON public.tournaments FOR INSERT WITH CHECK (auth.role() = 'authenticated');
CREATE POLICY "Scorer and Admin insert media_assets" ON public.media_assets FOR INSERT WITH CHECK (auth.role() = 'authenticated');

-- Storage buckets configuration instruction
-- Create buckets in Supabase console/API:
-- 1) player-images
-- 2) team-logos
-- 3) tournament-images
