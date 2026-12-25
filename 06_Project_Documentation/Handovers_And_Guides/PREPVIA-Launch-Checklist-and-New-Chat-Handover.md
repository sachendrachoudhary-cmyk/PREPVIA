# PREPVIA launch checklist and new-chat handover

**Checkpoint recorded on 12 December 2026 (IST)**  
**Owner:** Sachendra Choudhary  
**Product:** Android NEET and JEE exam preparation for Class 11–12 students. PREPVIA is the current testing name.  
**Goal:** Finish the agreed work, clear and approve a new name and logo, and upload a signed rebranded update to the existing Google Play app. Move from Internal testing to Closed testing and then to production after the applicable checks.

## Verified checkpoint

| Area | Status |
|---|---|
| Play build | PREPVIA 1.1.1, version code 3, was published on the Internal testing track on 4 December 2026. This is the last confirmed Play release. App ID `com.aistudio.neetteachingengine.kpvztx`. |
| Feedback | On 12 December the owner reported no negative comments from testers so far. Earlier install errors were reported. Their resolution and independent coverage of critical flows have yet to be confirmed. |
| Existing live feature | The internal build has the NEET Biology Weekly Challenge (50 questions, 50 minutes), with a 10-minute result delay. The full Sunday NEET and JEE flows are pending. |
| Development | Three Sunday patches are applied to the Windows development copy. The forced run of the specific full NEET integration test was confirmed by its test report. It verified a single 180-question NEET paper per slot, early-start rejection, and a common close for late starters. Pending-result checks are present. Rerun both complete Sunday suites together on the final candidate. |
| Pilot dependencies | NEET student-facing entry, trial flow and device checks, server-controlled exam and result timing, JEE Main combined paper and typed answers, and reminder delivery are still pending. |
| Branding | An India-facing exam platform uses PrepVia.app. ABHYAVON is a leading candidate only. Trademark clearance, domain availability, final name and product logo approval are open. TARKAVON and UNNATAVON were alternative candidates. Nirmivio Labs is the separate company brand. |
| Authentication | Google Sign-In worked on a USB-tested build for returning and new accounts. Confirm fresh installation, Google Sign-In and account isolation on the Play-installed candidate. |
| Owner tools | Content Studio and Quality Intelligence exist as development tools. The private coupon prototype demonstrated a one-day complimentary grant on a phone. Owner dashboard production access, coupon expiry and deployment, and paid discount flows remain open. |

## Work to complete, in order

The Sunday Test remains the development priority. Name clearance and logo preparation can run alongside it. Apply the new branding after approval, then package it with the release candidate.

1. **Confirm the current test baseline.** Collect one explicit pass record for a clean Play install and one for an update over an earlier Play build. If installation still fails, record the device, Android version, opted-in Google account status, prior installation source, and installer error. Verify returning and new sign-ins, mobile and exam setup, separation between learners and courses, and retained progress. Treat the absence of complaints as feedback received so far.
2. **Finish the NEET Sunday flow.** Connect signed-in learner access at Home → Weekly Challenge to the 180-question NEET paper. Test with a trial learner on Motorola Edge 60 Pro. Schedule opens Sunday 11:00 AM IST, closes 2:00 PM IST, results at 2:30 PM IST. Verify countdown, saved answers after backgrounding/reopening, late entry with only remaining time, manual submission, offline interruption, timeout/automatic submission, duplicate protection and pending results. Keep score, ranking and explanations unavailable across all student-facing routes until release. Use a simulated window for development and test a real scheduled window before claiming end-to-end verification.
3. **Implement server-controlled Sunday exams and finish JEE Main.** Use server time for the common paper, availability, official close, submission and release. Freeze each week's paper and answer key, separate NEET and JEE cohorts, and keep trial access for the enrolled course. For JEE Main Paper 1, build 75 questions across Physics, Chemistry and Mathematics, with 20 MCQs and five typed numerical answers per subject under the confirmed exam pattern. Validate the numerical questions and answers before release. Existing subject mocks are insufficient to stand in for the combined paper. Confirm whether JEE Advanced is included in launch scope, as its format remains open.
4. **Add automatic exam reminders.** Send opted-in registered learners, including trial users, a WhatsApp reminder at 9:00 AM IST for their 11:00 AM exam. Include exam, date, time and an Open Sunday Test button. Use an approved WhatsApp Business Platform sender and message template. SMS is a possible configured fallback, subject to the approved channel and learner preferences. Use a verified Android App Link on a domain we control. Before opening it shows the countdown, during the window it opens the exam, and after sign-in it preserves that destination. If the app is absent, use a web page with the Play link. Verify sender, consent, retries, duplicates and actual delivery on test numbers. Keep promotions separate from exam reminders.
5. **Finish the owner and commercial flows for the agreed launch scope.** Build a private owner dashboard for student support, entitlements, coupons and content review. Reuse the 27 November coupon checkpoint. Verify one-use and limited-use rules, expiry, deactivation and restoration. If paid plans and discounts are included in the public release, validate Google Play Billing offers, checkout, renewal, cancellation, refund and restoration. Earlier pricing ideas (7-day trial, ₹99 monthly, ₹499 six months, ₹999 yearly) are historical and need confirmation before publishing.
6. **Complete academic and product QA.** Review NEET and JEE lessons, notation, diagrams, practice banks, answer keys and explanations. Verify that retakes vary appropriately and that the AI Tutor handles the actual question. Run the Sunday test suites and core regressions, then a Play-installed candidate smoke test. Check Android 24+ coverage against the actual supported-device configuration, account isolation, interruption handling, and access to student features. Review installer, crash and device signals in Play Console. Keep development-only screens out of student navigation.
7. **Clear and approve the new brand.** Search the exact and phonetic name in India, especially Classes 41 and 9, and check education use and the relevant domain. Review candidate mark risks before spending on branding. Obtain owner approval for the final name and product logo. Prepare a Play icon, Android adaptive icon, screenshots, feature graphic, descriptions and release notes. Update launcher label, in-app name, splash/logo, store listing, privacy and support pages, reminder templates and shareable PDF. Use accurate screenshots of the actual candidate.
8. **Prepare Play compliance and the signed release bundle.** Check the current Console requirements, target API, permissions and SDK declarations. Complete privacy policy, Data safety, content rating, audience, ads declaration and reviewer-access instructions as applicable. Verify account deletion inside the app and through the Play-listed web request link for an app with account creation. Keep the current application ID, Play App Signing setup, upload key and Firebase identity. Build a signed AAB with a version code higher than the highest in Console (4 only if 3 is still the highest). Verify signature, package, update behavior and Google Sign-In via the actual Play distribution.
9. **Upload in stages.** Upload the rebranded candidate to the existing Internal track after verification. Move to Closed testing after critical issues are resolved. Check the Production dashboard for this account's eligibility. If the newer personal-account rule applies, keep at least 12 testers opted in to the Closed test continuously for 14 days, then apply for production access with test evidence. Obtain the owner's approval before public rollout. Review install, sign-in, exam and payment behavior on the distributed build before treating the release as complete.

**Scope decision before upload:** If JEE, reminders, the owner dashboard or commercial functionality slip, confirm explicitly which items may be deferred for the rebranded release, and align store claims with what ships. AI Content Factory 2.0 remains a separate post-launch project.

## Developer handover

### Workspace and build

- **Current Windows development folder:** `C:\Users\S.Choudhary\Downloads\PREPVIA-Sunday-Dev-20261208-175609`. Continue there or make a verified staged copy. Do not overwrite the original test source.
- **Original source of 1.1.1:** `%LOCALAPPDATA%\PREPVIA-Student-UI-b577845b`. The release script used staging overrides for version code and version name. The original source ZIP may still show Gradle defaults 2 and 1.1.0.
- **Stack:** Android Kotlin, Jetpack Compose Material 3, Room, Gradle wrapper 9.3.1, Android Studio bundled JBR, Firebase Auth and Google Sign-In. Android namespace `com.example`. The checked source has minSdk 24 and targetSdk 36.
- **Build environment:** Windows PowerShell. JBR at `C:\Program Files\Android\Android Studio\jbr`, SDK at `%LOCALAPPDATA%\Android\Sdk`, known Gradle cache at `%LOCALAPPDATA%\PREPVIA-C8-Restore-8d464dc4d86f\gradle-home`. Test device is Motorola Edge 60 Pro.
- **Firebase and signing:** Firebase project `prepvia-9f238`. Use the verified configuration and actual Play app-signing certificate for Google Sign-In and Android App Links. Use the existing upload key to sign the AAB. Keystores, passwords, private tokens, user data and private config stay with the owner.
- **Engineering:** Use the existing Compose/MVVM/Room patterns, preserve learner data boundaries, and work in narrow, reversible changes with backups. Save verified source revisions and test receipts. Ask the owner only for critical choices or material blockers.

### Restore files and verify the checkpoint

| Saved file | Purpose |
|---|---|
| [PREPVIA-Source-20261208-174603.zip](https://chatgpt.com/library?file_id=libfile_1afe27d6a1148191980fc75894bd0fe9&account_id=personal) | Source-only baseline before the three Sunday changes. Prefer the current Windows development copy if accessible. |
| [PREPVIA-Sunday-Schedule-1.1.1.patch](https://chatgpt.com/library?file_id=libfile_5ce5871ade608191bd16a4bfa725dcdf&account_id=personal) | Patch 1. Sunday calendar and full-paper release timing. |
| [PREPVIA-Sunday-Pending-Results.patch](https://chatgpt.com/library?file_id=libfile_45050ff257f481919ed181855ca3d8e2&account_id=personal) | Patch 2. Withhold scores, rank and result details from the local pending-results screen. |
| [PREPVIA-Sunday-Full-NEET-Integration.patch](https://chatgpt.com/library?file_id=libfile_a77f30dc6c488191a6422ef12abd8cd6&account_id=personal) | Patch 3. Full NEET service and integration test. |
| [PREPVIA-Play-Internal-Bundle-Build-Updated.txt](https://chatgpt.com/library?file_id=libfile_baa076bcf34c819187ef0c1278b1a6ba&account_id=personal) | Previous signed AAB build procedure. Review its assumptions and defaults before using it for the new release. |
| [PREPVIA-Pending-Implementation-Backlog.md](https://chatgpt.com/library?file_id=libfile_165c40c5068481918de849b64b5f8271&account_id=personal) | Detailed feature backlog and checkpoint. |
| [PREPVIA-App-Overview.pdf](https://chatgpt.com/library?file_id=libfile_46ae004e5c6c8191a4a4d535177d705c&account_id=personal) | Earlier sharing PDF. Replace its name and screenshots after branding is approved. |

Recovery order is the source ZIP, then patches 1, 2 and 3 in a fresh development copy. The ZIP has Windows-style path separators. If replaying, run Git from a Git root at the actual development project path, use `git apply --check` followed by `git apply --verbose`, and check the expected source markers. An earlier apply exited successfully while skipping files in a nested checkout. Do not reapply patches to the already-patched development copy.

The source export excluded `.env.example`. For a build, copy the verified template from the original local project. The export also excluded Firebase configuration by design. A warning about missing `google-services.json` did not block the local unit tests. Use the verified variant configuration for device sign-in tests.

- Service entry point: `TeachingEngineRepository.prepareFullNeetSundayExam`. Related source: `SundayExamSchedule.java`, `SundayExamService.kt`, `UnifiedLearningPriorityService.kt`, `AssessmentEngineService.kt`.
- Tests: `com.example.SundayExamScheduleTest` and `com.example.Phase3ESundayExamValidationTest`. Specific confirmed case: `preparesOneFullNeetPaperAndCapsLateStartsAtOfficialClose`. Also verify `pendingSundayResultDoesNotExposeScoresBeforeRelease`.
- Run `:app:testDebugUnitTest` with the relevant `--tests` filters. On a disputed run, force execution and check the XML for the named testcase and absence of failure, error or skipped. A build with all tasks up to date alone is insufficient evidence for a new test.
- The development timetable and local result screen tests do not prove production scheduling, server access control, or on-device delivery. Keep these as release gates.

### Verification references

- [NTA JEE Main 2027 information bulletin](https://cdnbbsr.s3waas.gov.in/s3f8e59f4b2fe7c5705bf878bbd494ccdf/uploads/2026/10/202610241890224107.pdf)
- [Android App Links](https://developer.android.com/training/app-links/about)
- [WhatsApp Business Messaging Policy](https://whatsappbusiness.com/policy/)
- [IP India trademark search](https://www.ipindia.gov.in/trade-marks-before-you-apply-search-existing-trademarks)
- [Google Play app review preparation](https://support.google.com/googleplay/android-developer/answer/9859455)
- [Google Play account deletion requirements](https://support.google.com/googleplay/android-developer/answer/13327111)
- [Google Play Closed testing and production access for new personal accounts](https://support.google.com/googleplay/android-developer/answer/14151465)
- [Android app update identity and signing](https://developer.android.com/google/play/app-updates)

## Message to paste in a new chat

> Continue my Android NEET/JEE app project from the attached PREPVIA launch checklist and handover. Read it and its latest linked backlog first, and use the development checkout and evidence identified there. Resume at the first unfinished Sunday Test step: connect the verified full NEET paper to Home → Weekly Challenge and verify the student flow. The new brand is still pending approval and the existing Google Play listing and app ID must be retained. Keep changes in development until tested. Proceed autonomously on routine work and ask me only for critical decisions or blockers.
