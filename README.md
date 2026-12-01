# UCF Main Campus Bike Rack Locator

An Android app that helps cyclists on UCF's main campus find a bike rack **with space available** before they arrive. Riders see every rack on a map, color-coded by how full it is, and can report a rack's occupancy in a few taps so the next rider knows what to expect.

Built as a team course project.

## Features

| Feature | What it does |
|---|---|
| **Interactive map** | Shows all main-campus bike racks as dots, colored by current occupancy. Updates live when anyone submits a report. Gray = no reports yet. |
| **Occupancy reporting** | Tap a rack to see its status (bar plus text label) and when it was last reported. Signed-in users report one of five levels: Empty, Low, Half Full, Nearly Full, Full. |
| **Rack quality rating** | Signed-in users mark a rack Recommended or Not recommended. One rating per user per rack, and users can change or remove it. |
| **Rack list** | Searchable list of every rack (by name or occupancy word) with filter buttons for each occupancy level. |
| **Accounts** | Sign up and log in with a username and password. |
| **Profile** | Name, join date, report history (newest first), and log out. |

The status is always shown as text as well as color, so it does not rely on color alone.

## Tech stack

- **Android (Java)**, minSdk 26, built in Android Studio
- **Firebase Authentication** (email/password under the hood) and **Cloud Firestore** (database)
- **Google Maps SDK for Android**
- Rack locations seeded from the **UCF GIS Site Furnishings dataset** (public ArcGIS hub), filtered and exported from ArcGIS Pro
- Node.js one-time script (`rack-import/`) to load the racks into Firestore

## Screens

| Screen | Class | Purpose |
|---|---|---|
| Login | `LoginActivity` | Sign in with username and password |
| Sign up | `SignUpActivity` | First name, last name, username, password |
| Map | `MainActivity` | Live color-coded rack dots; tap one to open it |
| Occupancy | `OccupancyActivity` | View and update a rack's occupancy; rate the rack |
| Rack list | `SearchActivity` | Search and filter all racks |
| Profile | `ProfileActivity` | Account info, report history, log out |

Shared code: `BikeRackRepository` (all Firebase calls), `RackStatus` (the five occupancy levels), `InputValidator` (username/password rules).

## Data model (Firestore)

| Collection | Document ID | Fields |
|---|---|---|
| `racks` | rack `feature_ID` | `name`, `latitude`, `longitude`, `feature_ID`, and once reported: `currentStatus`, `lastReportAt` |
| `reports` | auto | `rackId`, `userId`, `level`, `createdAt` |
| `ratings` | `{rackId}_{uid}` | `rackId`, `userId`, `quality` (`recommended` / `not_recommended`), `updatedAt` |
| `users` | Firebase Auth `uid` | `firstName`, `lastName`, `username`, `createdAt` |

Business rules (enforced by `firestore.rules`):

- Anyone can read racks. Only the report flow can change a rack's `currentStatus` and `lastReportAt`.
- A user can create reports only under their own user ID, and reports cannot be edited or deleted.
- A user has at most one rating per rack, and can change or remove only their own.
- A user can read and edit only their own profile.
- Conflicting reports: **the most recent report wins**, and its timestamp is always shown.

## Setup

**You need:** Android Studio (latest), JDK 11+, Node.js LTS, a Google account.

1. **Clone** the repo and open it in Android Studio.
2. **Create a Firebase project** (console.firebase.google.com):
   - Add an Android app with package name `com.example.campus_bike_rack_locator`.
   - Download `google-services.json` and put it in `app/`.
   - Build, then Authentication, then enable **Email/Password**.
   - Build, then Firestore Database, then create the database.
   - In the Firestore **Rules** tab, paste the contents of `firestore.rules` and **Publish**.
3. **Get a Maps API key:** in Google Cloud Console, enable **Maps SDK for Android**, create an API key, and restrict it to this app's package name and your debug SHA-1. Add it to `local.properties` (this file is git-ignored):
   ```
   MAPS_API_KEY=your_key_here
   ```
4. **Load the rack data** (one time):
   ```
   cd rack-import
   npm install firebase-admin csv-parse
   ```
   Download a service account key (Firebase Console, Project settings, Service accounts, Generate new private key), save it as `rack-import/serviceAccountKey.json`, then:
   ```
   node import_rack.js
   ```
   It should print `Done. Wrote 92, skipped 0.` Re-running is safe: existing occupancy data is kept. **Delete the service account key when you are done.**
5. **Run:** sync Gradle, then run on an emulator or phone (API 26+ with Google Play services).

## Running the tests

Unit tests (no device needed):

```
./gradlew testDebugUnitTest      # Windows: gradlew.bat testDebugUnitTest
```

Or in Android Studio: right-click `app/src/test` and choose **Run Tests**.

They cover the occupancy levels (`RackStatusTest`) and the sign-up rules (`InputValidatorTest`), including a check that the level keys match the Firestore rules.

### Manual test checklist

1. Sign up, then log out and log in again.
2. Map shows rack dots. Tap one and submit a report. The dot changes color.
3. The report appears at the top of the profile history.
4. Rack list: search for a building, then use the occupancy filters.
5. Rate a rack, change the rating, then remove it.
6. Rotate the phone on every screen.
7. Log in on a second device and confirm updates appear live.

## Project structure

```
app/src/main/java/.../campus_bike_rack_locator/   Activities + shared classes
app/src/main/res/layout/                          Screen layouts
app/src/test/java/.../campus_bike_rack_locator/   Unit tests
rack-import/                                      ArcGIS CSV export + Firestore import script
firestore.rules                                   Firestore security rules
```

## Security notes

- Never commit `serviceAccountKey.json`, `local.properties`, or `secrets.properties` (all are in `.gitignore`).
- `google-services.json` is not secret (Firestore rules protect the data), but share it with teammates privately.
- Usernames are converted to a hidden email (`jdoe` becomes `jdoe@bikerack.example`) because Firebase Auth signs in with email. There is no password reset, since that address is not a real inbox.

## Limitations and future work

- No password reset (see above).
- Ratings are shown only on the rack's screen, not yet on the map or as a list filter.
- Occupancy relies on rider reports, so racks nobody reports on show as gray.
- Limited to UCF main campus and bike racks.



## Data source

Rack locations: UCF Landscape and Natural Resources, Site Furnishings dataset (12-17-2025), via UCF's public ArcGIS hub. Note: Name of racks needed to be manually added.
