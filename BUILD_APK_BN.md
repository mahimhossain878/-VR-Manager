# VR Manager APK বানানোর সহজ পদ্ধতি (Android ফোন দিয়েও)

এই ZIP হলো সোর্স প্রজেক্ট, APK নয়। এই পরিবেশে Android SDK/Gradle দিয়ে APK compile করা হয়নি, তাই ইনস্টলযোগ্য APK তৈরি হয়েছে বলে দাবি করা হচ্ছে না।

## GitHub Actions দিয়ে APK তৈরি
1. GitHub-এ লগইন করে New repository তৈরি করুন, নাম `VR-Manager` দিন।
2. এই ZIP Extract করুন।
3. Extract করা প্রজেক্টের সব ফাইল/ফোল্ডার repository-তে upload করুন। `.github` ফোল্ডারটিও upload করতে হবে।
4. সব ফাইল `main` branch-এর root-এ আছে নিশ্চিত করুন; `settings.gradle.kts` যেন repository-র একদম root-এ থাকে।
5. Repository-র Actions tab খুলুন।
6. `Build VR Manager APK` workflow নির্বাচন করে `Run workflow` চাপুন।
7. Build সফল হলে workflow run খুলে নিচে Artifacts থেকে `VR-Manager-debug-APK` ডাউনলোড করুন।
8. ZIP artifact Extract করলে `app-debug.apk` পাবেন। ফোনে ইনস্টল করার আগে Android-এর নিরাপত্তা সতর্কতা পড়ুন।

## গুরুত্বপূর্ণ
- Build fail হলে Actions-এর error log দেখে সমস্যা ঠিক করতে হবে।
- এটি debug APK; Play Store release-signed APK নয়।
- বর্তমান অ্যাপটি starter: Shizuku status/permission এবং ZIP import-to-private-storage আছে। Full Game Booster, overclock, বা Magisk module execution নেই।
- ZIP import করা module execute হয় না; কেবল সংরক্ষিত হয়।
- প্রকৃত root/`su` permission তৈরি করা হয় না।
