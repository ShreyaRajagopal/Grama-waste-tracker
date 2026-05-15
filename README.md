# GramaWaste Tracker

**ಗ್ರಾಮ ತ್ಯಾಜ್ಯ ಟ್ರ್ಯಾಕರ್** — A bilingual Android app empowering rural citizens to report garbage blackspots and enabling Panchayat officials to monitor and manage waste in real time.

---
## Problem Statement
 
Rural areas across Karnataka face a persistent challenge — illegal garbage dumping with no easy way for citizens to report it or for Panchayat officials to track and act on it. GramaWaste Tracker bridges this gap by putting a reporting tool directly in citizens' hands.

## Features

| Feature | Description |
|---|---|
|  GPS Location Capture | Automatically captures the user's current coordinates when reporting |
|  Photo Upload | Citizens can attach photos of waste blackspots as evidence |
|  Google Maps Integration | All reports are pinned on a live map for Panchayat officials |
|  Firebase Realtime Database | Reports sync instantly — no delay between submission and admin view |
|  Firebase Storage | Waste images are stored securely in the cloud |
|  Bilingual Interface | Full support for both **Kannada** and **English** |
|  Panchayat Admin Panel | Dedicated map view for officials to monitor all reported locations |
|  Waste Guide | In-app guide to educate users on waste segregation practices |

---

## Tech Stack

- **Language:** Kotlin
- **IDE:** Android Studio
- **Backend:** Firebase Realtime Database
- **Storage:** Firebase Storage
- **Maps:** Google Maps Android SDK
- **UI:** Material Design Components
- **Min SDK:** Android 7.0 (API 24)

---

## Screenshots

<img width="720" height="1600" alt="WhatsApp Image 2026-05-14 at 23 30 59 (1)" src="https://github.com/user-attachments/assets/37fafd82-7b5c-4527-852f-a29da65b37ed" />
<img width="720" height="1600" alt="WhatsApp Image 2026-05-14 at 23 30 59" src="https://github.com/user-attachments/assets/d44dc1c8-b321-4189-bd80-ea81ff9fb9ec" />
<img width="720" height="1600" alt="WhatsApp Image 2026-05-14 at 23 31 00 (1)" src="https://github.com/user-attachments/assets/9a17026d-e431-4e3f-8ad5-27572b9ae485" />
<img width="720" height="1600" alt="WhatsApp Image 2026-05-14 at 23 31 00" src="https://github.com/user-attachments/assets/421f4f1a-7de4-4be8-b97d-a7f6cec37399" />

## Project Structure

```
app/
├── java/com/example/gramawaste
│   ├── MainActivity.kt          # Splash / entry point
│   ├── HomeActivity.kt          # Dashboard for citizens
│   ├── ReportActivity.kt        # Garbage report form with GPS + photo
│   ├── AdminMapActivity.kt      # Panchayat admin map with all reports
│   └── WasteGuideActivity.kt    # Waste segregation educational guide
│
└── res/
    └── layout/
        ├── activity_home.xml
        ├── activity_report.xml
        └── activity_admin_map.xml
```

##  How It Works
 
1. **Citizen opens the app** → sees the Home screen in Kannada/English
2. **Taps "Report Waste"** → ReportActivity opens, auto-fills GPS location
3. **Takes/uploads a photo** → image saved to Firebase Storage
4. **Submits the report** → data written to Firebase Realtime Database
5. **Panchayat official opens Admin Map** → sees all pins on Google Maps in real time
6. **Official can act** → visit location, clean up, mark as resolved
---
 
##  Setup Instructions
 
### Prerequisites
- Android Studio (Flamingo or later)
- Firebase project with Realtime Database + Storage enabled
- Google Maps API key
### Steps
 
1. **Clone the repository**
   ```bash
   git clone https://github.com/your-username/gramawaste-tracker.git
   cd gramawaste-tracker
   ```
 
2. **Connect Firebase**
   - Go to [Firebase Console](https://console.firebase.google.com/)
   - Create a project and add an Android app (`com.example.gramawaste`)
   - Download `google-services.json` and place it in the `app/` folder
   - Enable **Realtime Database** and **Storage** in Firebase Console
3. **Add Google Maps API Key**
   - Get a key from [Google Cloud Console](https://console.cloud.google.com/)
   - Add it to `AndroidManifest.xml`:
     ```xml
     <meta-data
         android:name="com.google.android.geo.API_KEY"
         android:value="YOUR_API_KEY_HERE"/>
     ```
 
4. **Build & Run**
   - Open in Android Studio → Sync Gradle → Run on device/emulator
---
 
##  Real-World Impact
 
- Empowers **rural citizens** who previously had no formal channel to report waste
- Gives **Panchayat officials** a real-time dashboard instead of relying on verbal complaints
- Supports **Karnataka's Swachh Bharat Mission** at the grassroots level
- Bilingual design ensures **literacy barriers don't prevent participation**
---
 
##  Future Enhancements
 
- [ ] Push notifications to alert officials on new reports
- [ ] Status tracking — citizens can see if their report was resolved
- [ ] Offline mode with sync when connectivity is restored
- [ ] Analytics dashboard for Panchayat (monthly report heatmaps)
- [ ] WhatsApp/SMS integration for non-smartphone users
---
 
##  Author
 
Built with ❤️ for rural Karnataka communities.
 
---
 
## 📄 License
 
This project is open source and available under the [MIT License](LICENSE).
 
