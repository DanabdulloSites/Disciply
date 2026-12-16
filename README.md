# DISCIPLY — Android app planner

Phase 2 Android project source. The current implementation includes schedule evaluation, Room persistence models, app-enforcement services, exact-alarm scheduling, boot/time-change reconciliation, a minimal permission-status screen, and unit tests.

> Work in progress: the full Home, Freezer, Planner, Focus, Insights and Settings screens are not yet implemented. The project has not yet been compiled or tested; expect to resolve build issues before release.

## Build

Open the `ap-planner/` directory in Android Studio, or run `gradle testDebugUnitTest assembleDebug` with Gradle 8.9 and JDK 17.

## Current limitations

- Apps may briefly appear before being blocked.
- The user can disable the accessibility service.
- Temporary schedule expiry does not yet arm its own alarm.
