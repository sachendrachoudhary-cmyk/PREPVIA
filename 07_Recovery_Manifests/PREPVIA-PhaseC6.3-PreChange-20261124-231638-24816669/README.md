# PREPVIA Android

PREPVIA provides NEET and JEE learning, assessment and tutoring workflows on Android.

## Windows development setup

Install Android Studio, a JDK compatible with the Gradle daemon configuration (JDK 25), and Android SDK platform 36 with minor API level 1. Set up SDK discovery on the destination computer through Android Studio or a local, ignored local.properties file. Use the checked-in gradlew.bat launcher and Gradle 9.3.1 wrapper. The app targets API 36 and supports devices from API 24. Java source and target compatibility are 11.

Standard Android debug signing uses the development machine's default debug keystore. For authorized release signing, supply KEYSTORE_PATH, STORE_PASSWORD, KEY_ALIAS and KEY_PASSWORD through protected build infrastructure. All four are required for release signing. A release variant without these inputs is unsigned. Keep keys and passwords outside the checkout.

## Service configuration

For an authorized Firebase environment, provision its approved app/google-services.json separately. Set PREPVIA_FIREBASE_PROJECT_ID in your user Gradle properties to the approved Firebase project ID. The Android verifier derives the issuer and expected audience from that configured project. The remote verification provider stays unavailable without valid project and HTTPS endpoint configuration.

Set PREPVIA_GATEWAY_STAGING_URL and PREPVIA_GATEWAY_PRODUCTION_URL to approved HTTPS endpoints in user Gradle properties. Android uses explicit offline fallback when remote teaching is unavailable. Public entitlement verification keys and rotation policy need separate trusted provisioning. Gemini keys, Firebase Admin credentials and private signing keys remain on the backend or in authorized build secrets.

## Tests

Run local unit tests with PowerShell from the project root. Use --offline once the Gradle and Robolectric dependencies have been provisioned.

    .\gradlew.bat --offline :app:testDebugUnitTest

For the focused Room checks:

    .\gradlew.bat --offline :app:testDebugUnitTest --tests com.example.AssessmentSeedingDataPreservationTest --tests com.example.PhysicsAssessmentRepairPhase2Test --tests com.example.Phase6DProductionDatabaseMigrationValidationTest

The first two suites create their own temporary version-9 databases. They start with the checked-in version-8 schema, run the historical 8-to-9 migration, and populate the resulting database with curriculum and synthetic learning history from a fresh local seed. The duplicate case creates an assessment/question pair with two link rows before exercising the production 9-to-10 migration. Each test owns its disposable directory, which JUnit removes after the test. No learner database input or machine-specific fixture root is required.

The historical greeting screenshot requires a replacement baseline for the current admin navigation screenshot test. Use the reviewed source inventory for migration. A clean restore and build on a separate authorized machine remains required before accepting portability.
