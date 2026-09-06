# MedRussia Android Backend Logic Extraction & Architecture Audit

> **Target Output Document**: `docs/backend-extraction-android.md`  
> **Purpose**: Complete inventory and audit of all backend-related logic, database queries, storage operations, authentication flows, authorization assumptions, and business rules currently implemented inside the MedRussia Android client application.  
> **Objective**: Serves as the authoritative blueprint for migrating client-embedded logic into a centralized, secure **MedRussia Platform API**.

---

## Executive Summary

The MedRussia Android application currently operates on a hybrid architecture:
1. **Direct Backend-as-a-Service (Supabase)**: The Android app directly interfaces with Supabase Auth, PostgREST (`public.users`, `public.universities`, `public.applications`, `public.vault_documents`, `public.direct_chats`), Storage (`kyc-vault`), and Realtime WebSockets using client-embedded anon credentials.
2. **Client-Embedded Business Logic**: Significant business rules—including NMC Foreign Medical Graduate Gazette 2021 eligibility verification, 6-year itemized MBBS financial budgeting, university recommendation scoring, KYC workflow rules, and consultation scheduling—are calculated locally in Kotlin on the client device.
3. **Multi-Tier Offline Fallbacks**: Data is cached across Memory (`@Volatile` singletons), Android `SharedPreferences` (`medrussia_app_prefs`, `medrussia_user_prefs`), and static hardcoded data classes (`ALL_40_UNIVERSITIES`, `FEATURED_UNIVERSITIES`).

---

## 1. Authentication & Session Management

### 1.1 Signup (`signUp`)
- **File**: `android/app/src/main/java/com/medrussia/app/data/repository/AuthRepository.kt` / `AuthViewModel.kt`
- **Method**: `AuthRepository.signUp(fullName, emailText, phoneText, passwordText): Result<SignUpResult>`
- **Target Backend**: Supabase Auth (`auth.signUpWith(Email)`) & PostgREST (`public.users`)
- **Operation**:
  1. Calls Supabase Auth `signUpWith(Email)` attaching `full_name` and `phone` in `raw_user_meta_data`.
  2. Inspects `auth.currentSessionOrNull()` / `user.emailConfirmedAt`.
  3. If confirmed immediately, upserts a new record into `public.users` table (`UserProfileDto`).
  4. If email confirmation is required, signs out temporary session and returns `SignUpResult.RequiresEmailVerification`.
- **Inputs**: `fullName: String`, `emailText: String`, `phoneText: String`, `passwordText: String`
- **Outputs**: `Result<SignUpResult>` (`Success(UserProfileDto)` or `RequiresEmailVerification(email)`)
- **Auth Requirement**: Public / Unauthenticated
- **RLS Assumptions**: Supabase Auth handles user creation; database trigger `on_auth_user_created` or direct client upsert inserts into `public.users`.
- **Error Handling**: Catches duplicate email errors (`ACCOUNT_EXISTS`), connection timeouts, weak passwords, and maps them to clean user-facing copy via `AppErrorMessages`.
- **Backend Migration Target**: Centralized in `POST /api/v1/auth/signup` on MedRussia Platform API.

---

### 1.2 Signin / Login (`login`)
- **File**: `android/app/src/main/java/com/medrussia/app/data/repository/AuthRepository.kt` / `AuthViewModel.kt`
- **Method**: `AuthRepository.login(emailOrUsername, passwordText): Result<UserProfileDto>`
- **Target Backend**: Supabase Auth (`auth.signInWith(Email)`) & PostgREST (`public.users`)
- **Operation**:
  1. Resolves username input: If string does not contain `@`, appends `@medrussia.app`.
  2. Calls `auth.signInWith(Email)` with email and password.
  3. Queries `public.users` for `id = userId`.
  4. If user row is missing (edge-case fallback), creates and upserts a default `UserProfileDto`.
- **Inputs**: `emailOrUsername: String`, `passwordText: String`
- **Outputs**: `Result<UserProfileDto>`
- **Auth Requirement**: Public / Unauthenticated
- **RLS Assumptions**: `auth.users` authenticates credentials; PostgREST SELECT on `public.users` allows `auth.uid() = id`.
- **Error Handling**: Translates Supabase Auth errors (`"Invalid login credentials"`, `"Email not confirmed"`, `"timeout"`) to unified anti-enumeration messages.
- **Backend Migration Target**: Move to `POST /api/v1/auth/login` on MedRussia Platform API.

---

### 1.3 Signout / Logout (`logout`)
- **File**: `android/app/src/main/java/com/medrussia/app/data/repository/AuthRepository.kt` / `AuthViewModel.kt`
- **Method**: `AuthRepository.logout()`
- **Target Backend**: Supabase Auth (`auth.signOut()`)
- **Operation**: Terminates session and invalidates local access/refresh tokens. Clears `_currentUserProfile` state in `AuthViewModel`.
- **Inputs**: None
- **Outputs**: `Unit`
- **Auth Requirement**: Authenticated session
- **Backend Migration Target**: `POST /api/v1/auth/logout`.

---

### 1.4 Session Persistence & Auto-Refresh
- **File**: `android/app/src/main/java/com/medrussia/app/data/remote/SupabaseClientProvider.kt` / `AuthViewModel.kt`
- **Operation**:
  - `alwaysAutoRefresh = true`: Supabase SDK periodically refreshes JWT before expiration.
  - `autoLoadFromStorage = true`: Loads cached session from Android device encrypted storage.
  - `AuthViewModel.init` listens to `authRepository.sessionStatus` Flow and triggers `restoreSession()`.
- **Backend Migration Target**: JWT Refresh via standard `POST /api/v1/auth/refresh-token` or HttpOnly session cookies.

---

### 1.5 Deep Link Authentication (`handleAuthDeepLink`)
- **File**: `android/app/src/main/java/com/medrussia/app/data/repository/AuthRepository.kt` / `MainActivity.kt`
- **Method**: `AuthRepository.handleAuthDeepLink(uriString: String): Result<UserProfileDto?>`
- **Scheme / Host**: `medrussia://auth` (configured in `AndroidManifest.xml`)
- **Operation**: Parses URL fragment/query for `access_token` and `refresh_token`, calls `auth.importAuthToken(accessToken, refreshToken, autoRefresh = true)` or `auth.retrieveUser(accessToken)`.
- **Inputs**: `uriString: String`
- **Outputs**: `Result<UserProfileDto?>`
- **Backend Migration Target**: Standardized email confirmation and password reset redirect endpoints on the Platform API.

---

## 2. User & Profile Management

### 2.1 Profile Retrieval (`getCurrentProfile`)
- **File**: `android/app/src/main/java/com/medrussia/app/data/repository/AuthRepository.kt`
- **Method**: `AuthRepository.getCurrentProfile(): UserProfileDto?`
- **Target Backend**: PostgREST `public.users` table
- **Operation**: Executes `SELECT * FROM public.users WHERE id = :authUserId`. Fallback to Supabase Auth metadata if DB record is empty.
- **Inputs**: Current authenticated user ID (`auth.currentUserOrNull()?.id`)
- **Outputs**: `UserProfileDto?` (id, email, name, phone, neetScore, budget, shortlistedUniversities, documents, createdAt, updatedAt)
- **RLS Assumptions**: `auth.uid() = id`.
- **Backend Migration Target**: `GET /api/v1/users/me`.

---

### 2.2 Profile Updates (`updateProfile`)
- **File**: `android/app/src/main/java/com/medrussia/app/data/repository/AuthRepository.kt`
- **Method**: `AuthRepository.updateProfile(profile: UserProfileDto): Result<Unit>`
- **Target Backend**: PostgREST `public.users` table
- **Operation**: Executes `UPSERT INTO public.users` with modified fields (e.g. phone, NEET score, budget preference, shortlisted universities).
- **Inputs**: `profile: UserProfileDto`
- **Outputs**: `Result<Unit>`
- **RLS Assumptions**: User can only update their own record (`auth.uid() = id`).
- **Backend Migration Target**: `PUT /api/v1/users/me`.

---

### 2.3 Avatar Cloud Storage Upload (`uploadAvatar`)
- **File**: `android/app/src/main/java/com/medrussia/app/data/repository/AuthRepository.kt`
- **Method**: `AuthRepository.uploadAvatar(userId: String, imageBytes: ByteArray): Result<String>`
- **Target Backend**: Supabase Storage (`kyc-vault` bucket) & PostgREST (`public.vault_documents`)
- **Operation**:
  1. Uploads binary data to path `students/$userId/avatar.jpg` with `upsert = true`.
  2. Upserts document metadata record to `public.vault_documents` with `id = "${userId}_avatar"`, `doc_type = "avatar"`, `file_url = storagePath`, `status = "verified"`.
- **Inputs**: `userId: String`, `imageBytes: ByteArray`
- **Outputs**: `Result<String>` (storagePath)
- **RLS Assumptions**: Authenticated user can write to bucket `kyc-vault` under `students/{userId}/*`.
- **Backend Migration Target**: `POST /api/v1/users/me/avatar` (multipart/form-data).

---

### 2.4 Avatar Cloud Sync (`syncAvatarFromCloud`)
- **File**: `android/app/src/main/java/com/medrussia/app/data/repository/AuthRepository.kt`
- **Method**: `AuthRepository.syncAvatarFromCloud(userId: String, localFile: File): Boolean`
- **Target Backend**: Supabase Storage (`kyc-vault` bucket)
- **Operation**: Calls `bucket.downloadAuthenticated("students/$userId/avatar.jpg")` and streams bytes into local cache file.
- **Inputs**: `userId: String`, `localFile: File`
- **Outputs**: `Boolean`
- **Backend Migration Target**: `GET /api/v1/users/me/avatar`.

---

## 3. Database Schema & Supabase PostgREST Mappings

| Table Name | Operations | Android Repository / File | Columns / Fields Used | RLS Policies Applied |
| :--- | :--- | :--- | :--- | :--- |
| **`public.users`** | `SELECT`, `UPSERT` | `AuthRepository.kt` | `id`, `email`, `name`, `phone`, `neet_score`, `budget`, `shortlisted_universities`, `documents`, `created_at`, `updated_at` | `auth.uid() = id` (SELECT, INSERT, UPDATE) |
| **`public.profiles`** | DB Trigger | Database schema trigger (`handle_new_user`) | `id`, `email`, `username`, `full_name`, `phone`, `role`, `avatar_url` | Public SELECT, Owner UPDATE |
| **`public.universities`** | `SELECT` (All), `SELECT` (by ID) | `UniversityRepository.kt` | `id`, `name`, `city`, `annual_tuition_rub`, `annual_hostel_rub`, `ranking`, `image_url`, `is_nmc_recognized`, `has_indian_mess`, `established_year`, `course_duration_years`, `description`, `website_url` | Public Read (`true`) |
| **`public.applications`** | `SELECT` (by `student_id`/`email`), `UPSERT`, `UPDATE` | `ApplicationRepository.kt` | `id`, `student_id`, `student_name`, `dob`, `gender`, `phone`, `whatsapp`, `email`, `guardian_name`, `guardian_phone`, `city_state`, `board_12th`, `pcb_percentage`, `neet_status`, `neet_score`, `category`, `selected_university_id`, `intake_batch`, `hostel_sharing`, `indian_mess`, `status`, `current_step`, `total_steps`, `step_title`, `remarks` | `auth.uid() = student_id` (SELECT, INSERT, UPDATE) |
| **`public.vault_documents`**| `SELECT` (by `user_id`), `SELECT` (issued by admin), `UPSERT` | `DocumentVaultRepository.kt` | `id`, `user_id`, `doc_type`, `file_name`, `file_url`, `file_size`, `status`, `is_issued_by_admin`, `ref_number`, `issuing_authority`, `reviewer_remarks` | `auth.uid() = user_id` (SELECT, INSERT, UPDATE) |
| **`public.direct_chats`** | `SELECT` (`sender_id`/`receiver_id`), `INSERT` | `ChatRepository.kt` | `id`, `sender_id`, `receiver_id`, `sender_name`, `message_text`, `attachment_url`, `is_read`, `created_at` | `auth.uid() = sender_id OR auth.uid() = receiver_id` |

---

## 4. Storage & Document Handling

### 4.1 KYC Document Upload (`uploadKycDocument`)
- **File**: `android/app/src/main/java/com/medrussia/app/data/repository/DocumentVaultRepository.kt`
- **Bucket**: `kyc-vault` (Private)
- **Path Pattern**: `students/{userId}/{docType}_{fileName}`
- **Operation**:
  1. Validates `userId` (must not be empty or `"student_guest"`).
  2. Ensures student record exists in `public.users` to fulfill foreign key constraints.
  3. Uploads binary data to Supabase Storage with `upsert = true`.
  4. Upserts metadata record to `public.vault_documents` with `status = "under_review"`, `is_issued_by_admin = false`.
- **Inputs**: `userId: String`, `docType: String`, `fileName: String`, `fileBytes: ByteArray`, `fileSizeFormatted: String`
- **Outputs**: `Result<DocumentDto>`
- **Backend Migration Target**: `POST /api/v1/documents/upload` (multipart/form-data).

---

### 4.2 Signed Document URL Generation (`getSignedDocumentUrl`)
- **File**: `android/app/src/main/java/com/medrussia/app/data/repository/DocumentVaultRepository.kt`
- **Operation**: Generates an ephemeral signed URL (`createSignedUrl(path, expiresIn = 900s)`) for secure preview of private KYC marksheets, passports, and visas without public exposure.
- **Inputs**: `storagePath: String`, `expiresInSeconds: Long = 900`
- **Outputs**: `Result<String>` (Signed HTTPS URL)
- **Backend Migration Target**: `GET /api/v1/documents/{documentId}/download-url`.

---

### 4.3 Authenticated Document Bytes Download (`downloadDocumentBytes`)
- **File**: `android/app/src/main/java/com/medrussia/app/data/repository/DocumentVaultRepository.kt`
- **Operation**: Downloads raw binary file directly using authenticated session token.
- **Inputs**: `storagePath: String`
- **Outputs**: `Result<ByteArray>`
- **Backend Migration Target**: `GET /api/v1/documents/{documentId}/raw`.

---

## 5. Security & Authorization Analysis

1. **Client-Side Authorization Vulnerability in Applications**:
   - `ApplicationRepository.updateApplicationStep` allows the client to directly update `currentStep`, `status`, and `remarks` in the database.
   - *Risk*: A student could modify their own application status to `"visa_issued"` or advance steps on the client without administrator approval.
   - *Remediation*: Application status mutations must be strictly restricted to admin/staff roles via backend endpoints (`POST /api/v1/admin/applications/{id}/advance-step`).
2. **Client-Side Document Verification Status**:
   - In `AuthRepository.uploadAvatar`, the client inserts a document record with `status = "verified"`.
   - *Risk*: Document verification must be verified by backend/OCR or admin review.
   - *Remediation*: Platform API should enforce `status = "pending_verification"` or auto-verify via backend services.
3. **Direct Exposure of Supabase Anon Key & Gemini API Key**:
   - `SUPABASE_ANON_KEY` and `GEMINI_API_KEY` are exposed in `BuildConfig` in the APK binary.
   - *Risk*: Reverse engineering the APK allows attackers to extract keys.
   - *Remediation*: Android app should only hold a MedRussia Platform API token. The Platform API manages private keys and database access server-side.

---

## 6. Business Logic Inventory

### 6.1 NMC Foreign Medical Graduate Regulatory Engine
- **File**: `android/app/src/main/java/com/medrussia/app/data/service/GeminiAiService.kt` / `EligibilityCheckerScreen.kt`
- **Rules Encoded**:
  - Minimum Age: >= 17 years by Dec 31st of admission year.
  - 12th PCB Aggregate: >= 50% for General / UR category; >= 40% for Reserved categories (SC/ST/OBC). Must have passed English.
  - NEET Qualification Benchmark: Cutoff score 137 for General, 107 for Reserved, or Provisional status for appearing candidates in the upcoming cycle.
  - NMC Gazette 2021 Rules: 54-month English medium coursework + 12-month clinical internship.
  - Remediation logic: Auto-generates advisories (e.g. NIOS on-demand improvement exam, 1-year preparatory courses).
- **Backend Migration Target**: `POST /api/v1/eligibility/evaluate`.

---

### 6.2 6-Year MBBS Financial Calculation & Savings Model
- **File**: `android/app/src/main/java/com/medrussia/app/ui/screens/BudgetCalculatorScreen.kt`
- **Rules Encoded**:
  - Exchange Rate: `1 RUB = 0.95 INR`.
  - Meal Plans: `INDIAN_MESS` (₹90,000/yr), `SELF_COOKING` (₹45,000/yr).
  - Living Tiers: `ECONOMY` (₹8,000/mo), `STANDARD` (₹12,000/mo), `COMFORT` (₹18,000/mo).
  - Fixed Official Packages: Mandatory Insurance (₹20,000/yr), 1st-Year Arrival & Onboarding (₹1,50,000).
  - Formula:
    - Year 1 = Tuition + Hostel + Mess + Insurance + Pocket Money + 1st Year Fee
    - Years 2-6 = Tuition + Hostel + Mess + Insurance + Pocket Money
    - Total 6-Year = Year 1 + (Years 2-6 * 5)
  - Comparative Benchmark: Compares total against ₹85,00,000 Indian private college fees to compute total savings.
- **Backend Migration Target**: `POST /api/v1/calculator/estimate`.

---

### 6.3 40 University Catalog & Weighted Scoring Algorithm
- **File**: `android/app/src/main/java/com/medrussia/app/ui/viewmodel/UniversityViewModel.kt` & `GeminiAiService.kt`
- **Rules Encoded**:
  - Static database of 40 universities with tuition, hostel fees, rankings, and Indian mess flags.
  - Multi-attribute score formula combining Academic Score (20–30 pts), Budget Score (10–25 pts), FMGE Rate Score (15–20 pts), Indian Welfare Score (8–15 pts), and Hospital Bed Capacity Score (7–10 pts).
- **Backend Migration Target**: `GET /api/v1/universities`, `GET /api/v1/universities/{id}`, and `POST /api/v1/recommendations/universities`.

---

### 6.4 5-Step Admission Lifecycle State Machine
- **File**: `android/app/src/main/java/com/medrussia/app/ui/screens/AdmissionFormScreen.kt` / `AdmissionTrackerScreen.kt` / `ApplicationRepository.kt`
- **Step Hierarchy**:
  1. `Step 1`: Application Dossier Submitted & Under Review
  2. `Step 2`: 10th & 12th Marksheet MEA Apostille & Translation
  3. `Step 3`: Official Russian Ministry Student Invitation Letter
  4. `Step 4`: Russian Embassy Student Visa Stamping & Flight Tickets
  5. `Step 5`: University Campus Arrival, Hostel Allotment & Indian Mess Induction
- **Backend Migration Target**: `POST /api/v1/applications`, `GET /api/v1/applications/my-dossier`.

---

### 6.5 Realtime Counselor Chat & Automated Response Decision Tree
- **File**: `android/app/src/main/java/com/medrussia/app/data/repository/ChatRepository.kt` / `AiCounselorChatScreen.kt` / `HumanCounselorScreen.kt`
- **Rules Encoded**:
  - Live messaging history queried via `public.direct_chats`.
  - Automated counselor heuristics answering queries for fees, NMC regulations, visa steps, and intake deadlines.
  - Consultation call booking generator.
- **Backend Migration Target**: `GET /api/v1/counselor/messages`, `POST /api/v1/counselor/messages`, `POST /api/v1/counselor/book-call`.

---

## 7. Duplicated Backend / Business Logic To Consolidate

| Duplicated Logic Area | Files Where Code is Duplicated | Problem | Recommended Consolidated Architecture |
| :--- | :--- | :--- | :--- |
| **University Catalog (40 Universities)** | `UniversityViewModel.kt`, `HomeScreen.kt`, `GeminiAiService.kt`, `NotificationScreen.kt` | Static arrays of 40 universities duplicated in 4+ places with hardcoded fee numbers and FMGE passing rates. | Centralized `universities` table queried via `GET /api/v1/universities`. |
| **Eligibility & NEET Cutoff Verification** | `GeminiAiService.kt`, `EligibilityCheckerScreen.kt` | Category-based cutoff logic (50% vs 40%, 137 vs 107) duplicated in UI and service layers. | Server-side evaluation endpoint `POST /api/v1/eligibility/evaluate`. |
| **Local Application Caching** | `ApplicationRepository.kt`, `AdmissionFormScreen.kt`, `MedRussiaApp.kt` | Manual JSON serialization in `SharedPreferences("medrussia_app_prefs")` duplicated across multiple screens. | Offline repository caching using Room / DataStore synced via HTTP etags / timestamps. |
| **Counselor Chat Bot Rules** | `AiCounselorChatScreen.kt`, `HumanCounselorScreen.kt` | Heuristic responses for fees, NMC, and visas written in duplicated `when` branches. | Unified backend conversational AI / counselor gateway (`POST /api/v1/counselor/chat`). |
| **User Profile SharedPreferences** | `HomeScreen.kt`, `ProfileScreen.kt` | Both screens manually read and write `"medrussia_user_prefs"`. | Single Source of Truth `UserProfileRepository` backed by Room database. |

---

## 8. Complete Inventory of Operations (Per-Operation Schema)

### Operation 1: User Registration
- **Feature**: Student Account Registration
- **File Path**: `android/app/src/main/java/com/medrussia/app/data/repository/AuthRepository.kt`
- **Class / Function**: `AuthRepository.signUp(fullName, emailText, phoneText, passwordText)`
- **Database Table / RPC / Bucket**: Supabase Auth (`auth.users`) & PostgREST (`public.users`)
- **Operation Performed**: `auth.signUpWith(Email)` + `postgrest["users"].upsert(newProfile)`
- **Input Parameters**: `fullName: String`, `emailText: String`, `phoneText: String`, `passwordText: String`
- **Returned Data**: `Result<SignUpResult>` (`Success(UserProfileDto)` or `RequiresEmailVerification(email)`)
- **Authentication Requirements**: None (Public)
- **Authorization / RLS Assumptions**: Allows inserting own user profile (`auth.uid() = id`).
- **Dependencies**: `io.github.jan.supabase.auth.Auth`, `io.github.jan.supabase.postgrest.Postgrest`
- **Error Handling**: Converts raw Supabase exceptions to `AppErrorMessages.Registration.*`
- **Backend Migration Recommendation**: **YES** — Migrate to `POST /api/v1/auth/signup`.

---

### Operation 2: User Authentication
- **Feature**: Student Login
- **File Path**: `android/app/src/main/java/com/medrussia/app/data/repository/AuthRepository.kt`
- **Class / Function**: `AuthRepository.login(emailOrUsername, passwordText)`
- **Database Table / RPC / Bucket**: Supabase Auth (`auth.users`) & PostgREST (`public.users`)
- **Operation Performed**: `auth.signInWith(Email)` + `postgrest["users"].select { filter { eq("id", userId) } }`
- **Input Parameters**: `emailOrUsername: String`, `passwordText: String`
- **Returned Data**: `Result<UserProfileDto>`
- **Authentication Requirements**: None (Public)
- **Authorization / RLS Assumptions**: Select own record from `public.users` (`auth.uid() = id`).
- **Dependencies**: Supabase Auth, Supabase PostgREST
- **Error Handling**: Anti-enumeration error handling via `AppErrorMessages.Auth.INVALID_CREDENTIALS`
- **Backend Migration Recommendation**: **YES** — Migrate to `POST /api/v1/auth/login`.

---

### Operation 3: Profile Fetch
- **Feature**: User Profile Synchronization
- **File Path**: `android/app/src/main/java/com/medrussia/app/data/repository/AuthRepository.kt`
- **Class / Function**: `AuthRepository.getCurrentProfile()`
- **Database Table / RPC / Bucket**: PostgREST (`public.users`)
- **Operation Performed**: `SELECT * FROM public.users WHERE id = :userId`
- **Input Parameters**: Current user ID from session
- **Returned Data**: `UserProfileDto?`
- **Authentication Requirements**: Required (JWT session token)
- **Authorization / RLS Assumptions**: `auth.uid() = id`
- **Dependencies**: Supabase PostgREST
- **Error Handling**: Returns fallback `UserProfileDto` populated from JWT metadata if table query throws.
- **Backend Migration Recommendation**: **YES** — Migrate to `GET /api/v1/users/me`.

---

### Operation 4: Profile Modification
- **Feature**: Student Profile Update
- **File Path**: `android/app/src/main/java/com/medrussia/app/data/repository/AuthRepository.kt`
- **Class / Function**: `AuthRepository.updateProfile(profile)`
- **Database Table / RPC / Bucket**: PostgREST (`public.users`)
- **Operation Performed**: `UPSERT INTO public.users`
- **Input Parameters**: `profile: UserProfileDto`
- **Returned Data**: `Result<Unit>`
- **Authentication Requirements**: Required (JWT session token)
- **Authorization / RLS Assumptions**: `auth.uid() = id`
- **Dependencies**: Supabase PostgREST
- **Error Handling**: Encapsulated in Kotlin `Result`
- **Backend Migration Recommendation**: **YES** — Migrate to `PUT /api/v1/users/me`.

---

### Operation 5: Avatar Upload & Sync
- **Feature**: Profile Avatar Cloud Storage
- **File Path**: `android/app/src/main/java/com/medrussia/app/data/repository/AuthRepository.kt`
- **Class / Function**: `AuthRepository.uploadAvatar(userId, imageBytes)` / `syncAvatarFromCloud(userId, localFile)`
- **Database Table / RPC / Bucket**: Bucket `kyc-vault` & PostgREST (`public.vault_documents`)
- **Operation Performed**: `bucket.upload("students/$userId/avatar.jpg")` + `postgrest["vault_documents"].upsert(...)`
- **Input Parameters**: `userId: String`, `imageBytes: ByteArray`
- **Returned Data**: `Result<String>` (Storage path)
- **Authentication Requirements**: Required
- **Authorization / RLS Assumptions**: Authenticated user can write to own storage prefix and `vault_documents`.
- **Dependencies**: Supabase Storage, Supabase PostgREST
- **Error Handling**: Falls back to local avatar cache on disk if cloud fails.
- **Backend Migration Recommendation**: **YES** — Migrate to `POST /api/v1/users/me/avatar`.

---

### Operation 6: University Catalog Fetch
- **Feature**: 40 Medical Universities Directory
- **File Path**: `android/app/src/main/java/com/medrussia/app/data/repository/UniversityRepository.kt`
- **Class / Function**: `UniversityRepository.getUniversities()` / `getUniversityById(id)`
- **Database Table / RPC / Bucket**: PostgREST (`public.universities`)
- **Operation Performed**: `SELECT * FROM public.universities`
- **Input Parameters**: None / `id: String`
- **Returned Data**: `Result<List<UniversityDto>>` / `Result<UniversityDto>`
- **Authentication Requirements**: Public
- **Authorization / RLS Assumptions**: Public read policy (`USING (true)`).
- **Dependencies**: Supabase PostgREST
- **Error Handling**: Falls back to `ALL_40_UNIVERSITIES` preloaded in-memory if network fails.
- **Backend Migration Recommendation**: **YES** — Migrate to `GET /api/v1/universities`.

---

### Operation 7: Admission Application Submission
- **Feature**: Official MBBS Admission Application
- **File Path**: `android/app/src/main/java/com/medrussia/app/data/repository/ApplicationRepository.kt`
- **Class / Function**: `ApplicationRepository.submitApplication(application, context)`
- **Database Table / RPC / Bucket**: PostgREST (`public.applications`)
- **Operation Performed**: `UPSERT INTO public.applications` + local `SharedPreferences` write
- **Input Parameters**: `application: ApplicationDto`, `context: Context?`
- **Returned Data**: `Result<ApplicationDto>`
- **Authentication Requirements**: Authenticated student
- **Authorization / RLS Assumptions**: `auth.uid() = student_id`
- **Dependencies**: Supabase PostgREST, Android `SharedPreferences`
- **Error Handling**: Graceful fallback to local cache if network/PostgREST fails.
- **Backend Migration Recommendation**: **YES** — Migrate to `POST /api/v1/applications`.

---

### Operation 8: Application Dossier Retrieval
- **Feature**: Student Application Milestone Status
- **File Path**: `android/app/src/main/java/com/medrussia/app/data/repository/ApplicationRepository.kt`
- **Class / Function**: `ApplicationRepository.getStudentApplication(studentId, studentEmail, context)`
- **Database Table / RPC / Bucket**: PostgREST (`public.applications`)
- **Operation Performed**: `SELECT * FROM public.applications WHERE student_id = :studentId OR email = :email`
- **Input Parameters**: `studentId: String`, `studentEmail: String?`, `context: Context?`
- **Returned Data**: `Result<ApplicationDto?>`
- **Authentication Requirements**: Authenticated student
- **Authorization / RLS Assumptions**: `auth.uid() = student_id`
- **Dependencies**: Supabase PostgREST, Android `SharedPreferences`
- **Error Handling**: Falls back to local SharedPreferences cached dossier if remote is unreachable.
- **Backend Migration Recommendation**: **YES** — Migrate to `GET /api/v1/applications/my-dossier`.

---

### Operation 9: Application Step & Status Mutation
- **Feature**: Admission Step Progress
- **File Path**: `android/app/src/main/java/com/medrussia/app/data/repository/ApplicationRepository.kt`
- **Class / Function**: `ApplicationRepository.updateApplicationStep(applicationId, newStep, newStatus, stepTitle, remarks, context)`
- **Database Table / RPC / Bucket**: PostgREST (`public.applications`)
- **Operation Performed**: `UPDATE public.applications SET current_step = :newStep, status = :newStatus WHERE id = :applicationId`
- **Input Parameters**: `applicationId: String`, `newStep: Int`, `newStatus: String`, `stepTitle: String?`, `remarks: String?`
- **Returned Data**: `Result<Unit>`
- **Authentication Requirements**: Authenticated
- **Authorization / RLS Assumptions**: Currently allowed by client-side RLS (`auth.uid() = student_id`).
- **Dependencies**: Supabase PostgREST
- **Error Handling**: Silent fallback to local application cache update.
- **Backend Migration Recommendation**: **CRITICAL BACKEND MIGRATION** — Must be removed from client and placed behind Admin Auth: `PUT /api/v1/admin/applications/{id}/status`.

---

### Operation 10: KYC Document Upload
- **Feature**: KYC & Marksheet Document Vault
- **File Path**: `android/app/src/main/java/com/medrussia/app/data/repository/DocumentVaultRepository.kt`
- **Class / Function**: `DocumentVaultRepository.uploadKycDocument(userId, docType, fileName, fileBytes, fileSizeFormatted)`
- **Database Table / RPC / Bucket**: Bucket `kyc-vault` & PostgREST (`public.vault_documents`)
- **Operation Performed**: `bucket.upload("students/$userId/${docType}_$fileName")` + `postgrest["vault_documents"].upsert(...)`
- **Input Parameters**: `userId: String`, `docType: String`, `fileName: String`, `fileBytes: ByteArray`, `fileSizeFormatted: String`
- **Returned Data**: `Result<DocumentDto>`
- **Authentication Requirements**: Authenticated student
- **Authorization / RLS Assumptions**: Authenticated student writing to `students/{userId}/*` in storage and `public.vault_documents`.
- **Dependencies**: Supabase Storage, Supabase PostgREST
- **Error Handling**: Logs storage/DB failure and encapsulates in `Result`.
- **Backend Migration Recommendation**: **YES** — Migrate to `POST /api/v1/documents/upload`.

---

### Operation 11: Document Vault Retrieval
- **Feature**: Student Document Vault List
- **File Path**: `android/app/src/main/java/com/medrussia/app/data/repository/DocumentVaultRepository.kt`
- **Class / Function**: `DocumentVaultRepository.getUserDocuments(userId)` / `getIssuedDocuments(userId)`
- **Database Table / RPC / Bucket**: PostgREST (`public.vault_documents`)
- **Operation Performed**: `SELECT * FROM public.vault_documents WHERE user_id = :userId`
- **Input Parameters**: `userId: String`
- **Returned Data**: `Result<List<DocumentDto>>`
- **Authentication Requirements**: Authenticated student
- **Authorization / RLS Assumptions**: `auth.uid() = user_id`
- **Dependencies**: Supabase PostgREST
- **Error Handling**: Returns empty list on failure.
- **Backend Migration Recommendation**: **YES** — Migrate to `GET /api/v1/documents`.

---

### Operation 12: Ephemeral Signed URL Generation
- **Feature**: Secure Document Preview
- **File Path**: `android/app/src/main/java/com/medrussia/app/data/repository/DocumentVaultRepository.kt`
- **Class / Function**: `DocumentVaultRepository.getSignedDocumentUrl(storagePath, expiresInSeconds)`
- **Database Table / RPC / Bucket**: Bucket `kyc-vault`
- **Operation Performed**: `bucket.createSignedUrl(storagePath, 900s)`
- **Input Parameters**: `storagePath: String`, `expiresInSeconds: Long = 900`
- **Returned Data**: `Result<String>` (Signed URL)
- **Authentication Requirements**: Authenticated student
- **Authorization / RLS Assumptions**: Storage RLS allows reading own documents.
- **Dependencies**: Supabase Storage
- **Error Handling**: Encapsulated in `Result.failure(e)`.
- **Backend Migration Recommendation**: **YES** — Migrate to `GET /api/v1/documents/{id}/signed-url`.

---

### Operation 13: Counselor & AI Chat Messaging
- **Feature**: 1-on-1 Counselor & AI Consultation Chat
- **File Path**: `android/app/src/main/java/com/medrussia/app/data/repository/ChatRepository.kt`
- **Class / Function**: `ChatRepository.getMessageHistory(userId)` / `sendMessage(message)`
- **Database Table / RPC / Bucket**: PostgREST (`public.direct_chats`) & Supabase Realtime
- **Operation Performed**: `SELECT * FROM public.direct_chats WHERE sender_id = :userId OR receiver_id = :userId` + `INSERT INTO public.direct_chats`
- **Input Parameters**: `userId: String` / `message: ChatMessageDto`
- **Returned Data**: `Result<List<ChatMessageDto>>` / `Result<Unit>`
- **Authentication Requirements**: Authenticated student
- **Authorization / RLS Assumptions**: `auth.uid() = sender_id OR auth.uid() = receiver_id`
- **Dependencies**: Supabase PostgREST, Supabase Realtime
- **Error Handling**: Encapsulated in `Result`.
- **Backend Migration Recommendation**: **YES** — Migrate to WebSocket / HTTP `GET /api/v1/chat/messages` and `POST /api/v1/chat/messages`.

---

### Operation 14: AI NMC Eligibility Evaluation Engine
- **Feature**: AI Profile & NMC Gazette Compliance Assessment
- **File Path**: `android/app/src/main/java/com/medrussia/app/data/service/GeminiAiService.kt`
- **Class / Function**: `GeminiAiService.analyzeProfileWithGemini(input)`
- **Database Table / RPC / Bucket**: Client Logic / Direct Gemini API integration
- **Operation Performed**: Computes PCB aggregate percentage, category cutoff benchmarks (50% vs 40%), NEET cutoffs (137 vs 107), age validity (>=17 yrs), admission probability, advisory recommendations, and top 4 university recommendations.
- **Input Parameters**: `input: StudentEligibilityInput` (physicsMarks, chemistryMarks, biologyMarks, neetStatus, neetScore, category, studentAge, targetBudget)
- **Returned Data**: `AiEligibilityReport`
- **Authentication Requirements**: Public / Guest permitted
- **Dependencies**: Preloaded `ALL_40_UNIVERSITIES`
- **Error Handling**: Default calculation bounds (`coerceIn(0f, 100f)`).
- **Backend Migration Recommendation**: **YES** — Migrate to `POST /api/v1/eligibility/evaluate`.

---

### Operation 15: 6-Year MBBS Financial Calculator
- **Feature**: Financial Package Estimation & Comparative Analysis
- **File Path**: `android/app/src/main/java/com/medrussia/app/ui/screens/BudgetCalculatorScreen.kt`
- **Class / Function**: Local calculation in Composable body
- **Database Table / RPC / Bucket**: Client Calculation / Static Rates
- **Operation Performed**: Calculates itemized 6-year total fees in INR and RUB (RUB to INR rate 0.95), hostel, mess, living expenses, 1st-year arrival package, and compares against 85 Lakh Indian private college benchmark.
- **Input Parameters**: `selectedUniId`, `selectedMealPlan`, `selectedLivingTier`, `isCurrencyInr`
- **Returned Data**: Total 6-year cost, annual itemized breakdown, total savings.
- **Authentication Requirements**: Public
- **Backend Migration Recommendation**: **YES** — Migrate to `POST /api/v1/calculator/estimate`.

---

## 9. Recommended MedRussia Platform API Endpoint Mapping

| Android Client Feature | Current Direct Backend Call | Target MedRussia Platform API Endpoint | Method |
| :--- | :--- | :--- | :--- |
| **User Sign Up** | `auth.signUpWith(Email)` + `postgrest["users"].upsert` | `/api/v1/auth/signup` | `POST` |
| **User Login** | `auth.signInWith(Email)` + `postgrest["users"].select` | `/api/v1/auth/login` | `POST` |
| **User Logout** | `auth.signOut()` | `/api/v1/auth/logout` | `POST` |
| **Get My Profile** | `postgrest["users"].select(id = auth.uid())` | `/api/v1/users/me` | `GET` |
| **Update My Profile** | `postgrest["users"].upsert` | `/api/v1/users/me` | `PUT` |
| **Upload Avatar** | `storage["kyc-vault"].upload` + `vault_documents.upsert` | `/api/v1/users/me/avatar` | `POST` |
| **University Directory** | `postgrest["universities"].select()` | `/api/v1/universities` | `GET` |
| **University Details** | `postgrest["universities"].select(id)` | `/api/v1/universities/{id}` | `GET` |
| **Submit Application** | `postgrest["applications"].upsert` | `/api/v1/applications` | `POST` |
| **Get My Application** | `postgrest["applications"].select(student_id)` | `/api/v1/applications/my-dossier` | `GET` |
| **Advance App Step (Admin)**| `postgrest["applications"].update` *(Vulnerable on client)* | `/api/v1/admin/applications/{id}/step` | `PUT` |
| **Upload KYC Document** | `storage["kyc-vault"].upload` + `vault_documents.upsert` | `/api/v1/documents/upload` | `POST` |
| **Get My Documents** | `postgrest["vault_documents"].select(user_id)` | `/api/v1/documents` | `GET` |
| **Get Signed Doc URL** | `storage["kyc-vault"].createSignedUrl` | `/api/v1/documents/{id}/signed-url` | `GET` |
| **Evaluate NMC Eligibility**| Client-side evaluation in `GeminiAiService.kt` | `/api/v1/eligibility/evaluate` | `POST` |
| **Calculate MBBS Budget** | Client-side calculations in `BudgetCalculatorScreen.kt` | `/api/v1/calculator/estimate` | `POST` |
| **Chat Message History** | `postgrest["direct_chats"].select` | `/api/v1/chat/messages` | `GET` |
| **Send Chat Message** | `postgrest["direct_chats"].insert` | `/api/v1/chat/messages` | `POST` |
