# VR Manager UI Upgrade (বাংলা)

এই সংস্করণে অ্যাপের নাম `VR Manager`, package ID `com.vrmanager.app` এবং Shizuku integration রাখা হয়েছে।

## নতুন UI
- Dark + orange theme
- Home Dashboard
- Privilege Manager screen (VR Manager-এর Shizuku permission state ও Android App Settings shortcut)
- Plugin Manager (ZIP archive import, local listing, delete)
- Settings ও Device Information
- স্থায়ী bottom navigation

## গুরুত্বপূর্ণ সীমাবদ্ধতা
- ZIP Module Import কেবল archive-টি app-private storage-এ রাখে। এটি module install, script execute বা root access দেয় না।
- Shizuku ADB/Shell-level permission দেয়; এটি root নয়।
- Plugin toggle / arbitrary module execution ইচ্ছাকৃতভাবে যোগ করা হয়নি, কারণ ZIP-এর ভিতরের অজানা script চালানো ঝুঁকিপূর্ণ।
- এই সোর্স প্যাকেজে Gradle wrapper নেই; GitHub Actions-এর workflow-এ Gradle 8.9 ব্যবহার করা হয়।

## GitHub-এ আপলোড
এই ZIP extract করে এর ভিতরের `-VR-Manager-main` ফোল্ডারের সব ফাইল তোমার repository-র root-এ upload/replace করতে হবে। ZIP-টিকে শুধু repository-তে একটি ফাইল হিসেবে রাখলে source update হবে না। `main` branch-এ push হলে Actions workflow APK build করার চেষ্টা করবে।
