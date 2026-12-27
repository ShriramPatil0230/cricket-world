# Project Plan

Online Cricket tournament, Score app with all players details. Use supabase as db and google drive for image storage

## Project Brief

# Project Brief: Cricket World

## Features
1. **Live Match & Tournament Scorecard**: Real-time score updates for ongoing tournament matches, including ball-by-ball details, run rate, overs, and match summary.
2. **Player Directory & Detailed Profiles**: Comprehensive player profiles displaying career statistics (runs, wickets, strike rate, economy rate) and player images.
3. **Tournament Schedules & Points Table**: Fixture schedules for upcoming matches, match results history, and live-updated tournament standings.
4. **Match Management & Score Input**: Real-time scoring interface for match officials/admins to record balls, runs, wickets, and match events.

## High-Level Technical Stack
- **Language**: Kotlin
- **UI Framework**: Jetpack Compose
- **Navigation**: Jetpack Navigation 3 (State-driven)
- **Adaptive Layouts**: Compose Material Adaptive library
- **Asynchronous & Reactive Programming**: Kotlin Coroutines & Flow
- **Database & Backend**: Supabase (PostgreSQL, Realtime Subscriptions, Authentication)
- **Image Storage**: Google Drive API (for player photos and tournament asset storage)

## Implementation Steps

### Task_1_SetupBackendAndData: Implement Supabase client setup, Google Drive API integration for image retrieval, data models (Match, Player, Tournament, BallByBall), and repository classes for fetching matches, player details, tournament schedule, points table, and real-time match scoring.
- **Status:** COMPLETED
- **Updates:** Implemented Supabase repository with demo fallback, Google Drive image helper, data models (Player, Match, Tournament, BallEvent, PointsTableEntry), and confirmed build success.
- **Acceptance Criteria:**
  - Supabase and Google Drive API integration set up with valid keys
  - Data models and repositories for Match, Player, Tournament, and Scoring created
  - Build passes

### Task_2_PlayerDirectoryAndTournamentUI: Develop Jetpack Compose screens for Player Directory & Detailed Profiles (career stats, player photo loading via Google Drive/Supabase) and Tournament Schedules & Points Table (fixture list, match history, standings).
- **Status:** COMPLETED
- **Updates:** PlayerDirectoryScreen (search, role filter, Google Drive photo display via Coil, full stats dialog) and TournamentsScreen (points table, fixtures tab, tournament selector) are fully built and wired in MainActivity navigation. Build passes.
- **Acceptance Criteria:**
  - Player Directory and Profile screens display stats and images
  - Tournament Schedule and Points Table screens render fixtures and standings
  - Navigation between screens works smoothly
  - Build passes

### Task_3_LiveScorecardAndScoringInputUI: Implement Live Match Scorecard screen with real-time updates (ball-by-ball details, overs, run rate, summary) and Match Management / Admin Score Input interface to record runs, wickets, and match events synced with Supabase backend.
- **Status:** COMPLETED
- **Updates:** LiveMatchesScreen (real-time scorecard, CRR/RRR, ball-by-ball timeline, detailed stats) and LiveScorerScreen (runs +0..+6, extras, wickets, over transitions synced via ViewModel) are fully built and integrated. Build passes.
- **Acceptance Criteria:**
  - Live Match Scorecard updates real-time score, overs, and ball-by-ball stats
  - Match scoring interface allows recording runs, wickets, and events
  - Realtime sync between score input and scorecard works
  - Build passes
- **Duration:** N/A

### Task_4_RunAndVerify: Perform final UI polish, handle app icons/branding, and run complete app verification. Instruct critic_agent to verify application stability (no crashes), confirm alignment with user requirements, and report critical UI issues.
- **Status:** IN_PROGRESS
- **Acceptance Criteria:**
  - Make sure all existing tests pass
  - Build pass
  - App does not crash
  - All user requirements and features verified end-to-end
- **StartTime:** 2026-12-19 12:31:59 IST

