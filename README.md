# DISCIPLY — Android app planner

Phase 2 Android source code. This is a work in progress: it currently contains the schedule evaluator, Room data models/DAO, app-enforcement service, exact-alarm scheduler, boot/time-change receiver, minimal permission-status screen, and unit tests.

The full Home, Freezer, Planner, Focus, Insights and Settings screens are not yet implemented. The project has not yet been compiled or tested, so build issues may remain.

## Build

Open the `ap-planner/` directory in Android Studio, or run from that directory:

```bash
gradle testDebugUnitTest assembleDebug
```

Requirements: JDK 17 and Gradle 8.9.

GitHub Actions is configured to run the same build and unit tests on pushes and pull requests.

## Current limitations

- Apps may briefly appear before being blocked.
- The user can disable the accessibility service.
- Temporary schedule expiry does not yet arm its own alarm.
