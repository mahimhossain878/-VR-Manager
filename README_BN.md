# VR Manager — Starter Project

এটি VR Manager-এর প্রথম buildable starter project। এতে আছে:
- Shizuku Binder connection status
- Shizuku permission request
- Shizuku app খোলার বাটন
- Android/device information
- Root বনাম ADB/Shell সীমাবদ্ধতার সতর্কতা

## গুরুত্বপূর্ণ সীমাবদ্ধতা
Non-rooted ফোনে Shizuku Wireless Debugging দিয়ে চালু হলে সাধারণত UID 2000 (ADB/Shell) ব্যবহার করে। এটি UID 0/root নয়। তাই `su` permission তৈরি, অন্য অ্যাপকে প্রকৃত root দেওয়া, `/data/user/0`-এর ব্যক্তিগত অ্যাপ ডেটা পড়া বা kernel-level পরিবর্তন করা যাবে না।

## Build
প্রয়োজন:
- Android Studio অথবা সামঞ্জস্যপূর্ণ Android IDE
- JDK 17
- Android SDK Platform 35
- Internet connection (প্রথমবার Gradle dependency নামাতে)

প্রজেক্ট ফোল্ডারটি IDE-তে Open করুন, Gradle Sync শেষ হতে দিন, তারপর `app` configuration থেকে Build/Run করুন।

## ফোনে Shizuku চালু করা
1. Shizuku অফিসিয়াল অ্যাপ ইনস্টল করুন।
2. Developer options চালু করুন।
3. Wireless debugging চালু করুন।
4. Shizuku অ্যাপের Start via Wireless debugging নির্দেশনা অনুসরণ করুন।
5. VR Manager খুলে Request Shizuku permission চাপুন।

প্রতিটি ফোনে মেনুর নাম কিছুটা আলাদা হতে পারে। রিবুটের পর non-root Shizuku সাধারণত আবার চালু করতে হয়।

## Package
`com.vrmanager.app`

## বর্তমান অবস্থা
এটি Phase 1 starter। App manager, safe system actions, logs ইত্যাদি পরের ধাপে আলাদা করে যোগ ও বাস্তব ডিভাইসে পরীক্ষা করতে হবে। এটি এখনো release-ready APK নয়।


## Local Module Import (B choice)
- Dashboard-এ `Import compatible module (.zip)` বাটন আছে।
- Android file picker থেকে `.zip` archive বেছে নেওয়া যায়।
- সর্বোচ্চ 20 MB ফাইল app-private storage-এ কপি হয়।
- এই starter শুধু ZIP সংরক্ষণ করে; ZIP-এর script চালায় না, extract করে না, Root দেয় না, বা privileged module install করে না।
- পরবর্তী ধাপে VRM-compatible manifest/schema, archive validation এবং অনুমোদিত Shizuku API actions যোগ করতে হবে।
- Magisk/KernelSU-এর Root module এই Root-free app-এ চালানো যাবে না।


## সম্পূর্ণ GitHub নির্দেশিকা
বিস্তারিত ধাপ: `GITHUB_APK_GUIDE_BN.md` ফাইলটি পড়ুন।
