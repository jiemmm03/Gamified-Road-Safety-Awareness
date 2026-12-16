# RoadSafe AI — Deep System Feature & Architecture Audit
**Municipality of Dagami, Leyte · Road Safety Awareness, Traffic Rule Education, and Driver Decision-Making System**
*Document Version: 4.2.0 | Audit Date: December 2026 | System Status: Production Ready, Full Mobile Parity & Operational*

---

## 📌 Executive Summary

This document provides an exhaustive, line-by-line architectural and functional audit of the **RoadSafe AI** platform. The system is engineered as an enterprise-grade native **Android mobile driver education, traffic rule compliance, educational mastery, real-time administrative monitoring, central configuration control, and live activity logging platform** purpose-built for the **Municipality of Dagami, Leyte** in coordination with the Philippine National Police (PNP) Dagami Municipal Police Station (MPS) and the Land Transportation Office (LTO).

### Primary System Subsystems:
1. **Android Mobile Application (`/app`)**: Built with **Kotlin 2.0 & Jetpack Compose (Material 3)**, utilizing an **Offline-First Architecture** with **Room SQLite v8** for local persistence and real-time bidirectional synchronization with **Google Cloud Firestore**. Features unified design tokens, smart question/answer randomization, dual user/admin dashboards, an offline AI driving tutor, 60 Knowledge Levels, and an official 60-question LTO road signage curriculum.
2. **Mobile Admin & Super Admin Command Center**: Fully integrated into the native Android application with complete role-based governance (Learner, Admin/Traffic Officer, and Executive Super Administrator). Includes User Management, Curriculum/Module Management, Question Bank, Knowledge Levels 1–60, Hazard Decision Simulations, Answer Review, and System Control Center.
3. **Cloud Infrastructure & Backend Services**: Real-time **Google Cloud Firestore NoSQL Database**, **Firebase Authentication**, security rules (`firestore.rules`), and an automated **GitHub Actions CI/CD release pipeline**.

---

## 🔒 System Upgrades & Security Hardening (v4.2.0 — December 2026)

1. **First-Person Photorealistic 3D Driving Simulation Videos (`60 MP4 Assets`)**:
   - Upgraded all 20 Dagami, Leyte simulation scenarios (`sim_01`–`sim_20`, `Proper Maneuver` & `What Went Wrong` variants) in `app/src/main/assets/demonstrations/` to `1280×720`, `30 FPS` H.264 first-person driver-cockpit POV with live OEM gauges, rotating steering wheel & hands, live rearview/side mirrors, and Philippine road/traffic environments.
   - Updated `Media3SimulationVideoPlayer.kt`, `DrivingDemoPlayer.kt`, and `DrivingDemoRepository.kt` (`_v8.mp4` cache invalidation) so captions render below the unobstructed 16:9 viewport and play exclusively in the Simulation module on incorrect answers.
2. **Guaranteed `FirebaseApp` Initialization & Crash-Safe Listeners**:
   - Added `RoadSafeApplication.kt` and `FirebaseInitializer.kt` with `FirebaseOptions` fallback from `R.string` (`google_app_id`, `google_api_key`, `project_id`, `google_storage_bucket`, `gcm_defaultSenderId`), plus `try/catch` guards across all Firestore `callbackFlow` listeners in `FirebaseSyncManager.kt`.
3. **Screenshot & Screen-Recording Protection (`FLAG_SECURE`)**:
   - Added `ScreenCaptureProtectionManager.kt` and integrated `ScreenCaptureProtectionEffect` into `RoadSafetyApp.kt` for all Quiz, Assessment, Simulation, and Results/Review routes (`quiz_taking`, `assessment`, `knowledge_levels`, `simulation`, `feedback`, `module_summary`, `module_review`), along with `SecureDialogWindowEffect` on `DrivingDemoDialog.kt`, `Media3SimulationVideoPlayer.kt`, and `DrivingDemoPlayer.kt`.

---

## 🏗️ System Architecture & Technology Stack

```mermaid
graph TD
    subgraph "Mobile Client (Android - Kotlin 2.0 / Jetpack Compose M3)"
        MA[Jetpack Compose UI & Focus Engine]
        DS[Unified Design System & Shape Tokens]
        AM[Auth & Hashed RBAC Manager]
        UD[Optimized 7-Section User Dashboard]
        AD[Optimized 7-Section Admin Dashboard]
        QRE[Smart Quiz Randomization Engine]
        LTO[60 Official LTO Signage Exam Subsystem]
        GE[Gamification & XP Engine]
        CFG[AppConfig Real-Time Policy Engine]
        LANG[Session-Exclusive Language Selector]
        AIT[Local AI Tutor v2.1 Legal Engine]
        SIM[Hazard Simulation Engine]
        AUD[Audit & Security Logger]
        ROOM[(Room SQLite Database v7)]
        FSM[Firebase Sync Manager]
        
        MA --> DS
        DS --> UD & AD
        MA --> AM & GE & CFG & LANG & AIT & SIM & QRE & LTO
        AM & GE & SIM & AUD & LANG & QRE & LTO --> ROOM
        ROOM -. Offline-First Sync .-> FSM
        CFG <-- Real-time AppConfig Stream -- FSM
        AIT -- syncAiInteraction --> FSM
    end

    subgraph "Cloud Backend (Google Firebase Infrastructure)"
        FSTORE[(Cloud Firestore NoSQL)]
        FAUTH[Firebase Authentication]
        FHOST[Firebase Hosting - roadsafedrive.com]
        FSM <--> FSTORE
        FSM --> FAUTH
    end

    subgraph "Web Command Center (Admin Portal - roadsafedrive.com)"
        WD[Admin Web Dashboard & SPA Router]
        WDUAL[Dual-Portal Mode: Admin / Learner Simulation]
        WCH[Chart.js Telemetry & Safety Analytics]
        WM[User & Demographic Fleet Management]
        WCC[Mobile App Configuration & Control Center]
        WRST[Global & 1-Click Driver Reset Engine]
        WAI[AI Activity Feed & Telemetry]
        WQR[High-Res APK QR Code Distributor]
        WD --> FSTORE
        WDUAL --> WD
        WRST -- SetOptions.merge Batch Reset --> FSTORE
        WCC -- Set AppConfig & Audit Logs --> FSTORE
        FHOST --> WD
    end
```

| Subsystem | Core Technologies | Primary Role |
| :--- | :--- | :--- |
| **Mobile App Frontend** | Kotlin 2.0, Jetpack Compose, Material 3, Coroutines, StateFlow | Learner & Traffic Officer mobile client with dynamic HUD, dual dashboards & focus mode |
| **Mobile Design System** | `Shape.kt`, `Color.kt`, `Dimens.kt`, `AppComponents.kt` | Unified 16dp card tokens, 4dp spatial grid, high-contrast palette, and streamlined top bars |
| **Mobile App Persistence** | Android Jetpack Room v7 (SQLite ORM with Migration 6→7), KSP | Offline-first local data storage, randomized exam tracking & session language persistence |
| **Randomization Engine** | `QuizRandomizationEngine.kt`, Fisher-Yates Shuffle Algorithm | Dynamic shuffling of questions and choices with strict language separation & original index tracking |
| **Mobile Policy Engine** | StateFlow, Real-Time Firestore Document Snapshot (`system_settings/app_config`) | Live enforcement of administrative thresholds, passing scores, limits, timers & randomization flags |
| **Mobile AI Engine** | Deterministic Knowledge-Base, Intent Matching, Bilingual EN/FIL, On-Topic Guard | Instant, zero-latency offline AI coaching grounded in R.A. 4136, 10913, 10586, 10666, and 8750 |
| **LTO Exam Subsystem** | `LtoDrivingQuizApp.kt`, 60 Official Road Sign Vector Graphics | Authoritative 60-question Philippine road sign licensing examination & comprehensive review |
| **Admin Web Frontend** | HTML5, CSS3 Glassmorphism, Vanilla JavaScript, Chart.js 4.4 | Real-time administrative operations, dual-portal simulation & 12-section control center |
| **Web SPA Routing** | HTML5 History API (`pushState`, `popstate`), Clean URL Mappings | Single-Page Application navigation without page reloads |
| **Reset & Governance** | `FirebaseSyncManager.kt`, Web Command Center Tab 6 & 10 | Global ranking reset and 1-click individual driver XP reset with tamper-evident audit logging |
| **Cloud Backend** | Firebase Firestore, Firebase Authentication, Firebase Hosting | Cloud data aggregation, telemetry & live system configuration |
| **CI/CD & Automation** | GitHub Actions, Gradle 8.11, Android SDK Build Tools | Automated 27.6 MB release APK compilation and cloud deployment |

---

## 📱 Detailed Feature Audit: Android Mobile Application

### 1. Authentication, Security & Role-Based Access Control (RBAC)
- **Local Hashed Credential Store**: Passwords are secure-hashed using **SHA-256 and salt** via `AuthManager.kt`, preventing plaintext storage in memory or disk.
- **Granular Role Hierarchy**:
  - `USER`: Regular drivers, student permit applicants, and local citizens.
  - `ADMIN`: Traffic management officers, municipal administrators, and PNP personnel.
  - `SUPER_ADMIN`: Dagami MPS Chief of Police / System Super Administrators.
- **Permission Matrix (`Permission.kt`)**:
  - Citizen / Driver: `VIEW_DASHBOARD`, `LAUNCH_SIMULATION`, `VIEW_ASSESSMENT`, `VIEW_GAMIFICATION`, `VIEW_ANALYTICS`, `VIEW_PROFILE`.
  - Officer / Admin: `VIEW_ADMIN_PANEL`, `MANAGE_USERS`, `MANAGE_CONTENT`, `VIEW_SYSTEM_OVERVIEW`, `VIEW_AUDIT_LOGS`, `RESET_DATA`.
- **Session Persistence**: Biometric and "Remember Me" credential cache with automatic re-authentication upon cold start.
- **Demographic Profiles**: Tracks Full Name, Username, Age, Gender (Male/Female), Contact Number, and Device Metadata.
- **Account Security Center (`AccountSecurityScreen.kt`)**: Password alteration, active session inspection, security health status, and device fingerprints.

---

### 2. Session-Exclusive Bilingual Language Selector
- **Strict Session Boundary**:
  - Displayed **only** immediately before starting a Quiz, Assessment, or Simulation session.
  - **Standard User Flow**: `Module/Quiz Details` → `Select Language` → `Start` → `Active Assessment`.
  - **General UI Untouched**: Dashboard, Profile, Module reading content, Settings, and Admin panels remain completely standard.
- **Interactive Bilingual Options**:
  - `[ 🇬🇧 English ]`
  - `[ 🇵🇭 Filipino / Tagalog ]`
  - Requires explicit language selection before the **Start** button activates.
- **Clean Separation Without Cross-Contamination**:
  - Question prompts (`questionFil`), choices (`optionsFil`), HUD badges (`"Tanong X / Y"`, `"Natitirang Oras: Xs"`, `"Puntos: X XP"`), and legal review explanations are completely isolated per language selection.
- **Database & Telemetry Tracking**: Stored in SQLite Room v7 under `quiz_attempts.selected_language` and synced to Cloud Firestore.

---

### 3. Driver Assessment & Dynamic Examination Engine
- **Extensive Verified Question Repository (`QuizData.kt`)**:
  - **Easy Questions (🟢)**: Road safety fundamentals, traffic signs, pavement markings, seat belts, and basic right-of-way.
  - **Medium Questions (🟡)**: Lane discipline, wet road driving, overtaking protocols, blind spots, and roundabouts.
  - **Hard Questions (🔴)**: Complex intersections, mechanical failures, hazard perception, skid recovery, and RA 4136 / RA 10586 legal mandates.
- **Dynamic Configuration Enforcement (`AppConfig.kt`)**:
  - **Configurable Pass Scores**: Dynamically reflects admin passing threshold (e.g. 70%, 75%, 80%).
  - **Attempt Limits**: Enforces 1, 2, 3, 5, or Unlimited attempts with an intuitive lock screen when exceeded.
  - **Per-Question Countdown Timer**: Real-time HUD countdown (15s, 20s, 30s, 60s, or Untimed).
  - **Randomization Integration**: Shuffles questions and answer choices dynamically via `QuizRandomizationEngine`.
  - **Minimum Score for XP**: Prevents XP grinding if the score is below the configured threshold.
  - **Retake Policy**: Dynamically enables or locks retakes according to municipal administrative policy.
- **Combo & Streak Multipliers**: Up to $2.5\times$ multiplier for consecutive correct answers.
- **Answer Review & Explanations (`ModuleReviewScreen.kt`, `AdminAnswerReviewScreen.kt`)**: Post-test review displaying the exact legal basis and defensive driving rationale.

---

### 4. Smart Question & Answer Randomization Engine (`QuizRandomizationEngine.kt`)
- **Fisher-Yates Question Shuffling**:
  - When administrative policy `randomizeQuestions` is enabled, question order is dynamically randomized on session initiation.
  - Preserves question metadata, difficulty distribution, and unique identifiers.
- **Option / Choice Shuffling with Accurate Index Remapping**:
  - When `randomizeChoices` is enabled, choices A, B, C, D are randomized per question.
  - Automatically recalculates and remaps the `correctAnswerIndex` so grading, scoring, and post-quiz answer reviews remain 100% accurate.
- **Bilingual Option Mapping**:
  - Randomizes English options (`options`) and Tagalog options (`optionsFil`) in identical lockstep permutations, preventing mismatched language alignments.
- **Unit Test Coverage (`QuizRandomizationEngineTest.kt`)**:
  - Verified with 84 lines of automated unit tests validating permutation entropy, correct answer preservation, and edge cases.

---

### 5. Official LTO Road Signage Quiz Subsystem (`LtoDrivingQuizApp.kt`)
- **60 Official Philippine Road Sign Questions (`LtoQuizDatabase.kt`)**:
  - Structured evenly across **20 Easy**, **20 Medium**, and **20 Hard** questions.
  - Grounded directly in official **Land Transportation Office (LTO)** and **DPWH Road Signage Standards**.
- **Vector-Based Graphic Signage Integration**:
  - High-resolution vector road signage icons (Regulatory, Warning, Informative, Expressway Signs).
  - Visual display directly embedded in question cards for realistic driver license exam simulation.
- **Four Dedicated Licensing Subsystem Screens**:
  - `LtoHomeScreen.kt`: Category selection, exam guidelines, and passing criteria overview.
  - `LtoQuizScreen.kt`: Clean, distraction-free examination view with road sign graphic HUD and timer.
  - `LtoResultsScreen.kt`: Official pass/fail badge, percentage breakdown, and performance rating.
  - `LtoReviewScreen.kt`: Complete item-by-item answer inspection with visual signage icons and legal explanations.

---

### 6. Visual Driving Hazard Simulation Engine
- **20 Interactive Situational Scenarios (`ChatScenarios.kt`, `SimulationLocalization.kt`)**:
  - Scenarios 01–05: Easy (Pedestrians, yellow light dilemma, school zones, stop signs, basic turns).
  - Scenarios 06–15: Medium (Tailgating, wet roads, heavy braking, overtaking trucks, jaywalkers, night glare).
  - Scenarios 16–20: Hard (Brake failure on downhill, hydroplaning, emergency ambulance yield, blind curves).
- **Dynamic Environmental Telemetry**:
  - Weather simulation: `Clear Daylight`, `Heavy Monsoon Rain`, `Dense Night Fog`, `Wet Asphalt`.
  - Road grip reduction metrics ($0\%$ to $35\%$ friction loss).
- **Consequence Tiers**:
  - `PERFECT_SIMULATION`: Optimal defensive action ($+100\text{ XP}$).
  - `SAFE_DECISION`: Acceptable legal action ($+75\text{ XP}$).
  - `MODERATE_RISK`: Hazard potential warning ($0\text{ XP}$).
  - `HIGH_RISK / CRITICAL`: Immediate collision or traffic violation simulation.
- **Timed Decision Loop** with visual pressure bar and full English / Filipino translation support.

---

### 7. Gamification, Leveling & XP Economy
- **Dynamic Leveling Curve (`XpManager.kt`, `GamificationEngine.kt`)**:
  - Level thresholds calculated from total XP with configurable curve and max level cap ($1\rightarrow 50$).
- **Daily Streak Engine**:
  - Tracks consecutive learning days, streak freezes, and configurable daily streak multipliers ($1.0\times$ to $2.0\times$).
- **Achievement & Medal Repository (`AchievementDefinitions.kt`)**:
  - 🏅 *First Step*, 🔥 *Hot Streak*, 📚 *Knowledge Seeker*, 🎯 *Perfect Driver*, 🏆 *Road Safety Champion*, ⭐ *Dedication Award*, 🌙 *Night Owl Driver*, etc.
- **Immutable XP Transaction Ledger (`XpHistoryEntity`)**: Records every single XP award with activity type, base XP, combo bonus, and applied multipliers.
- **Administrative Performance Reset Integration**:
  - Fully supports both **Global Leaderboard Reset** and **Individual Driver Reset (0 XP)** with real-time Room and Firestore synchronization.

---

### 8. Local AI Traffic Tutor ("RoadSafe AI" Coach) — v2.1
- **Deterministic Edge Intelligence (`AiTutorEngine.kt`)**:
  - 100% offline rule-based dialogue engine with zero API latency or cloud cost.
  - Interactive multi-turn dialogue modes: *Quiz Me*, *Practice Scenario*, *Explain a Topic*, *How am I doing?*, *Hint*.
- **Authoritative Philippine Traffic Law Grounding**:
  - Grounded in **R.A. 4136** (Land Transportation and Traffic Code).
  - Grounded in **R.A. 10913** (Anti-Distracted Driving Act).
  - Grounded in **R.A. 10586** (Anti-Drunk and Drugged Driving Act).
  - Grounded in **R.A. 10666** (Children's Safety on Motorcycles Act).
  - Grounded in **R.A. 8750** (Seat Belts Use Act of 1999).
  - DPWH Road Signs Manual and LTO Licensing Standards.
- **Structured Response Format (`ChatComponents.kt`)**:
  - **Answer Verdict**: Instant confirmation (✅ Correct / ❌ Incorrect).
  - **Legal Explanation**: Plain-language legal basis referencing Philippine law and road rules.
  - **Safety Tip**: Practical defensive driving advice for Philippine road conditions.
- **Bilingual Auto-Detection (EN / FIL)**:
  - Per-message automatic Filipino/Tagalog detection without requiring manual toggling.
- **On-Topic Guard**: Queries unrelated to road safety receive a respectful, educational bilingual redirect.
- **Firestore Sync**: Every AI interaction is synchronized to `ai_interactions` collection in real-time.

---

### 9. Complete Redesigned & Optimized User Dashboard (`DashboardScreen.kt`)
The Learner Dashboard is structured into **7 prioritized functional sections** engineered for cognitive clarity and driving progression:
1. **Welcome & Profile Header**:
   - Personalized driver greeting, rank insignia, total XP display, animated level progress, and active streak indicator.
2. **Learning Progress Overview**:
   - Comprehensive learning velocity card displaying completed modules, overall exam pass rate, and current driver mastery tier.
3. **Continue Learning CTA Card**:
   - Dynamic smart recommendation highlighting the next unfinished module or recommended assessment to take.
4. **Quick Access 2x2 Feature Grid**:
   - 📖 **Modules**: Direct shortcut to the comprehensive road safety curriculum.
   - 📝 **Quizzes**: Instant entry into randomized driver assessments.
   - 🚗 **Simulations**: One-tap access to 20 interactive hazard trials.
   - 🤖 **AI Tutor**: Real-time access to the offline RoadSafe AI coach.
5. **Compact Learning Statistics**:
   - Total questions answered, accuracy percentage, total study minutes, and perfect quiz count.
6. **Recent Learning Activity Feed**:
   - 3 most recent quiz or simulation attempts with timestamp, module name, score percentage, and pass/fail indicator.
7. **Achievement & Badge Preview**:
   - Carousel of earned and upcoming milestone badges with progress indicators.

---

### 10. Complete Redesigned & Optimized Admin Monitoring Dashboard (`AdminDashboardScreen.kt`)
The Municipal Traffic Officer & Administrator Dashboard is organized into **7 prioritized governance sections**:
1. **Admin Welcome & Operational Header**:
   - Active officer identity, Dagami MPS badge insignia, role chip (`ADMIN` / `SUPER_ADMIN`), and quick action buttons.
2. **Essential Dashboard Statistics (4 Primary KPI Cards)**:
   - 👥 **Total Registered Drivers**: Real-time count of active citizen accounts.
   - 👮 **Active Traffic Admins**: Verified administrative personnel count.
   - 📝 **Total Quizzes Completed**: System-wide examination volume.
   - ☁️ **Cloud Synchronization**: Real-time Firebase connection health and latency status.
3. **Recent User Activity Feed**:
   - Live stream of driver registrations, quiz submissions, and login events formatted in Asia/Manila Standard Time.
4. **Learner Performance Overview**:
   - Visual score breakdown with interactive **7 Days / 30 Days / All Time** filtering, system pass rate, and average score metrics.
5. **Users Needing Attention (Actionable Criteria)**:
   - Automated identification of struggling drivers who failed multiple consecutive quizzes or have scores below passing thresholds.
6. **Quick Management Actions (4-Hub Grid)**:
   - 👥 **User Management**: Driver directory, credentials, and role modifications.
   - 📚 **Curriculum Management**: Enable/disable educational modules and review content.
   - 🔍 **Answer Review Inspection**: Inspect itemized question attempts and answer patterns.
   - ⚙️ **Cloud Configuration**: Direct link to the central system policy engine.
7. **System Health & Cloud Synchronization**:
   - Room SQLite v7 status, Firestore snapshot health, and automated backup verification.

---

### 11. Modernized Material 3 Design System & Spatial Token Architecture
- **Centralized Shape Tokens (`Shape.kt`)**:
  - Unified `AppShapes` and `AppShapeTokens` enforcing strict component geometry across all screens:
    - Cards & Dialogs: Standardized **16dp** corner radius (`AppShapeTokens.Card`, `AppShapeTokens.Dialog`).
    - Buttons & Interactive Controls: Standardized **12dp** corner radius (`AppShapeTokens.Button`).
    - Chips, Badges & Pills: Standardized **8dp** corner radius (`AppShapeTokens.Chip`, `AppShapeTokens.Pill`).
- **Strict 4dp Spatial Grid (`Dimens.kt`)**:
  - Standardized margins and padding: `spacingTiny` (4dp), `spacingSmall` (8dp), `spacingMedium` (16dp), `spacingLarge` (24dp), `cardPadding` (16dp), `cardVerticalSpacing` (12dp).
- **Accessible Color System & Contrast Tokens (`Color.kt`, `Theme.kt`)**:
  - Official Philippine National Police (PNP) Navy Blue (`#0B1B3D`), Law Enforcement Gold (`#D4AF37`), Emerald Green (`#10B981`), and Traffic Warning Red (`#EF4444`).
  - High-contrast light and dark mode surfaces meeting WCAG 2.1 AA accessibility standards.
- **Streamlined Top Bars (`AppTopBar.kt`, `FocusTopBar.kt`)**:
  - Removed redundant decorative shield icons to declutter title areas and maximize readable content space.
- **Standardized Reusable State Components**:
  - `AppEmptyState`: Clean empty views with contextual illustration, description, and call-to-action.
  - `AppErrorState`: Clear error feedback with retry triggers.
  - `AppLoadingState`: Smooth Material 3 indeterminate progress indicators.

---

### 12. Complete Native Mobile Admin Command Parity (100% Web Feature Parity)
To ensure complete operational sovereignty directly from Android mobile devices without requiring desktop web access, all 12 Web Admin tabs and administrative workflows have been natively engineered into the Android client:

1. **Admin Management Command Hub (`AdminManagementScreen.kt`)**:
   - Redesigned from a basic 3-card menu into an 8-card responsive command matrix:
     - 👥 **User Management**: Driver directory, credential modification, account deactivation & deletion.
     - 📚 **Learning Modules**: Curriculum CRUD, multimedia management, and module toggles.
     - 📝 **Question Bank**: 60+ question bank, bilingual options, difficulty tags, and live CRUD.
     - 🚗 **Hazard Simulations**: 20 weather/grip scenarios with environmental telemetry and test launches.
     - 🏆 **Gamification & XP**: XP multipliers, streaks, ranks, and leaderboard governance.
     - 📋 **Answer Review**: Deep audit inspection of itemized quiz attempts and answer patterns.
     - 🤖 **AI Activity Feed**: Real-time Firestore stream of driver AI coaching queries and responses.
     - ⚙️ **System Control Center**: Passing scores, timers, attempt limits, maintenance mode, and app policies.

2. **Native Question Bank Management (`AdminQuestionManagementScreen.kt`)**:
   - Complete CRUD engine for road safety exam questions.
   - Filter by question category (Traffic Signs, Road Rules, Safe Driving, Emergency, etc.) and difficulty (Easy, Medium, Hard).
   - Full bilingual support (English and Filipino/Tagalog) for questions, choices, and explanations.
   - Create, edit, and delete questions with full audit logging and real-time Firestore synchronization.

3. **Hazard Simulation Management (`AdminSimulationManagementScreen.kt`)**:
   - Complete inventory and inspector for all 20 hazard decision trial scenarios.
   - Live telemetry inspects weather conditions, surface friction coefficients, braking distance multipliers, and visibility factors.
   - Direct "Test Trial" launch button allows administrators to execute and experience any simulation scenario on demand.

4. **Real-Time AI Activity Feed & Inspector (`AdminAiActivityScreen.kt`)**:
   - Real-time listener streaming driver queries from the Cloud Firestore `ai_interactions` collection.
   - Search by citizen username, user query, or AI response text.
   - Detailed Inspector Modal shows question timestamp, full user prompt, structured AI legal citation response, and driver feedback.

5. **Mobile System Settings & Control Center (`AdminSystemSettingsScreen.kt`)**:
   - Native mobile interface to manage central system configuration stored in `system_settings/app_config`.
   - 11 configuration sections: General System Settings, Assessment & Examination Engine, Timer & Attempt Policies, Gamification & XP Economy, System Maintenance Mode, AI Tutor Engine, Security & Session Timeouts, Cloud Sync Policies, Language Support, Notification Dispatcher, and Emergency Defaults.
   - Live synchronization broadcast to all active mobile clients upon saving.

6. **Super Admin Security & Role Governance (`SuperAdminSecurityScreen.kt`)**:
   - Restricted exclusively to the `SUPER_ADMIN` role (Chief of Police / Municipal Super Administrator).
   - Administrator Roster & Role Manager: Promote or demote users between `USER`, `ADMIN`, and `SUPER_ADMIN`.
   - Direct Admin Account Provisioning: Create verified administrator accounts with hashed credentials.
   - Emergency Municipal Operations: 1-click **Archive & Reset Municipal Leaderboard** and **Global Quiz Attempt Purge** with two-step confirmation dialogs and tamper-evident audit trails.

7. **Enhanced User & Module Management**:
   - `AdminUserManagementScreen.kt`: Direct in-app citizen registration, profile editing (display name, contact, age, gender), activation/deactivation, and soft/hard account deletion.
   - `AdminModuleManagementScreen.kt`: In-app module creation, rich description editing, image link attachment, active status toggling, and module deletion.

8. **Navigation & Architectural Routing Integration**:
   - `AppNavigationDrawer.kt`: Added dedicated "ADMINISTRATIVE CONTROL CENTER" section (System Control, Manage Gamification, AI Activity Feed, Reports) and "SUPER ADMIN GOVERNANCE" section for `SUPER_ADMIN`.
   - `RoadSafetyApp.kt`: Seamless back-stack routing and role-based permissions across all new admin destinations.

---

## 📱 Detailed Feature Audit: Native Mobile Admin & Super Admin Command Center

All administrative control, monitoring, and governance functions are fully integrated directly within the native Android Mobile Application, eliminating external web dependencies while providing complete feature parity for Municipal Administrators, Traffic Officers, and the Super Admin.

### 1. Unified Mobile Governance Architecture
- **Admin Command Center (`AdminDashboardScreen.kt`)**: Professional dashboard displaying real-time database records (Total registered learners, active users, assessment completion metrics, and recent activity).
- **Executive Super Admin Hub (`SuperAdminSecurityScreen.kt`)**: Dedicated to the `SUPER_ADMIN` role (Chief of Police / Municipal Executive) for officer promotion, role assignments, security overrides, and system audits.
- **Management Subsystems**:
  - `User Management` → Search, review, register, edit, activate/deactivate user accounts.
  - `Module Curriculum` → Manage road safety modules, lessons, and visibility.
  - `Official Question Bank` → Inspect official signage, text questions, and manage custom items.
  - `Knowledge Levels (1–60)` → Author 60 progressive levels, assign questions, and manage progression resets.
  - `Hazard Decision Trials` → Review 20 situational scenarios, friction loss, and test decisions.
  - `Answer Review` → Inspect individual submitted attempts and question answers.
  - `AI Activity Feed` → Live stream of driver AI coaching queries and topic telemetry.
  - `System Control Center` → Configure passing thresholds, timers, languages, and maintenance.

### 2. Mobile Command Center Capabilities:

| Tab | Feature Name | Description & Detailed Capabilities |
| :---: | :--- | :--- |
| **1** | **Dashboard** | Real-time telemetry cards (Active Users, Quizzes Taken, Average Safety Score, Active Devices) + Chart.js traffic performance analytics, recent activity ticker, and quick navigation cards. |
| **2** | **User Management** | Full user directory with live instant search, demographic metadata (gender, contact, registration date), online status indicators, role assignment (`USER`/`ADMIN`), multi-tab profile inspector, and driver account registration modal. |
| **3** | **Traffic Curriculum** | Topic modules management with real-time toggle to enable/disable mobile access via Firestore `system_settings/modules`, module creation/editing modal, and completion metrics. |
| **4** | **Driver Assessment Bank** | Comprehensive question repository with filtering by Easy/Medium/Hard, full answer review inspection, real-time attempt submission list, and custom question creator. |
| **5** | **Hazard Decision Trials** | 20 situational driving scenarios with weather details, road friction parameters, and live scenario trial launcher. |
| **6** | **Ranks & Leaderboard** | Municipality leaderboard ranking, badge unlocking rates, rank movement history, XP distribution metrics, **Admin-only Global Reset Rankings button with modal**, and **Individual Learner 1-Click "Reset Driver to 0 XP" button in Gamification Inspector**. |
| **7** | **AI Traffic Tutor Feed** | Real-time live feed of driver AI queries with EN/FIL language badge, topic classification, user ID, and timestamp. |
| **8** | **Device Fleet** | Real-time tracking of active Android devices, OS versions (Android 8.0 to Android 15), screen resolutions, and battery/connection statuses. |
| **9** | **Activity History** | Immutable authentication logs recording login timestamps, success/failure statuses, and device fingerprints. |
| **10** | **Safety Analytics** | Quiz performance charts by unique takers or total attempts, module filters, pass rate, average score strip, and global quiz performance reset capability. |
| **11** | **Security Audit Ledger** | High-risk event monitoring with tamper-evident audit trails and risk-level categorization. |
| **12** | **Mobile App Configuration & Control Center** | Central operational control center with 11 functional sections managing mobile app behavior, assessment thresholds, question/choice randomization toggles, gamification economy, language policies, and cloud synchronization. |

---

## ⚙️ Mobile App Configuration & Control Center (Tab 12 Breakdown)

Every control in Tab 12 is **100% functional and synced live** to connected mobile devices via Firestore document `system_settings/app_config`:

1. **Live Mobile App & System Status Card**:
   - Live cloud sync status, APK release (`v1.2.0 (27.6 MB)`), active driver count, maintenance mode badge, and last sync timestamp.
2. **Examination & Assessment Standards**:
   - Quiz passing score (%), Driver assessment passing score (%), Simulation passing score (%), Base quiz XP, Attempt limits, Per-question countdown timers, Min score for XP award, **Question order randomization toggle**, **Choice randomization toggle**, and Show correct answers toggle.
3. **Gamification & XP Economy**:
   - XP per module, XP per correct answer, XP per assessment, Max XP cap, Daily streak multiplier ($1.0\times$ to $2.0\times$), XP per level, Max driver level ($50$), and Leaderboard ranking criteria.
4. **Quiz & Assessment Language Control**:
   - English and Filipino language availability toggles, default pre-selected language (exclusive strictly to quiz/assessment sessions).
5. **Mobile App Configuration & Behavior**:
   - **System Maintenance Mode**: Locks mobile app module and exam access with custom administrative announcement.
   - Minimum required app version (`1.0.0`) and Force Update enforcement toggle.
   - Mobile in-app animations toggle.
   - Pinned dashboard broadcast announcement banner.
6. **Modules & Content Progression**:
   - Content version identifier (`v1.2.0-300Q`).
   - Require module reading before quiz & linear progression enforcement.
   - Individual module availability switches.
7. **User Sessions, Notifications & Security**:
   - Inactivity session timeout, multi-device login, master notifications toggle, daily quiz reminder, streak protection alerts, and achievement alerts.
   - Cloud sync frequency, admin auto-lock timeout, sensitive action re-authentication, and automated tamper-evident audit logging.
8. **Sticky Action Controls**:
   - **Save System Preferences**: Validates input bounds, writes to Firestore, updates live metrics, and emits audit event.
   - **Reset to Defaults**: Modal confirmation dialog resetting all thresholds to baseline defaults.

---

## 📲 Dynamic APK Download & QR Distribution Engine (`download.html`)

The standalone download and onboarding portal at **`https://roadsafedrive.com/download`** features:
- **Dynamic High-Resolution QR Code**: Generated on-the-fly using HTML5 Canvas pointing directly to `https://roadsafedrive.com/RoadSafe-AI.apk`.
- **Live Package Metrics**: Exact file size badge (**27.6 MB**), version **v1.2.0**, and minimum compatibility (**Android 8.0+ Oreo to Android 15**).
- **One-Tap Direct Download**: Fast direct APK downloading with auto-fallback mirrors.
- **Interactive Installation Guide**: 3-step walkthrough for enabling unknown app installations on modern Android devices with security tips and permissions breakdown.

---

## ☁️ Cloud Backend, Security Rules & Database Schema Audit

### 1. Firestore Database Collections

```mermaid
erDiagram
    USERS ||--o{ USER_PROGRESS : tracks
    USERS ||--o{ QUIZ_ATTEMPTS : records
    USERS ||--o{ USER_LOGINS : logs
    USERS ||--o{ AUDIT_LOGS : generates
    USERS ||--o{ AI_INTERACTIONS : asks
    USERS ||--o{ ACTIVITIES : streams

    USERS {
        string username PK
        string displayName
        string role
        string gender
        int age
        string contactNumber
        boolean isOnline
        long lastLoginAt
        string deviceInfo
    }

    ACTIVITIES {
        string activityId PK
        string userId FK
        string username
        string displayName
        string userRole
        string type
        string description
        timestamp timestamp
        map details
        map metadata
    }

    USER_PROGRESS {
        string userId PK
        int currentXp
        int totalXp
        int currentLevel
        int currentStreak
        int quizzesCompleted
        int perfectQuizCount
        string[] unlockedBadges
        long lastSyncedTimestamp
    }

    QUIZ_ATTEMPTS {
        string docId PK
        string userId FK
        string quizId
        string moduleId
        string quizTitle
        string difficulty
        int score
        int totalQuestions
        int percentage
        boolean passed
        int timeSpentSeconds
        string selectedLanguage
        long timestamp
    }

    SYSTEM_SETTINGS {
        string documentId PK "app_config"
        int quizPassingScore
        int assessmentPassingScore
        int simulationPassingScore
        int baseQuizXp
        int quizAttemptLimit
        int quizTimerSeconds
        boolean randomizeQuestions
        boolean randomizeChoices
        boolean showCorrectAnswers
        boolean allowQuizRetake
        boolean enableEnglishQuiz
        boolean enableFilipinoQuiz
        boolean maintenanceMode
        string maintenanceMessage
        string minAppVersion
        boolean forceUpdateRequired
        long updatedAt
    }

    AUDIT_LOGS {
        string auditId PK
        string actionType
        string module
        string adminId FK
        string riskLevel
        string description
        long timestampUtc
    }

    AI_INTERACTIONS {
        string docId PK
        string userId FK
        string prompt
        string response
        string topic
        string language
        timestamp timestamp
    }
```

### 2. Firestore Security Rules & Admin Anonymous Authentication
- **Admin Dashboard Auth Bridge**: The Web Command Center initializes Firebase Anonymous Authentication (`firebase.auth().signInAnonymously()`) upon load.
- **Write Permission Authorization**: Allows authorized administrative writes to `user_progress`, `quiz_attempts`, `activities`, and `audit_logs` collections without crashing on permission checks during ranking resets.
- **Resilient Batch Operations**: Implements `batch.set(docRef, data, { merge: true })` across cloud synchronization routines to prevent destructive document overrides and eliminate null pointer exceptions.

---

## 🛡️ End-to-End Account Role System & Cloud Synchronization

The platform enforces a standardized, single-source-of-truth role architecture between the **Android Mobile App** and the **Admin Web Console**:

```mermaid
graph TD
    A[Admin Web / Registration Modal] -->|Selected Role: user or admin| B[Firestore users/{uid}]
    B -->|Canonical role field| C[FirebaseSyncManager observeUserRole]
    C -->|Real-Time Flow| D[RoadSafetyApp State & RBAC Engine]
    D -->|role == 'admin'| E[Traffic Officer Interface / Admin Dashboard]
    D -->|role == 'user'| F[Driver / Learner Dashboard & Quizzes]
    B -->|Role Change Event| G[audit_logs & activities Collection]
```

### 1. Standardized Canonical Roles:
- `user` → Display label: **Driver / Learner (USER)**
- `admin` → Display label: **Traffic Officer (ADMIN)**
- `super_admin` → Display label: **Police Chief / Super Administrator (SUPER_ADMIN)**

### 2. Synchronization & Resilient Error Handling:
- **Real-Time Role Reflection**: Mobile app observes `users/{username}` via Firestore snapshot listener. When an administrator modifies a user's role on the web, the app dynamically refreshes user permissions and navigates to the authorized interface without tearing down the authenticated session.
- **Persistent Session**: Session restore validates the cached role against Firestore upon initialization, preventing stale permissions.
- **Fail-Safe Validation**: Gracefully logs missing profiles, unassigned roles, or invalid strings, falling back safely to standard user restrictions while alerting the administrator.

---

## ⚡ Real-Time User Activity Stream & Cross-Platform Sync

### 1. Dedicated Cloud Activity Stream (`/activities`)
- **Append-Only Event Ledger**: Every key user lifecycle action is committed to Firestore `/activities` with server-side timestamps (`FieldValue.serverTimestamp()`).
- **Comprehensive Event Taxonomy**:
  - `LOGIN` / `LOGOUT`: Real-time session monitoring with device & version telemetry.
  - `REGISTER`: New user account creation with role classification.
  - `MODULE_START` / `MODULE_COMPLETE`: Educational progress milestones.
  - `QUIZ_COMPLETE`: Exam submissions with score, passing status, and duration breakdown.
  - `XP_AWARDED` / `LEVEL_UP` / `ACHIEVEMENT_UNLOCKED`: Gamification achievements and reward metrics.
  - `ADMIN_ACTION`: System parameter alterations, role modifications, and policy updates.

### 2. Live Administrative Activity Monitor (Native Mobile)
- **Real User Identity Resolution**: Resolves and renders actual `displayName` and `@username` badges, eliminating anonymous or generic placeholders.
- **Philippine Standard Time (PST, UTC+8)**: Timestamps are formatted in Asia/Manila standard time.
- **Interactive Multi-Criteria Filtering**: Native Android filtering across Role, Category, and dynamic search.
- **CSV Data Export**: One-click administrative report export with standardized columns directly from the mobile app.

### 3. Cloud & Offline Profile Synchronization
- **Bidirectional Cloud Identity**: Mobile app synchronizes user profiles, progression, and attempts directly with Cloud Firestore.
- **Registration Overwrite Protection**: Safeguards existing accounts against accidental overwrite during registration attempts.

---

## 📊 Feature Completeness & Audit Verification

| Module / Feature | Implementation Status | Storage Type | Real-Time Sync |
| :--- | :---: | :---: | :---: |
| **End-to-End Account Role System** | ✅ 100% Fully Implemented | Cloud Firestore + Room | Yes (Real-Time Stream) |
| **Authentication & Profile Sync** | ✅ 100% Fully Implemented | Local Room + Firestore | Yes (Bidirectional) |
| **User Educational Dashboard** | ✅ 100% Fully Implemented | Compose State + Room DB | Real-time |
| **Admin & Super Admin Command Center** | ✅ 100% Fully Implemented | Compose State + Room DB | Real-time |
| **Unified Design System & Shape Tokens (`Shape.kt`)** | ✅ 100% Fully Implemented | M3 Theme Tokens | N/A |
| **Smart Question & Option Randomization Engine** | ✅ 100% Fully Implemented | `QuizRandomizationEngine` | Real-time |
| **Official 60-Question LTO Road Signage Subsystem** | ✅ 100% Fully Implemented | Vector Assets + Room | Yes |
| **Real-Time User Activity & Audit Stream** | ✅ 100% Fully Implemented | Firestore + Mobile Console | Yes (Live onSnapshot) |
| **CSV Data Exporter** | ✅ 100% Fully Implemented | Android Native Export | Local / Share |
| **Session-Exclusive Language Selector (EN/FIL)** | ✅ 100% Fully Implemented | Room v7 + Firestore | Yes |
| **Dynamic Exam & Assessment Engine** | ✅ 100% Fully Implemented | Room SQLite + Firestore | Yes |
| **Visual Simulations (20 Scenarios)** | ✅ 100% Fully Implemented | In-Memory + Room DB | Yes |
| **Gamification, Streaks & Medals** | ✅ 100% Fully Implemented | Room SQLite + Firestore | Yes |
| **Global & Individual 1-Click Driver XP Reset** | ✅ 100% Fully Implemented | Web Console + Firestore | Yes (Bidirectional) |
| **AI Tutor v2.1 — Legal Citations & Structured Form** | ✅ 100% Fully Implemented | In-Memory + Firestore Sync | Yes |
| **AI On-Topic Guard & Bilingual Auto-Detect** | ✅ 100% Fully Implemented | In-Memory (Rule-Based) | N/A |
| **Mobile App Configuration Center (11 Areas)** | ✅ 100% Fully Implemented | Firestore `system_settings/app_config` | Yes (Bidirectional) |
| **System Maintenance Mode Lock** | ✅ 100% Fully Implemented | AppConfig Stream | Real-time |
| **Security Audit Trail & Telemetry** | ✅ 100% Fully Implemented | Room DB + Firestore `audit_logs` | Yes |
| **Native Mobile Admin Command Hub** | ✅ 100% Fully Implemented | Jetpack Compose + Room | Real-time |
| **Native Question Bank Management (CRUD)** | ✅ 100% Fully Implemented | Room SQLite + Firestore | Yes (Bidirectional) |
| **Native Hazard Simulation Management (20 Scenarios)** | ✅ 100% Fully Implemented | Compose + Telemetry | Real-time |
| **Native Real-Time AI Activity Feed & Inspector** | ✅ 100% Fully Implemented | Firestore `ai_interactions` | Yes (Live Stream) |
| **Native System Control Center & Policy Editor** | ✅ 100% Fully Implemented | Firestore `system_settings/app_config` | Yes (Bidirectional) |
| **Native Super Admin Security & Governance** | ✅ 100% Fully Implemented | Firestore + Hash RBAC | Yes |
| **Native Mobile User & Module CRUD** | ✅ 100% Fully Implemented | Room + Firestore Sync | Yes (Bidirectional) |
| **Automated CI/CD Workflow & Release APK** | ✅ 100% Fully Implemented | GitHub Actions Release Pipeline | Automated |

---

## 🎯 Conclusion

The **RoadSafe AI** system is an enterprise-grade, highly resilient native Android road safety educational platform developed for the **Municipality of Dagami, Leyte**. The mobile application operates with full offline resilience via **Room SQLite v8**, while synchronizing in real time with **Google Cloud Firestore**. Complete administrative monitoring and executive Super Admin governance are natively integrated directly within the mobile application. 

With the achievement of **100% Full Native Mobile Admin Parity**—including the **8-Card Mobile Command Matrix**, **Native Question Bank CRUD**, **Hazard Simulation Management with Test Trial launcher**, **Real-Time AI Activity Feed & Query Inspector**, **In-App System Control Center (`app_config`)**, **Super Admin Security & Role Provisioning**, and **Mobile Citizen Registration/Management**—municipal administrators and PNP traffic enforcers can now operate and govern the entire RoadSafe AI ecosystem directly and securely from standard Android mobile hardware in the field.
