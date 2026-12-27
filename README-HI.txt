DESTINY BILL MANAGER - Android project

इस ZIP में Android Studio project source है, अभी तैयार/installable APK नहीं है।

APK बनाने के लिए:
1. कंप्यूटर पर Android Studio install करें।
2. इस ZIP को extract करें।
3. Android Studio में Open चुनकर DestinyBillManager folder खोलें।
4. Gradle sync पूरा होने दें और फोन को USB से जोड़ें (USB debugging चालू करें)।
5. Build > Build Bundle(s) / APK(s) > Build APK(s) चुनें।
6. APK आमतौर पर app/build/outputs/apk/debug/app-debug.apk में बनेगा।
7. APK फोन में भेजकर खोलें और Install करें।

शामिल सुविधाएँ:
- बिल जोड़ना, देखना, edit और delete करना
- Vehicle / sender / mobile / E-Ravana / amount / recipient fields
- लोकल फोन में सेव और search
- PDF बनाकर दूसरे ऐप से share करना

ध्यान दें:
- यह शुरुआती MVP है। डेटा इसी फोन में रहता है; Firebase/cloud sync, user login,
  print-service integration और backup अभी शामिल नहीं हैं।
- इस वातावरण में Android SDK/Gradle build उपलब्ध नहीं था, इसलिए APK compile
  या फोन में install नहीं किया गया।
