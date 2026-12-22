# 3D Stereo Speaker

Android ऐप **3D Stereo Speaker** Vivo Y21A (Android 11) सहित Android 6.0+ डिवाइस के लिए एक स्थानीय स्टीरियो ऑडियो डेमो है।

## ईमानदार ऑडियो सीमाएँ

Android 11 में कोई सामान्य ऐप दूसरे ऐप्स (जैसे YouTube, Spotify या गेम) के चल रहे ऑडियो को सिस्टम-व्यापी रूप से प्रोसेस नहीं कर सकता। इसी तरह, Android की सार्वजनिक API एक साथ नीचे के लाउडस्पीकर और ऊपर के ईयरपीस पर मीडिया ऑडियो भेजने की गारंटी नहीं देती; ऐसा रूटिंग डिवाइस/OEM और सिस्टम-विशेषाधिकार पर निर्भर है। इसलिए यह ऐप उन क्षमताओं का दावा नहीं करता।

ON बटन ऐप के अंदर बनाया गया छोटा, बाएँ-दाएँ घूमता स्टीरियो टेस्ट टोन चलाता है। यह टोन केवल इस डेमो पर लागू है; दूसरे ऐप्स का ऑडियो इससे नहीं बदलता। ध्वनि Android के चुने हुए सामान्य मीडिया आउटपुट पर जाएगी। हेडफ़ोन/स्पीकर पर प्रभाव डिवाइस के हार्डवेयर और सुनने के तरीके के अनुसार अलग होगा।

## Android Studio में खोलें

1. इस रिपॉज़िटरी को clone करें और Android Studio में root फ़ोल्डर खोलें।
2. Gradle sync पूरा होने दें; Android SDK Platform 35 इंस्टॉल होना चाहिए।
3. Vivo Y21A (Android 11) या emulator पर **Run** दबाएँ।

ऐप Android 6.0 (API 23) और ऊपर के लिए बनाया गया है। इसमें किसी विशेष permission, accessibility service, या दूसरे ऐप के ऑडियो तक पहुँच की जरूरत नहीं है।

## टेस्ट और APK

पहले स्टीरियो सिग्नल जनरेटर का JVM टेस्ट चलाएँ, फिर debug APK बनाएँ:

```bash
./scripts/test-stereo-signal.sh
./gradlew assembleDebug
```

APK यहाँ बनेगा: `app/build/outputs/apk/debug/app-debug.apk`.

GitHub Actions हर push और pull request पर पहले वही टेस्ट चलाता है, फिर APK बनाकर **3D-Stereo-Speaker-debug-apk** नाम के artifact के रूप में अपलोड करता है। डाउनलोड करने के लिए GitHub repository में **Actions → Android APK → सफल workflow run → Artifacts** खोलें। Artifact ZIP के अंदर `app-debug.apk` मिलेगा। Workflow को manually **Actions → Android APK → Run workflow** से भी चलाया जा सकता है।
