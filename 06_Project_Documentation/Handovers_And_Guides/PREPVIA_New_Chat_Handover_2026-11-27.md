# PREPVIA Android handover
27 November 2026 · Sachendra Choudhary

## Start here

PREPVIA is an existing Kotlin Android app for NEET and JEE preparation. The current request is to review the **upgraded Android UI/UX**. In the latest Part 7 device check, the regular PREPVIA app (reported as version 1.1.0, build 2) opened already signed in on the Motorola Edge 60 Pro. The first screen showed “YOUR NEET Preparation Data”. Questions and answer options displayed, and advancing to the next question worked. Sachendra reported that the app still looked like the old version and asked to move on from the basic smoke test. The redesign implementation, preview location, and upgraded APK have yet to be verified.

The conversation-limit screenshot shows an earlier checkpoint. Step 85A.3B was subsequently run according to the recovered conversation, and the project moved through later recovery and GitHub checkpoints. Resume the Android design work from the latest Part 7 instruction.

## Recovery and migration history

| Checkpoint | Recorded outcome |
| --- | --- |
| Step 85A.2 | Protected baseline 11/11 matched. Original and restored source 324/324 matched. The isolated test inventory showed 73 test source files and one asset. |
| Step 85A.3A | Dependency readiness returned REVIEW REQUIRED for AndroidX Test Core 1.6.1. Recorded checks included 1,417 Gradle cache files and three Robolectric artifacts matched. |
| Step 85A.3B | The read-only investigation found matching AndroidX Test Core 1.7.0 artifacts in both caches and metadata only for 1.6.1. The recovered conversation shows exit code 0. |
| Later 85A diagnostic | The saved transcript shows Step 85A.3F finding the Gradle 9.3.1 launcher and Step 85A.3E running the dependency diagnostic. |
| Phase C.8.8–C.8.10 | The recovered conversation records 245/245 offline tests passed in C.8.8 and that C.8.10 closed with original and restore source 324/324 matched and recovery archive verification passed. These counts apply to the isolated recovery checkpoint. |
| Phase D | The recovered user acceptance records a completed migration to private repository sachendrachoudhary-cmyk/PREPVIA-Android, default branch main, with 324 verified files. Accepted commit 4feec3b523f4e40390ec9688956b07b13b5fd089. Confirm the branch and any later commits before code work. |
| Coupon development | A separate local coupon backend and .coupondev app flow were reported. The device preview showed one day of complimentary access and the user reported redemption. The access-expiry confirmation and deployment status are still to be verified if coupon work resumes. |

Original evidence includes the [Step 85A.2 PowerShell transcript](https://chatgpt.com/library?file_id=libfile_be37209792a48191856cb1a141607eb7&account_id=personal) and the [later 85A dependency transcript](https://chatgpt.com/library?file_id=libfile_c8ad8d6488408191828c8805b3fc415a&account_id=personal). The Phase C closeout and Phase D commit above come from recovered conversation records. No new filesystem, repository, APK, or device verification was performed for this handover.

## Working environment

- Recorded original Windows project folder — D:\AI Learning\AI_PROJECTS\AI_Teaching_Engine (PREPVIA)\Final APP (As on 04.10.2026)\PREPVIA-Phase2-Recovery-Backup-20261017-103837
- Isolated C.8 recovery root — %LOCALAPPDATA%\PREPVIA-C8-Restore-8d464dc4d86f
- Recorded repository — sachendrachoudhary-cmyk/PREPVIA-Android
- Tools — PowerShell, Android Studio, Gradle and ADB. The app uses Kotlin, Jetpack Compose, MVVM, Room and Flow. Read the current Gradle files, manifest and variant configuration before preparing builds.
- Regular Android package seen in Part 7 — com.aistudio.neetteachingengine.kpvztx. Confirm the target variant before any install. Preserve the existing sign-in and learner data.

## UI/UX scope and next action

1. Locate the latest UI specification, Android prototype, or branch and identify what can already be previewed. If the latest design is still a document or concept, prepare a separate visual preview. The [existing PREPVIA design reference](https://chatgpt.com/library?file_id=libfile_4c4956f7c7cc8191abecf01273e29862&account_id=personal) dates from October and its relation to the latest requested design needs confirmation.
2. Start the visual review with the signed-in student dashboard, subject/chapter selection and the practice question screen. Use the recorded light theme with Ink/Navy #0F1B3D, Marigold #F5A524 and Paper #F7F6F2. Subject colors are Biology #1A8A5F, Physics #2F6FED, Chemistry #7A4FD6 and Mathematics #2F8A9E. Show what the upgraded screens look like so Sachendra can review them.
3. Keep source edits behind explicit approval. Preserve current navigation, learning behavior, assessment state, data isolation, authentication, recovery evidence and release artifacts. Give Windows instructions one PowerShell step at a time. Validate the upgraded Android UI on the Motorola before Play upload. Closed testing comes before public release.

## Records to add if available

- **Latest Android design or prototype** — approved scope, file or branch location, and any APK or screenshot that shows the upgraded screens.
- **Latest Part 7 exchange** — copy the messages around the request to move past the smoke test and any reply that identifies the next UI deliverable.
- **Recovery and GitHub evidence** — add the C.8.10 closeout, recovery manifest and Phase D verification if the next task touches source, recovery or release.
- **Build and release handover** — record active checkout and branch, target variant, latest APK and verification results, Play Console owner and track, signing key custody and recovery, repository administrators, and ownership of authentication, AI, backend, billing and deployment services. Mark each as confirmed or pending. Record owners and secure recovery locations while keeping passwords, API keys and signing files in their approved secure locations.

## Paste this in the new chat

> Continue PREPVIA Android using the attached handover. My latest request is to see the upgraded UI/UX on Android. I already verified that the regular app opens, displays the questions and answer options, and advances to the next question. The app still has its old design. Start by checking what upgraded design or prototype is available and showing the dashboard, subject/chapter selection and question screen. Treat Step 85A.3B as an earlier recovery checkpoint. Ask before editing the working Android source and give me one PowerShell step at a time if you need me to run anything.
