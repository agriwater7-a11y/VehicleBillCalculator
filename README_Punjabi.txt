VEHICLE BILL CALCULATOR – ANDROID APP PROJECT

ਇਹ Android Studio project ਹੈ। ਇਸਨੂੰ APK ਵਿੱਚ ਬਣਾਉਣ ਲਈ:
1. ਕੰਪਿਊਟਰ ਵਿੱਚ Android Studio install ਕਰੋ।
2. Android Studio ਵਿੱਚ Open ਚੁਣੋ ਅਤੇ VehicleBillCalculator folder ਖੋਲ੍ਹੋ।
3. Gradle Sync ਪੂਰਾ ਹੋਣ ਦਿਓ। Android SDK Platform 35 install ਕਰਨ ਲਈ ਕਹੇ ਤਾਂ install ਕਰੋ।
4. ਮੋਬਾਈਲ ਨੂੰ USB ਨਾਲ ਜੋੜ ਕੇ Run ਦਬਾਓ, ਜਾਂ Build > Build APK(s) ਚੁਣੋ।
5. APK ਆਮ ਤੌਰ 'ਤੇ app/build/outputs/apk/debug/app-debug.apk ਵਿੱਚ ਮਿਲੇਗੀ।

ਮੌਜੂਦਾ ਗਣਨਾ ਦੇ ਨਿਯਮ:
- ਹਰ valid ਦਿਨ ਲਈ Day Payment
- Total KM ਵਿੱਚੋਂ (Working Days × Daily Limit) ਘਟਾ ਕੇ Extra KM
- Extra KM × Rate per KM
- Night count × Night Payment
- Subtotal ਉੱਤੇ GST
- PDF ਨੂੰ ਮੋਬਾਈਲ ਵਿੱਚ Save ਕੀਤਾ ਜਾ ਸਕਦਾ ਹੈ

Default rates: Day ₹1700, Extra KM ₹12, Night ₹500, GST 5%, Daily Limit 80 KM.

APK ਆਪਣੇ ਆਪ ਬਣਾਉਣ ਦਾ ਆਸਾਨ ਤਰੀਕਾ (GitHub Actions):
1. ਇਸ project ਨੂੰ GitHub 'ਤੇ ਨਵੇਂ repository ਵਿੱਚ upload ਕਰੋ।
2. Repository ਦੇ Actions tab ਵਿੱਚ ਜਾਓ।
3. 'Build Vehicle Bill Calculator APK' workflow ਚੁਣੋ ਅਤੇ Run workflow ਦਬਾਓ।
4. Build ਪੂਰਾ ਹੋਣ 'ਤੇ workflow run ਦੇ Artifacts ਵਿੱਚੋਂ
   VehicleBillCalculator-debug-apk.zip download ਕਰੋ।
5. ZIP ਖੋਲ੍ਹ ਕੇ app-debug.apk ਆਪਣੇ Android ਫੋਨ ਵਿੱਚ install ਕਰੋ।

ਨੋਟ: ਇਸ ਮੌਜੂਦਾ execution environment ਵਿੱਚ Android SDK/Gradle ਅਤੇ internet access
ਉਪਲਬਧ ਨਹੀਂ ਹਨ, ਇਸ ਲਈ ਇੱਥੇ APK compile ਕਰਨਾ ਸੰਭਵ ਨਹੀਂ ਹੋਇਆ। GitHub Actions
ਦਾ hosted Android build environment ਇਹ build ਕਰੇਗਾ।
