# VR Manager — সম্পূর্ণ GitHub থেকে APK Build নির্দেশিকা

## ZIP-এ কী আছে
- Android app source code
- Shizuku connection ও permission screen
- ZIP module local import (শুধু private storage-এ save; execute/install করে না)
- GitHub Actions workflow: `.github/workflows/build-apk.yml`
- Gradle configuration
- বাংলা নির্দেশিকা

## প্রথমে যা জানা জরুরি
এই ZIP একটি Android source project, APK নয়। GitHub Actions দিয়ে APK compile করার workflow যুক্ত আছে। Build সফল না হওয়া পর্যন্ত APK তৈরি হয়েছে বলা যাবে না। প্রথম build debug APK তৈরি করবে; Play Store release-signed APK নয়।

## ধাপ ১ — ZIP Extract
1. Android ফোনে ZIP ডাউনলোড করুন।
2. Files/File Manager খুলুন।
3. ZIP-এ চাপ দিয়ে Extract করুন।
4. `VR_Manager_Project` ফোল্ডারের ভেতরে `app`, `.github`, `build.gradle.kts`, `settings.gradle.kts` দেখতে পাবেন।
5. GitHub-এ আপলোড করার সময় এই ফোল্ডারের ভেতরের ফাইলগুলোই repository-র root-এ যাবে; বাইরের `VR_Manager_Project` ফোল্ডারটি আরেক স্তর হিসেবে দেবেন না।

## ধাপ ২ — GitHub-এ Repository বানান
1. Chrome-এ https://github.com খুলে Sign in করুন।
2. `+` মেনু থেকে `New repository` চাপুন।
3. Repository name লিখুন: `VR-Manager`
4. `Public` বা `Private` বেছে নিন (যেকোনোটি চলবে)।
5. `Add a README file` আপাতত টিক দেবেন না, তারপর `Create repository` চাপুন।

## ধাপ ৩ — Source ফাইল আপলোড
1. নতুন repository-তে `Add file` → `Upload files` চাপুন।
2. Extract করা project-এর ভেতরের ফাইলগুলো আপলোড করুন এবং commit করুন।
3. খুব গুরুত্বপূর্ণ: সব ফাইলের সঠিক path বজায় রাখতে হবে। GitHub web uploader-এ ফোল্ডার আপলোড/পাথ ধরে রাখা সম্ভব না হলে নিচের পথ ব্যবহার করুন:
   - `Add file` → `Create new file`
   - ফাইলের নামের ঘরে সম্পূর্ণ path লিখুন, যেমন `app/build.gradle.kts`
   - ZIP থেকে ওই ফাইলের লেখা কপি করে editor-এ paste করুন
   - `Commit changes` চাপুন
   - একইভাবে প্রতিটি nested source file তৈরি করুন।
4. `.github/workflows/build-apk.yml` অবশ্যই repository-তে থাকতে হবে। Create new file করলে filename ঘরে পুরো path দিন:
   `.github/workflows/build-apk.yml`
5. নিচের ফাইলগুলো repository root-এ থাকতে হবে:
   - `settings.gradle.kts`
   - `build.gradle.kts`
   - `gradle.properties`
6. `app` ফোল্ডারের ভেতরে `build.gradle.kts` এবং `src/main/AndroidManifest.xml`, `src/main/java/com/vrmanager/app/MainActivity.kt` সঠিক path-এ থাকতে হবে।

## ধাপ ৪ — APK Build চালান
1. Repository-র `Actions` tab খুলুন।
2. বাম পাশে `Build VR Manager APK` workflow বেছে নিন।
3. `Run workflow` → সবুজ `Run workflow` চাপুন।
4. Build চলার সময় অপেক্ষা করুন। প্রথম build-এ কয়েক মিনিট লাগতে পারে।
5. সবুজ check mark এলে build সফল। লাল cross এলে build ব্যর্থ; সেই run খুলে `Build debug APK` ধাপের error log দেখতে হবে।

## ধাপ ৫ — APK ডাউনলোড
1. সফল workflow run খুলুন।
2. পৃষ্ঠার নিচে `Artifacts` অংশ খুঁজুন।
3. `VR-Manager-debug-APK` চাপুন।
4. ডাউনলোড হওয়া artifact ZIP Extract করুন।
5. `app-debug.apk` ফাইলটি Android ফোনে চাপ দিয়ে install করুন।
6. Android যদি অনুমতি চায়, শুধু নিজের তৈরি APK ইনস্টল করার ক্ষেত্রে প্রয়োজন বুঝে অনুমতি দিন।

## ধাপ ৬ — Shizuku চালু করুন
1. অফিসিয়াল Shizuku অ্যাপ ইনস্টল করুন: https://shizuku.rikka.app/
2. Developer options চালু করুন।
3. Wireless debugging চালু করুন।
4. Shizuku অ্যাপে `Start via Wireless debugging` নির্দেশনা অনুসরণ করুন।
5. VR Manager খুলুন।
6. `Request Shizuku permission` চাপুন এবং Shizuku-তে অনুমতি দিন।

## গুরুত্বপূর্ণ সীমাবদ্ধতা
- VR Manager সত্যিকারের Root বা `su` permission দেয় না।
- Magisk/KernelSU Root modules চালায় না।
- ZIP import এখন কেবল ফাইল app-private storage-এ রাখে; archive extract, script execute বা module install করে না।
- 90Hz ডিসপ্লেকে 144Hz করা যায় না; FPS গেম, GPU, ডিসপ্লে ও গেমের অনুমতির ওপর নির্ভর করে।
- CPU/GPU hardware overclock বা game FPS cap bypass করা হয় না।
- ফোন restart হলে Wireless Debugging-ভিত্তিক Shizuku আবার start করতে হতে পারে।
- Build success মানেই সব ফিচার বাস্তব ফোনে যাচাই হয়েছে এমন নয়। TECNO KJ5-এ ইনস্টল করে পরীক্ষা করতে হবে।

## Troubleshooting
- `Workflow not found`: `.github/workflows/build-apk.yml` path ঠিক আছে কি না দেখুন।
- `settings.gradle.kts not found`: ফাইলটি repository root-এ আছে কি না দেখুন।
- `Could not resolve...`: Actions run আবার চালান; dependency download-এর জন্য internet দরকার।
- `SDK/compile error`: Actions-এর error log কপি করে সাহায্য চান।
- APK install না হলে: Android version, package conflict এবং install permission পরীক্ষা করুন।

## Project identity
- App name: VR Manager
- Application ID: `com.vrmanager.app`
- Min Android: Android 6.0 (API 23)
- Build: Debug APK via GitHub Actions
