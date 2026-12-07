# VR Manager — Local Module Import (B)

নির্বাচিত নীতি:
- কোনো built-in online store থাকবে না।
- ব্যবহারকারী ওয়েবসাইট/নিজস্ব উৎস থেকে ZIP নামিয়ে Android file picker দিয়ে Import করবে।
- প্রথম সংস্করণে ZIP শুধু app-private storage-এ রাখা হবে।
- Import মানেই Install নয়; কোনো script বা binary স্বয়ংক্রিয়ভাবে execute হবে না।
- ভবিষ্যতে শুধু VRM-compatible manifest ও allowlisted Shizuku API action সমর্থন করা হবে।
- Magisk, KernelSU, root-only, kernel flashing, overclock বা su নির্ভর module প্রত্যাখ্যান করা হবে।
- প্রতিটি module-এর উৎস, manifest, permissions ও compatibility যাচাই না হওয়া পর্যন্ত Enable বাটন থাকবে না।
