# FocusLock Android starter
Starter source (not a signed APK). Open in Android Studio, sync Gradle, then Build > Build APK(s).

Setup:
1. Android Settings > Special app access > Usage access > FocusLock: allow.
2. Settings > Accessibility > FocusLock Guard: enable.
3. Set a daily limit and monitored package IDs in the app.
4. Optional Telegram: deploy telegram-server with BOT_TOKEN, CHAT_ID and SHARED_SECRET; configure endpoint/shared secret in app preferences (UI for these fields is a planned extension).

Android permissions are user-granted and can be revoked. This app does not hide itself or prevent uninstall.
