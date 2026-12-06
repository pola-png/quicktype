# Google Play Store Release Guide — QuickType (TypingTextGame)

## 1. Change Your Application ID (Important)
Before your first upload to Google Play Console, set a unique `applicationId` in `app/build.gradle.kts` (for example, `com.yourname.quicktype`). Once published, Google Play does not allow changing the `applicationId`.

## 2. Generate an Upload Keystore
Run this in PowerShell from the project root (`c:\typing-text-game`):

```powershell
keytool -genkey -v -keystore release-keystore.jks -keyalg RSA -keysize 2048 -validity 10000 -alias upload
```

Keep `release-keystore.jks` backed up safely and **never commit it to git**.

## 3. Configure Signing
Copy `keystore.properties.example` to `keystore.properties` and fill in your passwords:

```properties
storeFile=release-keystore.jks
storePassword=YOUR_STORE_PASSWORD
keyAlias=upload
keyPassword=YOUR_KEY_PASSWORD
```

## 4. Build the Signed Android App Bundle (.aab)
Google Play requires an `.aab` file for new apps:

```powershell
.\gradlew.bat bundleRelease
```

The output bundle will be at:
`app/build/outputs/bundle/release/app-release.aab`

## 5. Upload to Google Play Console
1. Create a new app in [Google Play Console](https://play.google.com/console).
2. Complete the **App content** declarations (Privacy Policy, Data Safety — QuickType stores only local high scores and preferences on-device with no network permissions).
3. Upload `app-release.aab` under **Testing -> Internal testing** (recommended first) or **Production**.
4. Add store listing assets: 512x512 icon, 1024x500 feature graphic, and phone screenshots.
