# Taylorian Campus Hub — Android Mobile Application

**ITS62204 Mobile Applications Development — Assessment 2 (Group 03)**
*School of Computer Science, Taylor's University*

## Project Overview

**Taylorian Campus Hub** is a native Android application written in Java that brings scattered campus opportunity information at Taylor's University into one place. It covers three activities:

1. **Campus event discovery** – browse published campus events, their venues and booth availability.
2. **Booth rental management** – student entrepreneurs and external businesses apply to rent booths at events; organizers approve or reject applications.
3. **Event-related part-time jobs** – booth owners with approved booths post temporary jobs; students apply and track their applications.

The application supports **UN Sustainable Development Goal 8 (Decent Work and Economic Growth)** by encouraging student entrepreneurship and flexible youth employment.

## Features by Role

| Role | How the account is created | Main features |
|---|---|---|
| **Guest** (not logged in) | – | Browse events, available booths and open jobs; search; view event details and venue location |
| **Student** | Self-registration | Apply for part-time jobs, apply for booths, track application status, edit profile |
| **Booth Owner** | Self-registration | Apply for booths, post and manage jobs for approved booths, accept/reject job applicants |
| **Organizer** | Created by an Admin | Create, edit and delete events; review booth applications for their events |
| **Admin** | Seeded demo account | Manage organizer accounts, set user accounts to Active / Inactive / Frozen / Blocked, review all booth applications |

## Development Environment

| Item | Value |
|---|---|
| IDE | Latest stable Android Studio (the project uses Android Gradle Plugin 9.4.1) |
| Language | Java (source/target compatibility: Java 11) |
| Build system | Gradle (Kotlin DSL, `build.gradle.kts`) |
| Compile / Target SDK | API 37 |
| Minimum SDK | API 24 (Android 7.0) |
| Database | Local SQLite via `SQLiteOpenHelper` (created on first launch) |
| Main libraries | AndroidX AppCompat, Material Components, RecyclerView, ConstraintLayout |
| Recommended emulator | Pixel device image **with Google Play** (so the Google Maps app is available), recent API level |

## How to Build and Run

1. Clone the repository:
   ```bash
   git clone https://github.com/Aylar-Soyunova/TaylorianCampusHub.git
   ```
2. Open the project folder in Android Studio.
3. Let Gradle sync finish (or use **File › Sync Project with Gradle Files**).
4. Select an emulator or a connected phone and click **Run ▶**.

### Install the provided APK

The APK in the submission archive can be installed on any device or emulator running **Android 7.0 (API 24) or later**. Drag it onto a running emulator, or copy it to a phone and allow installation from unknown sources.

## Demo Login

The database is created on first launch and seeded with one administrator account:

| Role | Email | Password |
|---|---|---|
| Admin | `admin@campushub.example.com` | `CampusAdmin#2026` |

- **Student** and **Booth Owner** accounts: tap **Sign in › Register** in the app.
- **Organizer** accounts: log in as Admin and create one from the admin dashboard.

## Permissions

| Permission | Why it is needed |
|---|---|
| `ACCESS_FINE_LOCATION` / `ACCESS_COARSE_LOCATION` | Show the user's current position on the Campus Venue Location screen |
