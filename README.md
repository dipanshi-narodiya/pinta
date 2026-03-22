# 📌 Pinta — Pinterest Clone for Android

A full-featured Pinterest-inspired Android app built with **Material Design 3** and **Firebase** backend.

---

## ✨ Features

| Feature | Details |
|---------|---------|
| 🔐 Authentication | Email/Password sign up & login via Firebase Auth |
| 🏠 Home Feed | Staggered masonry grid with shimmer loading |
| 🔍 Explore | Real-time search across pins by title |
| 📌 Create Pins | Pick & crop images, add title/description/tags/link |
| 💾 Save Pins | Save/unsave with Firestore real-time updates |
| 💬 Comments | Per-pin comments with user avatars |
| 👤 Profiles | View user profiles, follow/unfollow, see stats |
| 🗂️ Boards | Create and manage pin collections |
| 📂 Firebase Storage | Images stored and served via Firebase CDN |
| 🎨 Material Design 3 | Cards, chips, bottom nav, FAB, text fields |

---

## 🏗️ Project Structure

```
app/src/main/java/com/pinta/app/
├── activities/
│   ├── SplashActivity.java       — Launch screen, auto-routes
│   ├── AuthActivity.java         — Login / Sign Up with tabs
│   ├── MainActivity.java         — Bottom nav host
│   ├── PinDetailActivity.java    — Full pin view + comments
│   ├── CreatePinActivity.java    — Create new pin with image
│   └── ProfileActivity.java      — User profile + follow
├── fragments/
│   ├── HomeFragment.java         — Feed with categories
│   ├── SearchFragment.java       — Search pins
│   ├── NotificationsFragment.java
│   └── ProfileFragment.java
├── adapters/
│   ├── PinsAdapter.java          — Staggered grid adapter
│   └── CommentAdapter.java       — Comments list adapter
├── models/
│   ├── Pin.java
│   ├── User.java
│   ├── Board.java
│   └── Comment.java
└── utils/
    └── FirebaseHelper.java       — All Firebase operations
```

---

## 🚀 Quick Start

### Prerequisites
- Android Studio Hedgehog (2023.1.1) or newer
- JDK 11+
- Android device / emulator (API 24+)
- Firebase account

### Setup
```bash
# 1. Clone or extract the project
cd Pinta

# 2. Follow FIREBASE_SETUP.md to configure Firebase
#    and place google-services.json in /app/

# 3. Open in Android Studio
# File > Open > select Pinta folder

# 4. Sync Gradle
# Android Studio will prompt to sync — click "Sync Now"

# 5. Run
# Click the green Run button or press Shift+F10
```

---

## 📦 Key Dependencies

```gradle
// UI
com.google.android.material:material:1.11.0      // Material Design 3
de.hdodenhof:circleimageview:3.1.0               // Circular avatars
com.makeramen:roundedimageview:2.3.0             // Rounded pin images
com.facebook.shimmer:shimmer:0.5.0               // Loading shimmer

// Images
com.github.bumptech.glide:glide:4.16.0           // Image loading
com.github.yalantis:ucrop:2.2.8                  // Image cropping

// Firebase
firebase-auth                                     // Authentication
firebase-firestore                                // Database
firebase-storage                                  // Image storage
firebase-analytics                                // Analytics

// Animation
com.airbnb.android:lottie:6.1.0                  // Lottie animations

// Navigation
androidx.navigation:navigation-fragment:2.7.5    // Navigation component
```

---

## 🎨 Color Palette

| Color | Hex | Usage |
|-------|-----|-------|
| Pinta Red | `#E60023` | Primary brand, buttons, FAB |
| Red Dark | `#AD081B` | Status bar, pressed states |
| Black | `#111111` | Primary text |
| Dark Gray | `#333333` | Secondary text |
| Gray | `#767676` | Hint / muted text |
| Light Gray | `#EFEFEF` | Backgrounds, chips |
| Saved Green | `#4CAF50` | Saved pin button |

---

## 🔒 Security Notes

- All Firestore reads require authentication
- Users can only modify their own documents
- `savedBy` and `saveCount` fields can be updated by any authenticated user
- Storage uploads require authentication and have 10MB size limit
- Proguard keeps all model classes for Firestore deserialization

---

## 📸 Screens

1. **Splash** — Pinta logo on red background
2. **Auth** — Tabbed login/signup with Material text fields
3. **Home** — Staggered masonry grid, category chips, pull-to-refresh
4. **Search** — Search bar + trending/results grid
5. **Create Pin** — Image picker, crop, form fields, tags
6. **Pin Detail** — Full image, save button, user info, comments
7. **Profile** — Avatar, stats (pins/followers/following), pin grid

---

## 📄 License

MIT License — Free to use and modify for personal or commercial projects.
