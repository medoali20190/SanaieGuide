# دليل الصنايعي والمهندس (SanaieGuide)

تطبيق أندرويد نيتيف بلغة **Kotlin** وواجهة **Jetpack Compose + Material 3** بدعم كامل للغة العربية (RTL) والوضع الفاتح والداكن.

يضم التطبيق **17 قسماً** و**100 معادلة عملية وهندسية** (مراحل الإنشاء الهندسية + جميع المهن والحرف الفنية)، مع **نظام تحديثات مباشر** من داخل التطبيق.

## التحديثات المباشرة بدون إعادة البحث عن النسخة الجديدة (v1.2.0)
يدعم التطبيق **نوعين** من التحديث المباشر عبر أي رابط HTTPS (مثل **GitHub Releases + raw** مجاناً):

1. **تحديث فوري للمعادلات والمحتوى (بدون تثبيت APK جديد!)**:
   - عدّل ملف [`updates/remote_formulas.json`](updates/remote_formulas.json) وأضف معادلات جديدة أو عدّل معادلات موجودة، وارفع رقم `formulas_version` في [`updates/manifest.json`](updates/manifest.json).
   - عند فتح التطبيق (أو الضغط على أيقونة التحديثات)، تُحمّل المعادلات الجديدة وتُحفظ محلياً للعمل بدون إنترنت فوراً.
2. **تحديث التطبيق نفسه من داخل التطبيق (In-App APK Update)**:
   - عند رفع `latest_version_code` في `manifest.json` ووضع رابط `app-release.apk` الجديد في `apk_url`، تظهر علامة تنبيه على زر التحديثات في التطبيق.
   - بالضغط على **تحميل وتثبيت التحديث** يتم تحميل الـ APK بشريط تقدم وفتح مثبّت أندرويد مباشرة.

### طريقة التفعيل في خطوتين
1. ارفع الملفات الثلاثة إلى GitHub أو أي استضافة HTTPS:
   - `updates/manifest.json`
   - `updates/remote_formulas.json`
   - `app-release.apk` (في GitHub Releases)
2. افتح التطبيق ← اضغط أيقونة **التحديثات** أعلى الشاشة ← **إعداد رابط التحديث** ← الصق رابط `manifest.json` واضغط **حفظ الرابط والتحقق الآن** (أو ضعه مباشرة في `UpdateConfig.kt` قبل البناء).

## البناء والتشغيل

```bash
./gradlew testDebugUnitTest assembleRelease assembleDebug
```

- النسخة الأسرع الموصى بتثبيتها: `app/build/outputs/apk/release/app-release.apk`
- النسخة التجريبية: `app/build/outputs/apk/debug/app-debug.apk`
