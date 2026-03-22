# 🔥 Firebase Setup Guide for Pinta

## Step 1 — Create Firebase Project

1. Go to [https://console.firebase.google.com](https://console.firebase.google.com)
2. Click **Add Project** → Name it `Pinta`
3. Disable Google Analytics (optional) → Click **Create Project**

---

## Step 2 — Add Android App

1. Click the **Android icon** (Add app)
2. Enter:
   - **Package name:** `com.pinta.app`
   - **App nickname:** Pinta
   - **Debug signing certificate SHA-1:** (run `./gradlew signingReport` to get it)
3. Click **Register app**
4. Download `google-services.json`
5. Place `google-services.json` inside `/app/` folder (replacing the `.template` file)

---

## Step 3 — Enable Authentication

1. Firebase Console → **Authentication** → **Get Started**
2. Under **Sign-in method**, enable:
   - ✅ **Email/Password**
3. Click **Save**

---

## Step 4 — Create Firestore Database

1. Firebase Console → **Firestore Database** → **Create database**
2. Choose **Start in production mode** → Select your region → **Enable**
3. Go to **Rules** tab and paste these rules:

```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {

    // Users — anyone can read; only owner can write
    match /users/{userId} {
      allow read: if request.auth != null;
      allow write: if request.auth != null && request.auth.uid == userId;
      // Allow follow/unfollow field updates from any logged-in user
      allow update: if request.auth != null &&
        request.resource.data.diff(resource.data).affectedKeys()
          .hasOnly(['followers', 'following', 'pinCount']);
    }

    // Pins — anyone logged in can read; only creator can delete
    match /pins/{pinId} {
      allow read: if request.auth != null;
      allow create: if request.auth != null &&
        request.resource.data.userId == request.auth.uid;
      allow update: if request.auth != null &&
        (resource.data.userId == request.auth.uid ||
         request.resource.data.diff(resource.data).affectedKeys()
           .hasOnly(['savedBy', 'saveCount', 'commentCount']));
      allow delete: if request.auth != null &&
        resource.data.userId == request.auth.uid;
    }

    // Boards — owner only
    match /boards/{boardId} {
      allow read: if request.auth != null &&
        (resource.data.userId == request.auth.uid || !resource.data.isPrivate);
      allow create: if request.auth != null &&
        request.resource.data.userId == request.auth.uid;
      allow update, delete: if request.auth != null &&
        resource.data.userId == request.auth.uid;
    }

    // Comments — anyone logged in can read/create; only owner can delete
    match /comments/{commentId} {
      allow read: if request.auth != null;
      allow create: if request.auth != null &&
        request.resource.data.userId == request.auth.uid;
      allow delete: if request.auth != null &&
        resource.data.userId == request.auth.uid;
    }
  }
}
```

4. Click **Publish**

---

## Step 5 — Create Firestore Indexes

Go to **Firestore → Indexes → Composite** and add:

| Collection | Fields | Order |
|------------|--------|-------|
| `pins` | `userId` ASC, `createdAt` DESC | — |
| `pins` | `title` ASC, `title` ASC | — |
| `comments` | `pinId` ASC, `createdAt` ASC | — |
| `boards` | `userId` ASC, `createdAt` DESC | — |

---

## Step 6 — Enable Firebase Storage

1. Firebase Console → **Storage** → **Get Started**
2. Choose **Start in production mode** → Select region → **Done**
3. Go to **Rules** tab and paste:

```javascript
rules_version = '2';
service firebase.storage {
  match /b/{bucket}/o {

    // Pin images — authenticated users can upload, anyone can read
    match /pins/{fileName} {
      allow read: if true;
      allow write: if request.auth != null
        && request.resource.size < 10 * 1024 * 1024  // max 10MB
        && request.resource.contentType.matches('image/.*');
    }

    // Avatar images — only owner can upload
    match /avatars/{userId}/{fileName} {
      allow read: if true;
      allow write: if request.auth != null
        && request.auth.uid == userId
        && request.resource.size < 5 * 1024 * 1024   // max 5MB
        && request.resource.contentType.matches('image/.*');
    }
  }
}
```

4. Click **Publish**

---

## Step 7 — Build & Run

```bash
# Clean and build
./gradlew clean assembleDebug

# Install on connected device
./gradlew installDebug
```

---

## Firestore Data Structure

```
firestore/
├── users/
│   └── {uid}/
│       ├── uid: string
│       ├── displayName: string
│       ├── email: string
│       ├── avatarUrl: string
│       ├── bio: string
│       ├── website: string
│       ├── followers: [uid, ...]
│       ├── following: [uid, ...]
│       ├── pinCount: number
│       └── createdAt: timestamp
│
├── pins/
│   └── {pinId}/
│       ├── id: string
│       ├── title: string
│       ├── description: string
│       ├── imageUrl: string
│       ├── userId: string
│       ├── userName: string
│       ├── userAvatar: string
│       ├── boardId: string
│       ├── boardName: string
│       ├── link: string
│       ├── tags: [string, ...]
│       ├── savedBy: [uid, ...]
│       ├── saveCount: number
│       ├── commentCount: number
│       └── createdAt: timestamp
│
├── boards/
│   └── {boardId}/
│       ├── id: string
│       ├── name: string
│       ├── description: string
│       ├── coverImageUrl: string
│       ├── userId: string
│       ├── isPrivate: boolean
│       ├── pinIds: [pinId, ...]
│       ├── pinCount: number
│       └── createdAt: timestamp
│
└── comments/
    └── {commentId}/
        ├── id: string
        ├── pinId: string
        ├── userId: string
        ├── userName: string
        ├── userAvatar: string
        ├── text: string
        └── createdAt: timestamp
```

---

## Troubleshooting

| Problem | Fix |
|---------|-----|
| `google-services.json` not found | Make sure it's in `/app/` not root |
| Auth not working | Check Email/Password is enabled in Firebase Console |
| Images not uploading | Check Storage rules and file size < 10MB |
| Firestore permission denied | Check rules are published, user is signed in |
| Build fails | Run `./gradlew clean` then rebuild |
