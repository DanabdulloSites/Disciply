# AP Planner (work in progress)
Included: pure schedule logic + 12 unit tests, Room schema, Enforcement (single source of truth),
AccessibilityService blocker, exact-alarm scheduler, boot/time/timezone receiver, WorkManager safety net,
BlockActivity, and a minimal permission-status MainActivity. Gradle build files included (no wrapper).

NOT yet built: full screens (Home, Freezer, Planner, Focus, Insights, Settings), onboarding, Strict Mode,
Focus UI, notifications, usage analytics, app icon.
NOTHING here has been compiled or run. Versions are unverified: expect to fix compile errors first.

Run: `gradle testDebugUnitTest` (or push to GitHub and let Actions run it). Known limits: apps flash briefly before
being blocked; the user can disable the accessibility service; schedule tempUntil expiry does not arm its own alarm yet.
