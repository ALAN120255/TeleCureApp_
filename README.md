# 🏥 TeleCure – Android Telemedicine App

> **Your Health, Anytime Anywhere**  
> A full-featured Android telemedicine application built with Kotlin, Firebase, Agora Video SDK, and Room.

---

## 📱 Features

| Feature | Description |
|---|---|
| 🔐 **Auth** | Email/password registration & login via Firebase Auth |
| 👨‍⚕️ **Find Doctor** | Browse/search doctors by specialty with ratings & fees |
| 📅 **Appointments** | Book, view, and manage video/chat consultations |
| 📹 **Video Calls** | Live HD video consultations powered by Jitsi Meet (open-source WebRTC) |
| 💬 **In-App Chat** | Real-time messaging between patient and doctor |
| 🤖 **HealthBot AI** | Symptom checker + health advice chatbot |
| 💊 **Prescriptions** | Digital prescriptions issued by doctors |
| 📁 **Medical Records** | Upload & manage lab reports, X-rays, MRIs |
| 🔔 **Notifications** | Firebase Cloud Messaging push notifications |
| 👤 **Profile** | Patient health profile with photo upload |
| 🗄️ **Offline Cache** | Room database for offline data access |

---

## 🛠️ Tech Stack

- **Language:** Kotlin
- **Architecture:** Activities talk to Firebase directly for most screens; a `repository/` and `viewmodel/` package is scaffolded for an MVVM-style migration but isn't yet wired into the UI
- **Auth & Database:** Firebase Auth + Firestore + Realtime Database
- **Storage:** Firebase Storage
- **Push Notifications:** Firebase Cloud Messaging (FCM)
- **Video Calls:** Jitsi Meet SDK (open-source WebRTC, no account required for development — uses the public meet.jit.si server)
- **Local DB:** Room + SQLite
- **Networking:** Retrofit2 + OkHttp3
- **Image Loading:** Glide
- **UI:** Material Design 3 Components
- **Async:** Kotlin Coroutines + Flow

---

## 🚀 Setup Instructions

### Step 1 — Clone & Open
1. Open **Android Studio** (Flamingo or newer)
2. Select **Open** and navigate to the `TeleCureApp` folder
3. Wait for Gradle sync to complete

### Step 2 — Firebase Setup (REQUIRED)

1. Go to [https://console.firebase.google.com](https://console.firebase.google.com)
2. Click **Add Project** → Name it `TeleCureApp`
3. Click **Add App** → Choose **Android**
4. Enter package name: `com.example.telecure`
5. Download `google-services.json`
6. **Replace** `app/google-services.json` with your downloaded file

#### Enable Firebase Services:
| Service | How to Enable |
|---|---|
| Authentication | Firebase Console → Authentication → Sign-in Methods → Email/Password → Enable |
| Cloud Firestore | Firebase Console → Firestore Database → Create Database → Start in Test Mode |
| Realtime Database | Firebase Console → Realtime Database → Create Database |
| Storage | Firebase Console → Storage → Get Started |
| Cloud Messaging | Automatically enabled |

#### Apply Security Rules:
- **Firestore Rules:** Copy from `firebase_firestore_rules.txt` → Firebase Console → Firestore → Rules
- **Storage + RTDB Rules:** Copy from `firebase_storage_rtdb_rules.txt`

### Step 3 — Video Calls (No Extra Setup Needed)

Video consultations run on the **Jitsi Meet SDK** against the free public
`meet.jit.si` server, so there's no account or App ID to configure for
development — it works out of the box once the app builds. The `AGORA_APP_ID`
constant in `Constants.kt` is a legacy leftover and is not used anywhere in
the code; you can ignore or delete it.

For a real production deployment (handling real patient consultations), you
should self-host your own Jitsi Meet server (or use a managed Jitsi-as-a-
Service provider) rather than relying on the public `meet.jit.si` instance,
both for reliability and patient privacy. Point `VideoConsultationActivity`'s
`serverURL` at your own server when you're ready for that.

### Step 4 — Seed Sample Doctor Data
- Open `firebase_seed_doctors.txt`
- Follow the instructions to add sample doctors to Firestore
- This populates the Find Doctor screen with real browseable data

### Step 5 — Build & Run

```bash
# Sync Gradle
./gradlew clean build

# Install on connected device/emulator
./gradlew installDebug
```

Or press ▶️ **Run** in Android Studio.

---

## 📂 Project Structure

```
TeleCureApp/
├── app/src/main/java/com/example/telecure/
│   ├── activities/          # All 13 screen activities
│   ├── adapters/            # RecyclerView adapters
│   ├── chatbot/             # HealthBot AI engine
│   ├── database/            # Room local database (DAOs + Entities)
│   ├── models/              # Data models
│   ├── network/             # Retrofit + VideoCallService
│   ├── notifications/       # FCM + NotificationHelper
│   ├── repository/          # Firebase data layer
│   ├── utils/               # Constants, DateUtils, SessionManager
│   └── viewmodel/           # MVVM ViewModels
├── app/src/main/res/
│   ├── layout/              # 20+ XML layouts
│   ├── drawable/            # Vector icons + shape drawables
│   └── values/              # Colors, strings, themes, dimens
├── firebase_firestore_rules.txt
├── firebase_storage_rtdb_rules.txt
└── firebase_seed_doctors.txt
```

---

## 🔑 Key Configuration Files

| File | Purpose |
|---|---|
| `app/google-services.json` | Firebase project config (REPLACE with yours) |
| `utils/Constants.kt` | App ID, collection names, keys |
| `app/build.gradle` | All dependencies |

---

## 📸 Screens

1. **Splash** → Auto-navigates to Login or Dashboard
2. **Login / Register** → Firebase Auth with Patient/Doctor selection
3. **Dashboard** → Quick-access grid of all features
4. **Find Doctor** → Searchable + filterable doctor list
5. **Book Appointment** → Date picker, time slot, consultation type
6. **Video Consultation** → Jitsi Meet-powered live video call
7. **Chat** → Real-time Firestore messaging
8. **HealthBot AI** → Keyword-based symptom + advice chatbot
9. **Prescriptions** → Doctor-issued digital prescriptions
10. **Medical Records** → File upload (PDF/Image) to Firebase Storage
11. **Notifications** → FCM notification history
12. **Profile** → Edit personal health info, photo upload, logout

---

## ⚠️ Important Notes

- **Jitsi Meet:** the public `meet.jit.si` server used for development is free with no signup, but isn't intended for production medical use — self-host your own instance before going live
- **Firebase Free Spark Plan:** Generous free limits for development
- **Minimum SDK:** Android 7.0 (API 24)
- **Camera/Mic Permissions:** Requested at runtime for video calls
- The `google-services.json` placeholder **MUST** be replaced before building

---

## 📞 Permissions Required

```xml
INTERNET, CAMERA, RECORD_AUDIO, MODIFY_AUDIO_SETTINGS, ACCESS_NETWORK_STATE,
BLUETOOTH (≤ API 30), BLUETOOTH_CONNECT, READ_EXTERNAL_STORAGE (≤ API 32),
WRITE_EXTERNAL_STORAGE (≤ API 29), VIBRATE, POST_NOTIFICATIONS,
READ_MEDIA_IMAGES, MANAGE_OWN_CALLS
```

---

## 🏗️ Production Checklist

- [ ] Replace `google-services.json`
- [ ] Set Agora App ID in `Constants.kt`
- [ ] Apply Firestore security rules
- [ ] Apply Storage security rules
- [ ] Apply Realtime Database rules
- [ ] Seed doctor data in Firestore
- [ ] Change `applicationId` to your own package name
- [ ] Self-host a Jitsi Meet server for production instead of the public meet.jit.si instance
- [ ] Set up Cloud Functions for FCM notifications
- [ ] Configure ProGuard rules for release build (a starter `proguard-rules.pro` is included; enable `minifyEnabled true` when ready)

---

*Built with ❤️ using Kotlin + Firebase + Agora*
