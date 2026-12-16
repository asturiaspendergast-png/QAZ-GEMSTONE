# QAZ GEMSTONE — Canonical Beta Version Policy (`Beta_Version 1.0` / `versionName = 1.00` / `versionCode = 1`)

## 1. Single Canonical Version Source (`/config/qaz-version.properties`)

All active release version values derive from `/config/qaz-version.properties`:

```properties
beta.channel=Beta
beta.releaseOrdinal=100
android.versionCode=1
android.versionName=1.00
android.minObservedVersionCode=1
```

`app/build.gradle.kts` must mirror these values (`versionCode = 1`, `versionName = "1.00"`). `scripts/validate_beta_release.py` and `scripts/release_preflight.sh` fail on any drift.

## 2. Deterministic Integer Ordinal Progression

Version labels use integer arithmetic (`major = ordinal / 100`, `minor = ordinal % 100`) and never floating-point math. The Android code moves forward by one per ordinal: `versionCode = ordinal - 99`.

| `beta.releaseOrdinal` | Formatted Beta label | Monotonic `android.versionCode` |
|---|---|---|
| `100` | `Beta_Version 1.0` | `1` |
| `101` | `Beta_Version 1.01` | `2` |
| `102` | `Beta_Version 1.02` | `3` |
| `110` | `Beta_Version 1.10` | `11` |
| `199` | `Beta_Version 1.99` | `100` |
| `200` | `Beta_Version 2.0` | `101` |

## 3. Immutable Identity & Historical Preservation Rules

- `applicationId = "com.aistudio.qazgemstone.kxmpzq"` and `namespace = "com.example"` are immutable.
- `android.versionCode` starts at the clean reset baseline `1` (`android.minObservedVersionCode = 1`) and only moves forward (`1 -> 2 -> 3 ...`). `0` and negative codes are rejected by the validator, the Gradle guard and `QazVersionProgressionGateEngine`.
- **Clean-reset caveat:** `versionCode = 1` is valid for fresh installs, sideloads and a new Play Console listing. A Play Console listing that already published a higher code (for example `23` or `24`) rejects `versionCode = 1`; that listing must publish a code above every code already released instead.
- Historical roadmaps and release records under `docs/old_version_records/` are preserved unchanged for backtracking.
