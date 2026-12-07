# Chat App (Kotlin + Firebase)

1. Open https://console.firebase.google.com and create a project.
2. Add an Android app with package name `com.starsaif.chat`.
3. Download `google-services.json` and put it in the `app/` folder.
4. Authentication > Sign-in method > enable Email/Password.
5. Firestore Database > Create database.
6. Firestore > Rules > paste `firestore.rules` > Publish.
7. Open this folder in Android Studio, wait for Gradle sync, press Run.

To test: register two accounts (two emulators, or log out and register again).
