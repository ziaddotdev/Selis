# Selis: دليل تنفيذ خطوة بخطوة

**الاسم النهائي للتطبيق:** Selis
**نوع الملف:** دليل بناء تنفيذي. مكتوب لمبرمج أو لأداة بناء مثل AI Studio، ليسير عليه من مجلد فارغ إلى تطبيق يعمل.
**التاريخ:** 29 ديسمبر 2026

---

## المحتويات

- 1. قبل أن تبدأ: الأدوات، النسخ، SDK Manager، الجهاز
- 2. الخطوة 0: إنشاء المشروع، اسم الحزمة، ملفات البناء كاملة
- 3. الخطوة 1: نظام التصميم والثيم
- 4. الخطوة 2: البيانات، قاعدة البيانات، التخزين
- 5. الخطوة 3: الكاميرا
- 6. الخطوة 4: كشف حدود الورقة
- 7. الخطوة 5: القص والتصحيح المنظوري
- 8. الخطوة 6: تصدير PDF لأول مرة
- 9. الخطوة 7: أوضاع المعالجة وإزالة الظل
- 10. الخطوة 8: قناع المسح والترميم
- 11. الخطوة 9: التصوير المتعدد ومراجعة الجلسة
- 12. الخطوة 10: المكتبة والمجلدات والسلة والبحث
- 13. الخطوة 11: OCR عربي وفهرس البحث
- 14. الخطوة 12: تصدير النص txt وdocx وxlsx
- 15. الخطوة 13: أدوات PDF
- 16. الخطوة 14: التعليقات والتوقيع
- 17. الخطوة 15: الإعدادات وشاشة «عن التطبيق»
- 18. الخطوة 16: الاستيراد والعمل في الخلفية
- 19. الخطوة 17: التجهيز للإصدار
- 20. الخطوة 18: المرحلة 1.1
- 21. الموارد الخارجية
- 22. الأخطاء الشائعة لكل مرحلة
- 23. قائمة التحقق النهائية
- 24. جدول النسخ والمصادر

---

## 0. كيف تستخدم هذا الملف

1. اقرأ القسم 1 كاملًا قبل أي أمر. فيه الأدوات والنسخ والإعدادات التي إن أخطأت فيها ستضيع ساعات في أخطاء بناء.
2. نفّذ الخطوات بالترتيب من 0 إلى 18. كل خطوة مكتوب فيها: هدفها، والملفات التي تُنشأ، وما يُكتب فيها، وكيف تتأكد من نجاحها، وما يُبنى عليها.
3. **قاعدة صارمة:** بعد كل خطوة يجب أن يبني التطبيق وأن يفتح على الجهاز. إن أدت خطوة إلى توقف التطبيق عن العمل، فلا تكمل، وأصلحها أولًا. لا توجد خطوة تُغلق التطبيق ثم يُعاد فتحه لاحقًا.
4. الأكواد والمسارات وأسماء الملفات والحزم بالإنجليزية كما هي. الشرح بالعربية.
5. الأرقام والنسخ في هذا الملف هي الأرقام المعتمدة. إن رفض Gradle نسخة، فارجع إلى القسم 24 (جدول النسخ والمصادر) واطلع على الرابط الرسمي، ولا تغيّر رقمًا دون تسجيل السبب في `docs/build.md`.

**ترتيب العمل في سطر واحد:** مشروع يبني، ثم ثيم، ثم قاعدة بيانات، ثم كاميرا، ثم كشف، ثم قص، ثم PDF، ثم فلاتر، ثم مسح، ثم جلسات، ثم مكتبة، ثم OCR، ثم نص، ثم أدوات PDF، ثم تعليقات، ثم إعدادات، ثم استيراد وخلفية، ثم إصدار، ثم مرحلة 1.1.

---

## 1. قبل أن تبدأ

### 1.1 نسخ الأدوات

| الأداة | النسخة المطلوبة | ملاحظة |
|---|---|---|
| JDK | 17 | إجباري. لا 11 ولا 21. |
| Gradle | 9.6.0 | يُنزّل تلقائيًا عبر الـ wrapper، ولا تثبته بنفسك |
| Android Gradle Plugin (AGP) | 9.5.3 | يُكتب في `gradle/libs.versions.toml` |
| Kotlin | 2.5.0 | يُكتب في `gradle/libs.versions.toml` |
| KSP | 2.3.15 | متوافق مع Kotlin 2.5.0 |
| compileSdk | 37 (والهدف 37.1، Android 17) | راجع 1.3 |
| targetSdk | 36 | |
| minSdk | 24 | أندرويد 7 |
| NDK | 28.2.13676358 | الافتراضي لـ AGP 9.5. لا تحتاجه إلا إذا بنيت OpenCV من المصدر، ونحن نستخدمه جاهزًا من Maven |

**Android Studio:** أي إصدار مستقر يدعم AGP 9.5.3 وGradle 9.6.0. بعد فتح المشروع، تأكد من `Help > About` أن Studio يرى AGP 9.5.3، ومن `File > Settings > Build, Execution, Deployment > Build Tools > Gradle > Gradle JDK` أن JDK المختار هو 17. إن نزّل Studio نسخة Gradle أقدم، فالـ wrapper في المشروع هو المرجع، و`gradle-wrapper.properties` فيه `distributionUrl` بنسخة 9.6.0.

**قاعدة:** لا ترقّي AGP أو Gradle أو Kotlin دون سبب مكتوب في `docs/build.md` بالتاريخ. ترقية AGP تغيّر سلوك البناء.

### 1.2 ما يُنزّل من SDK Manager

افتح `Tools > SDK Manager` ونزّل ما يلي بالضبط:

**تبويب SDK Platforms:**
- `Android 17.0 (API 37)` مع `Google APIs` و`Android SDK Platform 37`
- `Android 7.0 (API 24)` للاختبار على أقل إصدار مدعوم
- `Android 10.0 (API 29)`
- `Android 13.0 (API 33)`
- `Android 14.0 (API 34)`

**تبويب SDK Tools:**
- `Android SDK Build-Tools` (أحدث نسخة متوافقة مع API 37)
- `Android SDK Platform-Tools` (فيه `adb`)
- `Android SDK Command-line Tools (latest)`
- `Android Emulator`
- `Android Emulator hypervisor driver` على ويندوز أو ما يقابله على نظامك
- `NDK (Side by side)` نسخة `28.2.13676358`
- `CMake` (اختياري، غير مطلوب في هذا الدليل)

**صور المحاكي (System Images):** نزّل `API 24` و`API 29` و`API 37` بمعمارية `x86_64`. المحاكي مطلوب لتجربة أندرويد 7 دون جهاز قديم.

### 1.3 ملاحظة compileSdk 37.1

يسمح الـ SDK بتحديد إصدار فرعي (minor) من 36 وما فوق، والمطلوب هنا 37.1. طريقة كتابة الـ minor في Gradle تتوقف على دعم AGP 9.5 لها. المطلوب النهائي أن **البناء الفعلي يستخدم 37.1**، والدليل أن تقرير البناء أو `./gradlew :app:properties | grep -i compileSdk` يُظهر 37.1. سجّل الطريقة التي استخدمتها (والنسخة التي ظهرت فعلًا) في `docs/build.md`. إن رفض AGP الصيغة، فاستخدم 37 مؤقتًا وسجّل الفرق، ولا تعتبر المهمة منتهية قبل التأكد من الرقم في تقرير البناء.

### 1.4 إعداد جهاز حقيقي

1. على الهاتف: `Settings > About phone` واضغط `Build number` سبع مرات لتفعيل خيارات المطور.
2. `Settings > Developer options` وشغّل `USB debugging`.
3. وصّل الكابل ووافق على بصمة الجهاز.
4. تأكد من الطرفية: `adb devices` يجب أن يُظهر الجهاز بحالة `device`.

### 1.5 تحقق قبل أن تكمل

- `java -version` يطبع 17.
- `adb devices` يُظهر جهازًا أو محاكيًا.
- SDK Manager فيه API 37 وAPI 24 وBuild-Tools.

إن كان أي عنصر ناقصًا، فأكمله. لن تتجاوز الخطوة 0 بدونه.

---

## 2. الخطوة 0: إنشاء المشروع

**الهدف:** مشروع Android فارغ يبني ويفتح على الجهاز ويعرض شاشة واحدة فيها كلمة Selis.

### 2.1 اسم الحزمة

`com.ziadev.selis`

- يُكتب الاسم في مكانين فقط: `namespace` و`applicationId` في `app/build.gradle.kts`.
- **قرار يجب حسمه هنا مرة واحدة:** إن كان اسم الحزمة سيتغير، فغيّره الآن قبل أول بناء. تغييره بعد النشر يكسر التحديثات على Play، لأن أندرويد يعتبره تطبيقًا آخر.
- اسم التطبيق الظاهر للمستخدم: `Selis`، ويُكتب مرة واحدة في `res/values/strings.xml` تحت `app_name`، وكل الشاشات تنادي عليه من هناك.

### 2.2 إنشاء المشروع في Android Studio

1. `File > New > New Project`.
2. اختر `Empty Activity` (التي تستخدم Compose، لا `Empty Views Activity`).
3. املأ:
   - `Name`: `Selis`
   - `Package name`: `com.ziadev.selis`
   - `Language`: `Kotlin`
   - `Minimum SDK`: `API 24: Android 7.0`
   - `Build configuration language`: `Kotlin DSL (build.gradle.kts)`
4. اضغط `Finish` وانتظر انتهاء الـ Gradle sync الأول.

بعد الإنشاء، احذف ملفات القالب التي لا نحتاجها: `ui/theme/Color.kt` و`ui/theme/Theme.kt` و`ui/theme/Type.kt` (سنكتب الثيم من جديد في الخطوة 1)، ومحتوى `MainActivity.kt`.

### 2.3 شكل المشروع في النهاية

هذا الشكل الذي يصل إليه المشروع بعد الخطوة 18. لا يلزم تنفيذه كله الآن، لكن اعرفه لتعرف موضع كل ملف.

```
selis/
  settings.gradle.kts
  build.gradle.kts
  gradle.properties
  gradle/
    libs.versions.toml
    wrapper/gradle-wrapper.properties
  app/
    build.gradle.kts
    proguard-rules.pro
    src/main/
      AndroidManifest.xml
      java/com/ziadev/selis/
        SelisApp.kt
        MainActivity.kt
        AppContainer.kt
        navigation/SelisNavHost.kt
      res/
        values/strings.xml            (عربي، الافتراضي)
        values-en/strings.xml         (إنجليزي)
        values/themes.xml
        font/
        mipmap-anydpi-v26/
        drawable/
      assets/
        tessdata/ara.traineddata
        tessdata/eng.traineddata
        NOTICE.md
        licenses/
  core/
    design/   (الثيم والمكونات المشتركة)
    model/    (الكيانات النقية)
    data/     (Room، الملفات، DataStore)
    imaging/  (كل ما يلمس البكسل: OpenCV)
    ocr/      (Tesseract والتطبيع العربي)
    pdf/      (إنتاج ودمج وضغط وتشفير PDF)
  feature/
    scan/     (الكاميرا، القص، تعديل الصفحة)
    library/  (الرئيسية، المجلدات، المستند، السلة، البحث)
    export/   (شيت التصدير، النتيجة، المشاركة، الطباعة)
    settings/ (الإعدادات)
  docs/
    architecture.md  build.md  ocr-decision.md  privacy.md  decisions.md
  NOTICE.md  LICENSE  CHANGELOG.md  README.md
```

### 2.4 `gradle/libs.versions.toml`

كل النسخ تُكتب هنا مرة واحدة، ويُمنع رقم نسخة داخل `build.gradle.kts` لأي موديول. الملف كامل من اليوم الأول، والموديولات تأخذ منه ما تحتاجه فقط. اكتبه بالحرف:

```toml
[versions]
agp = "9.5.3"
kotlin = "2.5.0"
ksp = "2.3.15"
composeBom = "2026.12.00"
material3 = "1.5.0"
camerax = "1.7.0"
opencv = "5.0.0.1"
tesseract4android = "4.9.0"
room = "2.8.5"
navigation = "2.10.2"
lifecycle = "2.11.1"
activity = "1.13.1"
coreKtx = "1.20.0"
exifinterface = "1.4.2"
coroutines = "1.11.0"
serialization = "1.13.0"
work = "2.12.0"
datastore = "1.3.0"
coil = "3.7.0"
pdfbox = "2.0.27.0"

[libraries]
androidx-core-ktx = { module = "androidx.core:core-ktx", version.ref = "coreKtx" }
androidx-activity-compose = { module = "androidx.activity:activity-compose", version.ref = "activity" }
androidx-lifecycle-viewmodel-compose = { module = "androidx.lifecycle:lifecycle-viewmodel-compose", version.ref = "lifecycle" }
androidx-lifecycle-runtime-compose = { module = "androidx.lifecycle:lifecycle-runtime-compose", version.ref = "lifecycle" }
androidx-exifinterface = { module = "androidx.exifinterface:exifinterface", version.ref = "exifinterface" }

compose-bom = { module = "androidx.compose:compose-bom", version.ref = "composeBom" }
compose-ui = { module = "androidx.compose.ui:ui" }
compose-ui-graphics = { module = "androidx.compose.ui:ui-graphics" }
compose-ui-tooling = { module = "androidx.compose.ui:ui-tooling" }
compose-ui-tooling-preview = { module = "androidx.compose.ui:ui-tooling-preview" }
compose-material3 = { module = "androidx.compose.material3:material3" }
compose-material-icons-extended = { module = "androidx.compose.material:material-icons-extended" }

navigation-compose = { module = "androidx.navigation:navigation-compose", version.ref = "navigation" }

camerax-core = { module = "androidx.camera:camera-core", version.ref = "camerax" }
camerax-camera2 = { module = "androidx.camera:camera-camera2", version.ref = "camerax" }
camerax-lifecycle = { module = "androidx.camera:camera-lifecycle", version.ref = "camerax" }
camerax-view = { module = "androidx.camera:camera-view", version.ref = "camerax" }

opencv = { module = "org.opencv:opencv", version.ref = "opencv" }
tesseract4android = { module = "cz.adaptech.tesseract4android:tesseract4android", version.ref = "tesseract4android" }

room-runtime = { module = "androidx.room:room-runtime", version.ref = "room" }
room-ktx = { module = "androidx.room:room-ktx", version.ref = "room" }
room-compiler = { module = "androidx.room:room-compiler", version.ref = "room" }

pdfbox-android = { module = "com.tom-roush:pdfbox-android", version.ref = "pdfbox" }
work-runtime-ktx = { module = "androidx.work:work-runtime-ktx", version.ref = "work" }
datastore-preferences = { module = "androidx.datastore:datastore-preferences", version.ref = "datastore" }
coil-compose = { module = "io.coil-kt.coil3:coil-compose", version.ref = "coil" }

kotlinx-coroutines-android = { module = "org.jetbrains.kotlinx:kotlinx-coroutines-android", version.ref = "coroutines" }
kotlinx-serialization-json = { module = "org.jetbrains.kotlinx:kotlinx-serialization-json", version.ref = "serialization" }

[plugins]
android-application = { id = "com.android.application", version.ref = "agp" }
android-library = { id = "com.android.library", version.ref = "agp" }
kotlin-android = { id = "org.jetbrains.kotlin.android", version.ref = "kotlin" }
kotlin-compose = { id = "org.jetbrains.kotlin.plugin.compose", version.ref = "kotlin" }
kotlin-serialization = { id = "org.jetbrains.kotlin.plugin.serialization", version.ref = "kotlin" }
ksp = { id = "com.google.devtools.ksp", version.ref = "ksp" }
```

ملاحظة على Material3: النسخة المكتوبة في `[versions]` هي 1.5.0، لكن `compose-material3` مكتوب دون `version.ref` لأن الـ BOM هو الذي يحددها. في الخطوة 0.9 ستتحقق أن الـ BOM يعطي فعلًا 1.5.0، وإن أعطى أقل، فأضف `version.ref = "material3"` على السطر.

### 2.5 `settings.gradle.kts`

```kotlin
pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        // Tesseract4Android غير منشور على Maven Central، ويُجلب من JitPack
        maven { url = uri("https://jitpack.io") }
    }
}

rootProject.name = "Selis"

include(":app")
```

كل موديول جديد في الخطوات القادمة يُضاف بسطر `include(":core:design")` في الملف نفسه. الملف النهائي سيكون فيه:

```kotlin
include(":app")
include(":core:design")
include(":core:model")
include(":core:data")
include(":core:imaging")
include(":core:ocr")
include(":core:pdf")
include(":feature:scan")
include(":feature:library")
include(":feature:export")
include(":feature:settings")
```

### 2.6 `build.gradle.kts` (ملف الجذر)

```kotlin
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.kotlin.serialization) apply false
    alias(libs.plugins.ksp) apply false
}
```

ملف الجذر لا يحتوي شيئًا آخر. يُمنع `allprojects { repositories { ... } }`، لأن المستودعات معرّفة في `settings.gradle.kts` و`FAIL_ON_PROJECT_REPOS` سيرفض التكرار.

### 2.7 `gradle.properties`

```properties
org.gradle.jvmargs=-Xmx4096m -Dfile.encoding=UTF-8
org.gradle.parallel=true
org.gradle.caching=true
android.useAndroidX=true
android.nonTransitiveRClass=true
kotlin.code.style=official
```

### 2.8 `gradle/wrapper/gradle-wrapper.properties`

```properties
distributionBase=GRADLE_USER_HOME
distributionPath=wrapper/dists
distributionUrl=https\://services.gradle.org/distributions/gradle-9.6.0-bin.zip
networkTimeout=10000
validateDistributionUrl=true
zipStoreBase=GRADLE_USER_HOME
zipStorePath=wrapper/dists
```

### 2.9 `app/build.gradle.kts`

هذا الملف في الخطوة 0. سطور `implementation(project(":..."))` تُضاف في الخطوة التي تُنشئ الموديول، والجدول في 2.10 يحدد متى يُضاف كل موديول.

```kotlin
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "com.ziadev.selis"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.ziadev.selis"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "0.1.0"
        vectorDrawables { useSupportLibrary = true }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    packaging {
        resources {
            excludes += setOf("/META-INF/{AL2.0,LGPL2.1}", "META-INF/DEPENDENCIES")
        }
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.navigation.compose)

    implementation(platform(libs.compose.bom))
    implementation(libs.compose.ui)
    implementation(libs.compose.ui.graphics)
    implementation(libs.compose.ui.tooling.preview)
    implementation(libs.compose.material3)
    implementation(libs.compose.material.icons.extended)

    debugImplementation(libs.compose.ui.tooling)
}
```

**لماذا `isMinifyEnabled = false` في الخطوة 0:** حتى لا تختلط أخطاء R8 بأخطاء الكود وأنت ما زلت تبني. يُفعّل R8 في الخطوة 17 مع قواعد الحفظ.

### 2.10 جدول الموديولات: متى يُضاف كل موديول

| الموديول | يُنشأ في خطوة | سطر `include` | سطر في `app` أو في الموديول الأب |
|---|---|---|---|
| `:core:design` | 1 | `include(":core:design")` | `implementation(project(":core:design"))` |
| `:core:model` | 2 | `include(":core:model")` | يستخدمه `:core:data` و`:core:imaging` |
| `:core:data` | 2 | `include(":core:data")` | `implementation(project(":core:data"))` |
| `:core:imaging` | 4 | `include(":core:imaging")` | `implementation(project(":core:imaging"))` |
| `:feature:scan` | 3 | `include(":feature:scan")` | `implementation(project(":feature:scan"))` |
| `:core:pdf` | 6 | `include(":core:pdf")` | `implementation(project(":core:pdf"))` |
| `:feature:export` | 6 | `include(":feature:export")` | `implementation(project(":feature:export"))` |
| `:feature:library` | 10 | `include(":feature:library")` | `implementation(project(":feature:library"))` |
| `:core:ocr` | 11 | `include(":core:ocr")` | `implementation(project(":core:ocr"))` |
| `:feature:settings` | 15 | `include(":feature:settings")` | `implementation(project(":feature:settings"))` |

### 2.11 قالب موديول مكتبة (`core/*` و`feature/*`)

كل موديول مكتبة يبدأ ملفه `build.gradle.kts` من هذا القالب، ثم تضيف ما يحتاجه:

```kotlin
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)   // في موديولات الواجهة فقط
}

android {
    namespace = "com.ziadev.selis.core.design"   // يتغير لكل موديول
    compileSdk = 37

    defaultConfig {
        minSdk = 24
        consumerProguardFiles("consumer-rules.pro")
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true   // في موديولات الواجهة فقط
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

dependencies {
    implementation(platform(libs.compose.bom))
    implementation(libs.compose.ui)
    implementation(libs.compose.material3)
}
```

قواعد على الموديولات:

1. `:core:model` موديول Kotlin نقي بلا أندرويد (في `build.gradle.kts` الخاص به `alias(libs.plugins.kotlin.jvm)` بدل `android.library`). للتبسيط يمكن أن يبقى `android.library` بلا أي تبعية، المهم ألا يعرف Room ولا أندرويد.
2. `:core:design` لا يعتمد على أي موديول آخر.
3. `:feature:*` لا تنادي `:feature:*` أخرى. أي تواصل بينها يمر عبر `:core:data` أو التنقل في `:app`.
4. حقن التبعيات يدوي عبر `AppContainer` واحد في `:app`. يُمنع إضافة Hilt أو Koin.

### 2.12 `app/src/main/AndroidManifest.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android">

    <uses-feature
        android:name="android.hardware.camera.any"
        android:required="true" />

    <application
        android:name=".SelisApp"
        android:allowBackup="false"
        android:fullBackupContent="false"
        android:icon="@mipmap/ic_launcher"
        android:label="@string/app_name"
        android:roundIcon="@mipmap/ic_launcher_round"
        android:supportsRtl="true"
        android:theme="@style/Theme.Selis">

        <activity
            android:name=".MainActivity"
            android:exported="true"
            android:configChanges="orientation|screenSize|keyboardHidden"
            android:windowSoftInputMode="adjustResize"
            android:theme="@style/Theme.Selis">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>
    </application>
</manifest>
```

**قاعدة حراسة:** صلاحية `android.permission.INTERNET` ممنوعة في هذا الملف من اليوم الأول إلى الأخير. التطبيق أوفلاين بالكامل، وغياب الصلاحية ضمانة تقنية لا وعد. الخطوة 17 فيها فحص آلي يُفشل البناء إن ظهرت.

`android:allowBackup="false"` مقصود: النسخ الاحتياطي على Google Drive يلغي معنى «الملفات لا تخرج من الجهاز».

### 2.13 `res/values/strings.xml` و`res/values-en/strings.xml`

العربي هو الافتراضي، حتى يرى أي جهاز بلغة أخرى العربي لا الإنجليزية إن لم يجد ترجمة.

`res/values/strings.xml`:

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <string name="app_name">Selis</string>
    <string name="home_title">مستنداتي</string>
    <string name="empty_documents">لا توجد مستندات بعد</string>
    <string name="empty_documents_hint">صوّر أول ورقة وستظهر هنا</string>
    <string name="start_scan">تصوير ورقة</string>
</resources>
```

`res/values-en/strings.xml`:

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <string name="app_name">Selis</string>
    <string name="home_title">My documents</string>
    <string name="empty_documents">No documents yet</string>
    <string name="empty_documents_hint">Scan your first page and it will appear here</string>
    <string name="start_scan">Scan a page</string>
</resources>
```

### 2.14 `res/values/themes.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <style name="Theme.Selis" parent="android:Theme.Material.NoActionBar">
        <item name="android:windowBackground">@color/window_background</item>
        <item name="android:statusBarColor">@android:color/transparent</item>
        <item name="android:navigationBarColor">@android:color/transparent</item>
        <item name="android:windowLightStatusBar">false</item>
    </style>
</resources>
```

و`res/values/colors.xml`:

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <color name="window_background">#101010</color>
    <color name="ic_launcher_background">#101010</color>
</resources>
```

لون الخلفية هنا أسود التطبيق `#101010`، حتى لا تكون هناك ومضة بيضاء بين فتح التطبيق وظهور الواجهة.

### 2.15 `SelisApp.kt` و`MainActivity.kt`

`SelisApp.kt`:

```kotlin
package com.ziadev.selis

import android.app.Application

class SelisApp : Application() {
    override fun onCreate() {
        super.onCreate()
        // هنا يُنشأ AppContainer في الخطوة 2
    }
}
```

`MainActivity.kt`:

```kotlin
package com.ziadev.selis

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent { Placeholder() }
    }
}

@Composable
private fun Placeholder() {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(text = stringResource(R.string.app_name))
    }
}
```

### 2.16 أيقونة التطبيق

نحتاج أيقونة متكيفة (adaptive icon) بلون خلفية `#101010` وشكل ورقة في المقدمة.

**الأسهل والأضمن:** افتح `File > New > Image Asset`، اختر `Launcher Icons (Adaptive and Legacy)`، وضع نفس شكل الورقة، ولون الخلفية `#101010`. سيولّد الاستوديو ملفات PNG لكل الكثافات (`mipmap-mdpi` إلى `mipmap-xxxhdpi`) ومعها `mipmap-anydpi-v26`. بدون ملفات PNG هذه، لن تجد الأجهزة من API 24 و25 أي أيقونة، وسيثبت التطبيق بلا أيقونة أو يرفض التثبيت.

وإن أردت كتابتها بنفسك، فملف `res/mipmap-anydpi-v26/ic_launcher.xml`:

```xml
<?xml version="1.0" encoding="utf-8"?>
<adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">
    <background android:drawable="@color/ic_launcher_background" />
    <foreground android:drawable="@drawable/ic_launcher_foreground" />
    <monochrome android:drawable="@drawable/ic_launcher_foreground" />
</adaptive-icon>
```

ونفس المحتوى في `ic_launcher_round.xml`.

`res/drawable/ic_launcher_foreground.xml` (ورقة بزاوية مطوية، لون أصفر الإشارة `#FFD400`، داخل مربع 108×108):

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="108dp"
    android:height="108dp"
    android:viewportWidth="108"
    android:viewportHeight="108">
    <path
        android:fillColor="#FFD400"
        android:pathData="M38,26 h24 l12,12 v44 h-36 z" />
    <path
        android:fillColor="#101010"
        android:pathData="M62,26 v12 h12 z" />
</vector>
```

### 2.17 التحقق من الخطوة 0

1. `./gradlew :app:assembleDebug` يجب أن ينتهي بنجاح (`BUILD SUCCESSFUL`).
2. `./gradlew :app:installDebug` ثم افتح التطبيق من الجهاز.
3. التطبيق يفتح على شاشة فيها كلمة `Selis` في الوسط، دون شاشة بيضاء طويلة.
4. `adb shell pm list packages | grep selis` يُظهر `package:com.ziadev.selis`.
5. `adb shell dumpsys package com.ziadev.selis | grep -i internet` يعود فارغًا. إن ظهرت `INTERNET`، فمكتبة ما أضافتها، ويجب إزالتها.

### 2.18 إن حدث خطأ

| العرض | السبب | الحل |
|---|---|---|
| `Unsupported class file major version` | Gradle يعمل بـ JDK خاطئ | `Gradle JDK` = 17 في إعدادات Studio، و`JAVA_HOME` يشير إلى 17 |
| `Could not find com.android.application:9.5.3` | المستودع غير مضبوط أو نسخة AGP غير موجودة | `settings.gradle.kts` فيه `google()`، وراجع نسخة AGP من رابط القسم 24 |
| `Plugin [id: 'com.google.devtools.ksp'] was not found` | KSP غير موجود في `[plugins]` أو النسخة غير متوافقة | KSP 2.3.15 مع Kotlin 2.5.0 بالضبط |
| `Minimum supported Gradle version is X` | الـ wrapper أقدم من AGP | عدّل `distributionUrl` إلى 9.6.0 |
| `compileSdk 37 requires ...` | SDK Platform 37 غير منزّل | SDK Manager ونزّل Android 17 (API 37) |
| شاشة بيضاء طويلة عند الفتح | الثيم غير مضبوط أو `enableEdgeToEdge` قبل `super.onCreate` | راجع ترتيب السطور في 2.15 |
| `INSTALL_FAILED_UPDATE_INCOMPATIBLE` | نسخة قديمة بنفس اسم الحزمة بتوقيع مختلف | `adb uninstall com.ziadev.selis` ثم ثبّت |

### 2.19 ما يُبنى على هذه الخطوة

كل شيء. هذا المشروع هو الأساس، والخطوة التالية تضع الثيم في موديول مستقل حتى تنادي عليه كل الشاشات.

---
## 3. الخطوة 1: نظام التصميم والثيم

**الهدف:** موديول `:core:design` فيه كل الألوان والأشكال والمسافات والخطوط والحركة والمكونات المشتركة، والشاشة الرئيسية تظهر بحالة «فارغة» بالثيم الصحيح.

**لماذا أولًا:** كل شاشة قادمة ستنادي من هنا. إن كُتب الثيم في الشاشات، فسيصبح لدينا عشرون نسخة منه وعشرون لونًا مختلفًا بعد أسبوع.

### 3.1 الموديول

1. `File > New > Module > Android Library`، اسمه `design`، وpackage `com.ziadev.selis.core.design`.
2. في `settings.gradle.kts` أضف `include(":core:design")`.
3. في `app/build.gradle.kts` أضف `implementation(project(":core:design"))`.
4. اكتب `core/design/build.gradle.kts` من قالب 2.11، واجعل التبعيات:

```kotlin
dependencies {
    implementation(platform(libs.compose.bom))
    implementation(libs.compose.ui)
    implementation(libs.compose.ui.graphics)
    implementation(libs.compose.material3)
    implementation(libs.compose.material.icons.extended)
    implementation(libs.androidx.core.ktx)
}
```

ملاحظة على المسارات: مجلد المصادر الافتراضي في كل موديول هو `src/main/java/`، وحتى لو كانت الملفات Kotlin يبقى في المسار نفسه. كل المسارات في هذا الملف مكتوبة على هذا الأساس.

### 3.2 الخطوط

نزّل الخطوط التالية (الروابط الكاملة والترخيص في القسم 21.3) وضعها في `core/design/src/main/res/font/` بأسماء صغيرة بحروف لاتينية وشرطات سفلية:

| الملف | الاستخدام |
|---|---|
| `ibm_plex_sans_arabic_regular.ttf` | نص عادي |
| `ibm_plex_sans_arabic_medium.ttf` | عناوين صغيرة وأزرار |
| `ibm_plex_sans_arabic_semibold.ttf` | عناوين |
| `ibm_plex_sans_arabic_bold.ttf` | عناوين كبيرة |
| `space_grotesk_bold.ttf` | شعار التطبيق (wordmark) فقط |

خط العرض `Space Grotesk` **ممنوع** على أي نص عربي، لأنه لا يحتوي حروفًا عربية وسيقع على خط بديل. استخدامه في كلمة `Selis` اللاتينية فقط.

### 3.3 `theme/Color.kt`

```kotlin
package com.ziadev.selis.core.design.theme

import androidx.compose.ui.graphics.Color

// الوضع الداكن
internal val SignalYellow   = Color(0xFFFFD400)
internal val AppBlack       = Color(0xFF101010)
internal val SurfaceLowDark = Color(0xFF171717)
internal val InkDark        = Color(0xFFF2F2F0)
internal val OutlineDark    = Color(0xFF2A2A2A)

// الوضع الفاتح
internal val OchreDark       = Color(0xFFA87C00)
internal val PureWhite       = Color(0xFFFFFFFF)
internal val BackgroundLight = Color(0xFFF7F7F5)
internal val InkLight        = Color(0xFF171717)
internal val OutlineLight    = Color(0xFFDCDCD8)
```

هذا الملف الوحيد في المشروع الذي يُسمح فيه بـ `Color(0xFF...)`. أي ملف آخر يكتب لونًا صريحًا يُعد عيبًا.

### 3.4 `theme/Theme.kt`

```kotlin
package com.ziadev.selis.core.design.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val DarkScheme = darkColorScheme(
    primary = SignalYellow,
    onPrimary = AppBlack,
    primaryContainer = SignalYellow,
    onPrimaryContainer = AppBlack,
    secondary = InkDark,
    onSecondary = AppBlack,
    background = AppBlack,
    onBackground = InkDark,
    surface = AppBlack,
    onSurface = InkDark,
    surfaceContainerLowest = AppBlack,
    surfaceContainerLow = SurfaceLowDark,
    surfaceContainer = SurfaceLowDark,
    surfaceContainerHigh = SurfaceLowDark,
    surfaceContainerHighest = SurfaceLowDark,
    onSurfaceVariant = InkDark,
    outline = OutlineDark,
    outlineVariant = OutlineDark,
    scrim = Color.Black
)

private val LightScheme = lightColorScheme(
    primary = OchreDark,
    onPrimary = PureWhite,
    primaryContainer = OchreDark,
    onPrimaryContainer = PureWhite,
    secondary = InkLight,
    onSecondary = PureWhite,
    background = BackgroundLight,
    onBackground = InkLight,
    surface = PureWhite,
    onSurface = InkLight,
    surfaceContainerLowest = PureWhite,
    surfaceContainerLow = PureWhite,
    surfaceContainer = BackgroundLight,
    surfaceContainerHigh = PureWhite,
    surfaceContainerHighest = PureWhite,
    onSurfaceVariant = InkLight,
    outline = OutlineLight,
    outlineVariant = OutlineLight,
    scrim = Color.Black
)

enum class ThemeMode { LIGHT, DARK, SYSTEM }

@Composable
fun SelisTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit
) {
    val dark = when (themeMode) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    val scheme = if (dark) DarkScheme else LightScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            WindowCompat.getInsetsController(window, view)
                .isAppearanceLightStatusBars = !dark
        }
    }
    MaterialTheme(
        colorScheme = scheme,
        typography = SelisTypography,
        shapes = SelisShapes,
        content = content
    )
}
```

`dynamicColor` مغلق عن قصد: التطبيق يلتزم الهوية الصفراء والسوداء ولا يتلوّن بلون خلفية المستخدم.

### 3.5 `theme/Shape.kt`

```kotlin
package com.ziadev.selis.core.design.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

val SelisShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(16.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(34.dp)
)

/** الشكل الوحيد المسموح للأزرار والشرائح والشارات */
val PillShape = RoundedCornerShape(50)
```

يُمنع أي شكل خارج هذا الجدول، إلا بتعليق `// intentional shape: …` وسبب مكتوب.

### 3.6 `theme/Spacing.kt`

```kotlin
package com.ziadev.selis.core.design.theme

import androidx.compose.ui.unit.dp

object Spacing {
    val xxs = 4.dp
    val xs = 8.dp
    val sm = 12.dp
    val md = 16.dp
    val lg = 24.dp
    val xl = 32.dp

    /** مساحة لمس، لا مسافة تخطيط */
    val touchTarget = 48.dp
    /** سمك الحدود */
    val hairline = 1.dp
}
```

هذا المقياس يُطبَّق على `padding` و`Arrangement.spacedBy` فقط. أي رقم مسافة غريب (6، 10، 14، 18، 22، 26) يُحوَّل إلى أقرب درجة في المقياس.

### 3.7 `theme/Type.kt`

```kotlin
package com.ziadev.selis.core.design.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.ziadev.selis.core.design.R

/** خط الواجهة: عربي أولًا */
val BodyUiFont = FontFamily(
    Font(R.font.ibm_plex_sans_arabic_regular, FontWeight.Normal),
    Font(R.font.ibm_plex_sans_arabic_medium, FontWeight.Medium),
    Font(R.font.ibm_plex_sans_arabic_semibold, FontWeight.SemiBold),
    Font(R.font.ibm_plex_sans_arabic_bold, FontWeight.Bold)
)

/** خط الشعار: لاتيني، للـ wordmark فقط */
val BrandDisplayFont = FontFamily(
    Font(R.font.space_grotesk_bold, FontWeight.Bold)
)

val SelisTypography = Typography(
    displayLarge = TextStyle(fontFamily = BodyUiFont, fontWeight = FontWeight.Bold, fontSize = 57.sp, lineHeight = 64.sp),
    displayMedium = TextStyle(fontFamily = BodyUiFont, fontWeight = FontWeight.Bold, fontSize = 45.sp, lineHeight = 52.sp),
    displaySmall = TextStyle(fontFamily = BodyUiFont, fontWeight = FontWeight.Bold, fontSize = 36.sp, lineHeight = 44.sp),
    headlineLarge = TextStyle(fontFamily = BodyUiFont, fontWeight = FontWeight.Bold, fontSize = 32.sp, lineHeight = 40.sp),
    headlineMedium = TextStyle(fontFamily = BodyUiFont, fontWeight = FontWeight.SemiBold, fontSize = 28.sp, lineHeight = 36.sp),
    headlineSmall = TextStyle(fontFamily = BodyUiFont, fontWeight = FontWeight.SemiBold, fontSize = 24.sp, lineHeight = 32.sp),
    titleLarge = TextStyle(fontFamily = BodyUiFont, fontWeight = FontWeight.SemiBold, fontSize = 22.sp, lineHeight = 28.sp),
    titleMedium = TextStyle(fontFamily = BodyUiFont, fontWeight = FontWeight.Medium, fontSize = 16.sp, lineHeight = 24.sp),
    titleSmall = TextStyle(fontFamily = BodyUiFont, fontWeight = FontWeight.Medium, fontSize = 14.sp, lineHeight = 20.sp),
    bodyLarge = TextStyle(fontFamily = BodyUiFont, fontWeight = FontWeight.Normal, fontSize = 16.sp, lineHeight = 24.sp),
    bodyMedium = TextStyle(fontFamily = BodyUiFont, fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 20.sp),
    bodySmall = TextStyle(fontFamily = BodyUiFont, fontWeight = FontWeight.Normal, fontSize = 12.sp, lineHeight = 16.sp),
    labelLarge = TextStyle(fontFamily = BodyUiFont, fontWeight = FontWeight.Medium, fontSize = 14.sp, lineHeight = 20.sp),
    labelMedium = TextStyle(fontFamily = BodyUiFont, fontWeight = FontWeight.Medium, fontSize = 12.sp, lineHeight = 16.sp),
    labelSmall = TextStyle(fontFamily = BodyUiFont, fontWeight = FontWeight.Medium, fontSize = 11.sp, lineHeight = 16.sp)
)
```

قواعد التايب:

1. كل أدوار `display*` و`headline*` بخط عربي، لا خط لاتيني.
2. يُمنع `letterSpacing` على نص عربي، ويُمنع `uppercase` على أي نص.
3. الأرقام في الواجهة لاتينية (0-9) لتوحيد الشكل.
4. حجم الخط يتبع إعدادات النظام (`sp`)، ويُمنع نص ثابت بـ `dp`.

### 3.8 `theme/Motion.kt`

```kotlin
package com.ziadev.selis.core.design.theme

import androidx.compose.animation.core.tween

object Motion {
    const val FAST_MS = 160
    const val STANDARD_MS = 240
    const val EMPHASIZED_MS = 320

    val fast = tween<Float>(FAST_MS)
    val standard = tween<Float>(STANDARD_MS)
    val emphasized = tween<Float>(EMPHASIZED_MS)
}
```

داخل الـ composables، خذ الحركة من `MaterialTheme.motionScheme` (`defaultSpatialSpec()`، `fastSpatialSpec()`، `defaultEffectsSpec()`). المدد الثابتة في `Motion` للكود الذي خارج composable فقط.

قواعد الحركة:

1. حركة واحدة في المرة. إن غيّرت الحالة شريط تقدم وزرًا، فحرّك واحدًا واترك الآخر يتبدل فورًا أو بعده بـ 40 مللي.
2. يُمنع أي حركة أطول من 320 مللي أو أقصر من 120 مللي.
3. عند تفعيل `reduce motion` في النظام، صفر حركة (`tween(0)` و`EnterTransition.None`)، وتبقى الحالة مفهومة من النص والأيقونة.
4. لا حركة على أول رسم. `AnimatedVisibility` يبدأ `initiallyVisible = true` إن كان العنصر موجودًا من أول تركيب.
5. يُمنع `animateContentSize` على عناصر `LazyColumn` أثناء التمرير.

### 3.9 المكونات المشتركة

كلها في `core/design/src/main/java/com/ziadev/selis/core/design/component/`.

**`LoadersCard.kt`:** كارت بخلفية `surfaceContainerLow`، شكل `large`، حد `1.dp` بلون `outlineVariant` بشفافية 55%، و`elevation` صفر في كل الحالات. الكارت القابل للضغط يستخدم `Card(onClick = ...)` لا `Modifier.clickable` داخل `Surface`، من أجل الـ ripple والـ semantics.

```kotlin
@Composable
fun LoadersCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = MaterialTheme.shapes.large
    val border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))
    val colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
    val elevation = CardDefaults.cardElevation(defaultElevation = 0.dp, pressedElevation = 0.dp, focusedElevation = 0.dp)
    if (onClick != null) {
        Card(onClick = onClick, modifier = modifier, shape = shape, border = border, colors = colors, elevation = elevation) {
            Column(Modifier.padding(Spacing.md), content = content)
        }
    } else {
        Card(modifier = modifier, shape = shape, border = border, colors = colors, elevation = elevation) {
            Column(Modifier.padding(Spacing.md), content = content)
        }
    }
}
```

**`LoadersTopBar.kt`:** شريط علوي موحّد، خلفية `background`، بلا ظل، بحد سفلي `1.dp` بلون `outlineVariant` بشفافية 55%، فيه زر رجوع 40×40 بمساحة لمس 48.

```kotlin
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoadersTopBar(
    title: String,
    onBack: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {}
) {
    Column {
        CenterAlignedTopAppBar(
            title = { Text(title, style = MaterialTheme.typography.titleLarge) },
            navigationIcon = {
                if (onBack != null) {
                    IconButton(onClick = onBack, modifier = Modifier.size(Spacing.touchTarget)) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "رجوع")
                    }
                }
            },
            actions = actions,
            colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                containerColor = MaterialTheme.colorScheme.background
            )
        )
        HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))
    }
}
```

**`LoadingIndicator.kt`:** مؤشر بلا نسبة في داخله. القاعدة: النسبة ممنوعة داخل شكل المؤشر، وإن لزم عرضها فتُعرض نصًا بجانبه.

```kotlin
/** شغل غير محدد المدة: يدور، بلا رقم */
@Composable
fun LoadingIndicator(modifier: Modifier = Modifier, label: String? = null) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary, strokeWidth = 3.dp)
        if (label != null) {
            Spacer(Modifier.height(Spacing.sm))
            Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

/** شغل محدد المدة: شريط مموّج، والنسبة نص بجانبه */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun WavyProgress(progress: Float?, label: String? = null, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        if (progress == null) {
            LinearWavyProgressIndicator(modifier = Modifier.weight(1f))
        } else {
            LinearWavyProgressIndicator(progress = { progress }, modifier = Modifier.weight(1f))
        }
        if (label != null) {
            Spacer(Modifier.width(Spacing.sm))
            Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
```

إن كانت نسخة Material3 لديك لا تحتوي `LinearWavyProgressIndicator`، فاستخدم `LinearProgressIndicator` بنهايات مدورة، وسجّل الفرق في `docs/build.md`. المهم أن تبقى النسبة نصًا بجانب الشريط لا داخله.

**`LoadersChip.kt`:** شكل pill، ارتفاع 32 للفلتر و40 للاختيار، حد `1.dp` حين تكون غير مختارة، وخلفية `primary` ونص `onPrimary` حين تكون مختارة.

**`LoadersButtons.kt`:** الأساسي pill بارتفاع 48 كحد أدنى، خلفية `primary` ونص `onPrimary`. الثانوي pill بحد `1.dp` وخلفية شفافة. زر الأيقونة 40 بمساحة لمس 48. يُمنع زر أساسي أكثر من واحد في الشاشة الواحدة.

**`LoadersListItem.kt`:** ارتفاع 56 للنص فقط، و72 لصف فيه سطران أو صورة مصغّرة. أيقونة أمامية 24، سهم خلفي للتنقل، حد فاصل `1.dp` بين صفوف المجموعة نفسها فقط.

**`EmptyState.kt`:** الحالة الفارغة دائمًا: أيقونة كبيرة، وسطر شرح، وزر واحد.

```kotlin
@Composable
fun EmptyState(
    icon: ImageVector,
    title: String,
    hint: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    Column(
        Modifier.fillMaxSize().padding(Spacing.lg),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(72.dp), tint = MaterialTheme.colorScheme.outlineVariant)
        Spacer(Modifier.height(Spacing.md))
        Text(title, style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(Spacing.xs))
        Text(hint, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
        if (actionLabel != null && onAction != null) {
            Spacer(Modifier.height(Spacing.lg))
            PrimaryButton(text = actionLabel, onClick = onAction)
        }
    }
}
```

### 3.10 الشاشة الرئيسية في `:app`

1. `app/src/main/java/com/ziadev/selis/MainActivity.kt`: اجعل `setContent { SelisTheme { HomeScreen() } }`.
2. `app/src/main/java/com/ziadev/selis/navigation/SelisNavHost.kt`: ابدأ بـ `NavHost` فيه مسار واحد `home` فقط. سينمو التنقل مع كل ميزة.
3. `app/src/main/java/com/ziadev/selis/ui/HomePlaceholder.kt`: `Scaffold` فيه `LoadersTopBar("مستنداتي")` و`EmptyState(Icons.Outlined.Description, "لا توجد مستندات بعد", "صوّر أول ورقة وستظهر هنا", "تصوير ورقة")`. الزر الآن يفعل شيئًا واحدًا: `Toast` أو لوج، لأنه سيتصل بالكاميرا في الخطوة 3.
4. `android:supportsRtl="true"` موجود في المانيفست، واختبر أن الواجهة تظهر من اليمين إلى اليسار.

### 3.11 التحقق

1. التطبيق يفتح، والشريط العلوي عربي من اليمين، والحالة الفارغة في الوسط، وزر واحد أصفر.
2. بدّل الوضع من إعدادات النظام إلى داكن ثم فاتح: الخلفية `#101010` والأصفر `#FFD400`. في الفاتح: خلفية `#F7F7F5` والمغرة `#A87C00`.
3. `rg 'Color\(0xFF' app core feature --glob '!**/theme/Color.kt'` يعود بصفر نتيجة.
4. `rg 'elevation\s*=\s*[1-9]' app core feature` يعود بصفر نتيجة.
5. `rg 'Color\.Black|Color\.White' app core feature --glob '!**/theme/Color.kt'` يعود بصفر نتيجة.
6. الخط العربي ظاهر فعلًا (إن ظهر خط النظام الافتراضي، فملفات الخط ليست في `res/font` أو الأسماء خاطئة).

### 3.12 ما يُبنى على هذه الخطوة

كل شاشة قادمة تستخدم `LoadersTopBar` و`LoadersCard` و`EmptyState`. والخطوة التالية تضع قاعدة البيانات، لأن الكاميرا ستكتب فيها.

---

## 4. الخطوة 2: البيانات، الكيانات، قاعدة البيانات، التخزين

**الهدف:** `:core:model` فيه الكيانات النقية، و`:core:data` فيه Room والمستودعات وتخزين الملفات و`AppContainer`، والتطبيق ما زال يفتح بنفس الشاشة.

### 4.1 `:core:model`

موديول بلا أندرويد. الملفات في `core/model/src/main/java/com/ziadev/selis/core/model/`:

```kotlin
package com.ziadev.selis.core.model

data class Document(
    val id: String,
    val title: String,
    val folderId: String?,
    val createdAt: Long,
    val updatedAt: Long,
    val pageCount: Int,
    val coverPath: String?,
    val isDeleted: Boolean,
    val deletedAt: Long?
)

data class Page(
    val id: String,
    val documentId: String,
    val index: Int,
    val originalPath: String,
    val processedPath: String?,
    val maskPath: String?,
    val quadJson: String?,
    val rotation: Int,
    val filter: FilterMode,
    val ocrStatus: OcrStatus
)

enum class FilterMode { ORIGINAL, ENHANCED_COLOR, GRAYSCALE, BLACK_WHITE }
enum class OcrStatus { PENDING, RUNNING, DONE, FAILED, DISABLED }

data class Folder(
    val id: String,
    val name: String,
    val parentId: String?,
    val createdAt: Long,
    val isSystem: Boolean
)

data class Quad(val points: List<PointF2>)
data class PointF2(val x: Float, val y: Float)
```

`Quad` و`PointF2` من تصميمنا لا من أندرويد، حتى يبقى `:core:model` نقيًا.

### 4.2 `:core:data`: الكيانات والـ DAO

`settings.gradle.kts`: `include(":core:model")` و`include(":core:data")`.
`app/build.gradle.kts`: `implementation(project(":core:data"))` وأيضًا `implementation(project(":core:model"))`.

`:core:model` مكتوب صريحًا في `app` لأن أنواعه (`Document`، `FilterMode`، `Quad`) تظهر في توقيعات المستودعات، ومع `implementation` في `:core:data` لن تكون ظاهرة لمن فوقها.

`core/data/build.gradle.kts` يضيف:

```kotlin
plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.ksp)
}

dependencies {
    implementation(project(":core:model"))
    implementation(libs.room.runtime)
    implementation(libs.room.ktx)
    ksp(libs.room.compiler)
    implementation(libs.datastore.preferences)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.exifinterface)
}
```

**`data/local/Entities.kt`:** الجداول التالية بالضبط، وأسماؤها وأعمدتها هي عقد التخزين:

```kotlin
@Entity(tableName = "documents", indices = [Index(value = ["folderId", "updatedAt"])])
data class DocumentEntity(
    @PrimaryKey val id: String,
    val title: String,
    val folderId: String?,
    val createdAt: Long,
    val updatedAt: Long,
    val pageCount: Int,
    val coverPath: String?,
    val isDeleted: Boolean = false,
    val deletedAt: Long? = null
)

@Entity(tableName = "pages", indices = [Index(value = ["documentId", "index"])])
data class PageEntity(
    @PrimaryKey val id: String,
    val documentId: String,
    val index: Int,
    val originalPath: String,
    val processedPath: String?,
    val maskPath: String?,
    val quadJson: String?,
    val rotation: Int = 0,
    val filter: String = "BLACK_WHITE",
    val ocrStatus: String = "PENDING"
)

@Entity(tableName = "folders")
data class FolderEntity(
    @PrimaryKey val id: String,
    val name: String,
    val parentId: String?,
    val createdAt: Long,
    val isSystem: Boolean = false
)

@Entity(tableName = "page_text")
data class PageTextEntity(
    @PrimaryKey val pageId: String,
    val documentId: String,
    val text: String,
    val normalized: String,
    val lang: String,
    val updatedAt: Long
)

@Fts4(contentEntity = PageTextEntity::class, tokenizer = FtsOptions.TOKENIZER_UNICODE61)
@Entity(tableName = "page_text_fts")
data class PageTextFts(
    val normalized: String
)

@Entity(tableName = "signatures")
data class SignatureEntity(
    @PrimaryKey val id: String,
    val path: String,
    val createdAt: Long
)
```

**`data/local/Daos.kt`:** كل استعلام يُكتب هنا. أهمها:

- `DocumentDao`: `observeAll()` يعيد `Flow<List<DocumentEntity>>` مرتبة بـ `updatedAt DESC` و`isDeleted = 0`، و`observeTrash()`، و`observeInFolder(folderId)`، و`getById(id)`، و`upsert`، و`softDelete(id, deletedAt)`، و`restore(id)`، و`purgeDeletedBefore(ts)`.
- `PageDao`: `observeByDocument(documentId)` مرتبة بـ `index`، و`upsertAll`، و`deleteByDocument`، و`updateIndex(id, index)`.
- `FolderDao`: `observeAll()`، و`upsert`، و`delete`، و`observeDocumentCount(folderId)`.
- `PageTextDao`: `upsert`، و`search(query)` تعيد `Flow<List<PageTextHit>>` من `page_text_fts` بـ `MATCH`، و`deleteByDocument`.
- `SignatureDao`: `observeAll()`، و`insert`، و`delete`.

البحث النصي يُكتب هكذا:

```kotlin
@Query("""
    SELECT p.pageId AS pageId, p.documentId AS documentId, p.text AS text
    FROM page_text p
    JOIN page_text_fts ON page_text_fts.docid = p.rowid
    WHERE page_text_fts MATCH :query
    ORDER BY p.updatedAt DESC
""")
fun search(query: String): Flow<List<PageTextHit>>
```

`tokenizer = FtsOptions.TOKENIZER_UNICODE61` مقصود: التوكنيزر الافتراضي في FTS4 يقسم على الحروف اللاتينية، والعربي يُقسم خطأً. يلزم `import androidx.room.Fts4` و`import androidx.room.FtsOptions`.

**`data/local/SelisDatabase.kt`:**

```kotlin
@Database(
    entities = [DocumentEntity::class, PageEntity::class, FolderEntity::class,
                PageTextEntity::class, PageTextFts::class, SignatureEntity::class],
    version = 1,
    exportSchema = true
)
abstract class SelisDatabase : RoomDatabase() {
    abstract fun documentDao(): DocumentDao
    abstract fun pageDao(): PageDao
    abstract fun folderDao(): FolderDao
    abstract fun pageTextDao(): PageTextDao
    abstract fun signatureDao(): SignatureDao
}
```

قواعد قاعدة البيانات:

1. `exportSchema = true` وملف المخطط يُحفظ في `core/data/schemas/` (حدده في `ksp { arg("room.schemaLocation", "$projectDir/schemas") }`).
2. يُمنع `fallbackToDestructiveMigration` في الإصدار النهائي. كل تغيير مخطط له `Migration` مكتوب.
3. الحذف النهائي لمستند يتم في معاملة واحدة (transaction) على ثلاثة جداول على الأقل: `pages`، و`page_text`، و`documents`.
4. فهرسان إجباريان: `documents(folderId, updatedAt)` و`pages(documentId, index)`. الشاشات تفتح بهما بسرعة.

### 4.3 `data/file/FileStore.kt`: تخزين الملفات

شكل التخزين على القرص ثابت، وكل مسار في الكود يُحسب من هنا لا من الشاشة:

```
/data/data/com.ziadev.selis/files/documents/<documentId>/
    original/p001.jpg
    processed/p001.jpg
    mask/p001.png
    page.json
    ocr/p001.txt
/data/data/com.ziadev.selis/files/exports/      (مؤقت للطباعة والمشاركة)
/data/data/com.ziadev.selis/databases/app.db
/data/data/com.ziadev.selis/datastore/settings.preferences_pb
```

واجهة `FileStore`:

```kotlin
class FileStore(private val context: Context) {
    fun documentDir(documentId: String): File
    fun originalFile(documentId: String, index: Int): File   // p001.jpg
    fun processedFile(documentId: String, index: Int): File
    fun maskFile(documentId: String, index: Int): File
    fun pageJsonFile(documentId: String, index: Int): File
    fun ocrTextFile(documentId: String, index: Int): File
    fun exportsDir(): File
    fun newDocumentId(): String
    fun deleteDocumentFiles(documentId: String)
    fun cleanOldExports(olderThanMs: Long = 24 * 60 * 60 * 1000L)
    fun freeSpaceBytes(): Long
}
```

قواعد التخزين:

1. كل الملفات في مساحة التطبيق الخاصة. لا كتابة في الذاكرة المشتركة إلا حين يصدّر المستخدم بنفسه.
2. التصدير الافتراضي عبر `MediaStore` في `Documents/Selis/`، أو عبر SAF إن اختار المستخدم مجلدًا.
3. ملفات `exports/` تُمحى بعد 24 ساعة أو عند فتح التطبيق، أيهما أقرب.
4. الحذف النهائي يمحو الملفات من القرص فعلًا، لا الصف فقط.
5. التطبيق يحذر عند 80% من المساحة المتاحة، ولا يوجد حد أقصى لعدد الصفحات في الكود.

### 4.4 `AppContainer.kt`: حقن التبعيات اليدوي

في `app/src/main/java/com/ziadev/selis/AppContainer.kt`:

```kotlin
class AppContainer(context: Context) {
    private val appContext = context.applicationContext

    val database: SelisDatabase by lazy {
        Room.databaseBuilder(appContext, SelisDatabase::class.java, "app.db")
            .addMigrations(*Migrations.ALL)
            .build()
    }

    val fileStore by lazy { FileStore(appContext) }
    val documentRepository by lazy { DocumentRepository(database.documentDao(), database.pageDao(), fileStore) }
    val folderRepository by lazy { FolderRepository(database.folderDao()) }
    val searchRepository by lazy { SearchRepository(database.pageTextDao()) }
    val settingsRepository by lazy { SettingsRepository(appContext) }
}
```

و`SelisApp`:

```kotlin
class SelisApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        container.fileStore.cleanOldExports()
    }
}
```

يُمنع إضافة Hilt أو Koin أو أي مكتبة حقن. الهدف الحجم، والهدف الآخر أن يفهم أي قارئ للمشروع من أين تأتي كل تبعية.

### 4.5 التحقق

1. `./gradlew :app:assembleDebug` ناجح.
2. اكتب اختبارًا آليًا في `core/data/src/androidTest/java/.../DocumentDaoTest.kt` يقوم بما يلي: يفتح قاعدة في الذاكرة، ويضع مستندًا، ويقرأه، ويجري حذفًا ناعمًا، ويتأكد من خروجه من القائمة العادية ودخوله السلة.
3. `./gradlew :core:data:connectedDebugAndroidTest` ناجح على جهاز أو محاكي.
4. التطبيق ما زال يفتح على الحالة الفارغة.
5. بعد أول تشغيل، `adb shell run-as com.ziadev.selis ls -R files databases` يُظهر `databases/app.db` موجودًا.

### 4.6 ما يُبنى على هذه الخطوة

الكاميرا ستكتب صورة في `files/documents/<id>/original/` وتضع صفًا في `pages`. وكل شاشة بعد ذلك تقرأ من المستودعات لا من الملفات مباشرة.

---

## 5. الخطوة 3: الكاميرا، المعاينة، التصوير، حفظ الخام

**الهدف:** المستخدم يضغط «تصوير ورقة» فتفتح الكاميرا بملء الشاشة، ويصوّر، وتُحفظ الصورة الخام على القرص مع بيانات الاتجاه، وتظهر مصغّرة وعدّاد صفحات.

### 5.1 الموديول

1. `include(":feature:scan")` في `settings.gradle.kts`، و`implementation(project(":feature:scan"))` في `app`.
2. `feature/scan/build.gradle.kts` يضيف:

```kotlin
dependencies {
    implementation(project(":core:design"))
    implementation(project(":core:model"))
    implementation(project(":core:data"))
    implementation(platform(libs.compose.bom))
    implementation(libs.compose.ui)
    implementation(libs.compose.material3)
    implementation(libs.compose.material.icons.extended)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.camerax.core)
    implementation(libs.camerax.camera2)
    implementation(libs.camerax.lifecycle)
    implementation(libs.camerax.view)
    implementation(libs.androidx.exifinterface)
    implementation(libs.coil.compose)
    implementation(libs.kotlinx.coroutines.android)
}
```

### 5.2 الصلاحية في المانيفست

في `app/src/main/AndroidManifest.xml` داخل `<manifest>`:

```xml
<uses-permission android:name="android.permission.CAMERA" />
```

`CAMERA` هي الصلاحية الوحيدة التي تُطلب من المستخدم في هذا الإصدار. يُمنع `READ_MEDIA_IMAGES` و`WRITE_EXTERNAL_STORAGE`، لأن الاستيراد عبر Photo Picker والكتابة عبر MediaStore أو SAF.

### 5.3 الملفات

```
feature/scan/src/main/java/com/ziadev/selis/feature/scan/
    camera/CameraScreen.kt        شاشة المعاينة الكاملة
    camera/CameraViewModel.kt     الحالة والأحداث
    camera/CameraController.kt    تجهيز CameraX والربط بالدورة الحياتية
    camera/CaptureSaver.kt        حفظ الصورة الخام مع EXIF
    permission/PermissionGate.kt  طلب الصلاحية وشرحها
```

### 5.4 `CameraController.kt`

الـ API الأساسية:

```kotlin
val providerFuture = ProcessCameraProvider.getInstance(context)

val preview = Preview.Builder().build().also {
    it.surfaceProvider = previewView.surfaceProvider
}

val imageCapture = ImageCapture.Builder()
    .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
    .build()

val imageAnalysis = ImageAnalysis.Builder()
    .setTargetResolution(Size(480, 480))
    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
    .setOutputImageFormat(ImageAnalysis.OUTPUT_IMAGE_FORMAT_RGBA_8888)
    .build()

providerFuture.addListener({
    val provider = providerFuture.get()
    provider.unbindAll()
    provider.bindToLifecycle(lifecycleOwner, CameraSelector.DEFAULT_BACK_CAMERA, preview, imageCapture, imageAnalysis)
}, ContextCompat.getMainExecutor(context))
```

قواعد:

1. المعاينة بملء الشاشة، وبلا تأخير محسوس. زمن الفتح حتى معاينة جاهزة: ≤ 1.2 ثانية على جهاز متوسط، و≤ 2.0 ثانية على جهاز قديم.
2. شريط علوي شفاف فيه: رجوع، فلاش (`ImageCapture.FLASH_MODE_AUTO/ON/OFF`)، وإعدادات سريعة.
3. خطأ «الكاميرا مشغولة» (عند تعذر `bindToLifecycle` أو عدم توفر `CameraInfo`) يتحول إلى كارت فشل بسبب مفهوم وزر «إعادة المحاولة»، لا رسالة تقنية.
4. `unbindAll()` قبل كل `bindToLifecycle`، وإلا فتحت الشاشة مرة أخرى فارغة بعد الرجوع.

### 5.5 `CaptureSaver.kt`

التصوير يتم إلى ملف مباشرة، لا إلى صورة في الذاكرة:

```kotlin
val outputOptions = ImageCapture.OutputFileOptions.Builder(file).build()
imageCapture.takePicture(outputOptions, executor, object : ImageCapture.OnImageSavedCallback {
    override fun onImageSaved(output: ImageCapture.OutputFileResults) { /* مسار الملف */ }
    override fun onError(exc: ImageCaptureException) { /* خطأ مفهوم */ }
})
```

بعد الحفظ:

1. اقرأ الاتجاه بـ `ExifInterface(file.path).getAttributeInt(TAG_ORIENTATION, ORIENTATION_NORMAL)`.
2. سجّل الـ orientation في `page.json` بجانب إحداثيات القص، حتى تعرف المعالجة كيف تديرها.
3. اقرأ عرض الصورة وارتفاعها بـ `BitmapFactory.Options.inJustDecodeBounds = true` دون تحميل الصورة.
4. اكتب صفًا في `pages` بحالة `ocrStatus = PENDING` و`filter = BLACK_WHITE` الافتراضي.

الدقة: أعلى دقة يدعمها الجهاز، والافتراضي نحو 12 ميجا أو أقرب قيمة يدعمها. يُمنع تصغير الصورة عند الالتقاط، والتصغير يحدث في التحليل فقط.

### 5.6 `CameraViewModel.kt`

- `data class CameraUiState(val isReady: Boolean, val permission: PermissionState, val pages: List<PageThumb>, val isCapturing: Boolean, val error: AppError?)`
- `onShutter()` يرسل حدث التقاط، وبعد الحفظ يضيف مصغّرة إلى القائمة.
- `AppError` هو `sealed class` بأكواد ثابتة (`CAMERA_BUSY`, `OUT_OF_SPACE`, `FILE_CORRUPT`, `PERMISSION_DENIED`, `PERMISSION_DENIED_FOREVER`)، ولكل كود رسالة عربية وإنجليزية في `strings.xml`. يُمنع أي رسالة تحتوي اسم استثناء أو مسار ملف.

### 5.7 `CameraScreen.kt`

- `AndroidView(factory = { PreviewView(it) })` بملء الشاشة.
- شريط مصغّرات أسفل الشاشة (ارتفاع 72) فيه عدد الصفحات، وكل مصغّرة بـ `AsyncImage` من Coil على `originalPath`.
- زر تصوير 72 في الوسط، ومساحة لمسه 48 على الأقل.
- `PermissionGate`: إن رُفضت الصلاحية مرة، تظهر شاشة شرح فيها سبب الصلاحية وزر «افتح الإعدادات» ينادي `Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)`.

### 5.8 ربط الشاشة بالتنقل

في `SelisNavHost.kt` أضف مسار `scan`، واجعل زر «تصوير ورقة» في الرئيسية ينتقل إليه. الرجوع من الكاميرا يعود إلى الرئيسية دون فقدان شيء.

### 5.9 التحقق

1. أول فتح للكاميرا يطلب الصلاحية مرة واحدة مع سطر شرح قبلها.
2. إن رفضت الصلاحية، تظهر شاشة شرح وزر «افتح الإعدادات»، لا شاشة فارغة.
3. صوّر ورقة: `adb shell run-as com.ziadev.selis ls files/documents` يُظهر مجلدًا جديدًا فيه `original/p001.jpg`.
4. حجم الصورة معقول (لا 200 كيلو)، وأبعادها كبيرة (تحقق بـ `identify` أو من `BitmapFactory`).
5. ظهرت مصغّرة في الشريط وأصبح العدّاد 1.
6. أدر الجهاز وأنت في الكاميرا: لا انهيار، والمعاينة عادت.
7. الوقت من الضغط على الزر حتى ظهور المصغّرة: ≤ 250 مللي على الجهاز المتوسط و≤ 450 على القديم. سجّله في `docs/build.md`.

### 5.10 ما يُبنى على هذه الخطوة

الكشف سيلتصق بنفس المعاينة (نفس `ImageAnalysis`)، والقص سيعمل على الصورة الخام التي حُفظت هنا.

---

## 6. الخطوة 4: كشف حدود الورقة

**الهدف:** إطار أصفر يتحرك فوق الورقة في المعاينة، يتحدث أربع مرات في الثانية، وبلا اهتزاز.

### 6.1 الموديول

1. `include(":core:imaging")` و`implementation(project(":core:imaging"))` في `app` و`:feature:scan`.
2. `core/imaging/build.gradle.kts` يضيف:

```kotlin
dependencies {
    implementation(project(":core:model"))
    api(libs.opencv)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.androidx.core.ktx)
}
```

`api` لا `implementation`، لأن أنواع OpenCV (`Mat`، `Point`) تظهر في توقيعات `:core:imaging` التي تنادي عليها `:feature:scan`.

### 6.2 تحميل OpenCV

في `SelisApp.onCreate()` قبل أي استخدام:

```kotlin
if (!OpenCVLoader.initLocal()) {
    // التطبيق يفتح، لكن الكشف والقص يتعطلان، وتظهر رسالة مفهومة في شاشة الكاميرا
}
```

`initLocal()` هي الطريقة الصحيحة مع حزمة `org.opencv:opencv` من Maven. إن لم يجدها المترجم، فالنسخة أقدم وتستخدم `initDebug()`، وسجّل الفرق.

### 6.3 `DocumentDetector.kt`

المدخل `Bitmap` بحجم 480، والمخرج `Quad?` بنقاط نسبية من 0 إلى 1 (لا بالبكسل)، حتى تعمل الشاشات بأي مقاس.

الخطوات بالـ API:

```kotlin
val src = Mat()
Utils.bitmapToMat(bitmap, src)                 // Bitmap إلى Mat
val gray = Mat()
Imgproc.cvtColor(src, gray, Imgproc.COLOR_RGBA2GRAY)
Imgproc.GaussianBlur(gray, gray, Size(5.0, 5.0), 0.0)
val edges = Mat()
Imgproc.Canny(gray, edges, 50.0, 150.0)        // العتبات تُضبط مرة واحدة على 20 صورة
val contours = mutableListOf<MatOfPoint>()
Imgproc.findContours(edges, contours, Mat(), Imgproc.RETR_LIST, Imgproc.CHAIN_APPROX_SIMPLE)
// لكل كونتور: approxPolyDP بدقة 2% من المحيط، ونقبل 4 نقاط فقط
Imgproc.approxPolyDP(contour, approx, 0.02 * Imgproc.arcLength(MatOfPoint2f(*contour.toArray()), true), true)
// الفلترة: isContourConvex ومساحة أكبر من 15% من الصورة
Imgproc.contourArea(approx)
```

ترتيب الزوايا: أعلى يسار، أعلى يمين، أسفل يمين، أسفل يسار. يتم الترتيب بجمع الإحداثيات وطرحها (أصغر مجموع = أعلى يسار، وأكبر مجموع = أسفل يمين، وأصغر فرق = أعلى يمين، وأكبر فرق = أسفل يسار)، ويُمنع الاعتماد على ترتيب `findContours`.

اختيار أفضل رباعي: أكبر مساحة، ثم استقامة الزوايا (كل زاوية قريبة من 90 درجة بفرق أقل من 30 درجة). إن لم يوجد رباعي مقبول، فأعد `null` ولا ترسم إطارًا وهميًا.

### 6.4 حلقة التحليل

```kotlin
imageAnalysis.setAnalyzer(analysisExecutor) { imageProxy ->
    val now = SystemClock.elapsedRealtime()
    if (now - lastAnalysisMs < 250L) { imageProxy.close(); return@setAnalyzer }
    lastAnalysisMs = now
    val bitmap = imageProxy.toBitmap()          // ImageProxy إلى Bitmap (RGBA_8888)
    val quad = detector.detect(bitmap)          // يعمل على Dispatchers.Default
    onQuad(quad)
    imageProxy.close()
}
```

قواعد:

1. تحليل إطار كل 250 مللي، لا كل إطار. كل إطار يستهلك البطارية بلا فائدة.
2. يتوقف الكشف أثناء الكتابة على الشاشة أو السحب.
3. زمن تحليل الإطار: ≤ 60 مللي متوسطًا و≤ 120 مللي على الحد الأدنى. يُقاس بلوج داخلي في بناء الـ debug فقط.
4. يُمنع أي عمل ثقيل على الخيط الرئيسي.

### 6.5 رسم الإطار

- طبقة `Canvas` فوق `PreviewView` ترسم أربع زوايا وخطوطًا، بلون `MaterialTheme.colorScheme.primary`، وسمك 2dp، مع دوائر صغيرة على الزوايا.
- التحويل من إحداثيات التحليل (نسبية) إلى إحداثيات الشاشة: احسب نسبة `PreviewView` مع `FILL_CENTER` (أكبر من نسبة الصورة، ومتمركزة)، واضرب النقطة النسبية في مقاس العرض بعد التصحيح.
- يتحرك الإطار بسلاسة: مرّر النقاط بـ `animateFloatAsState` بمدة `Motion.FAST_MS`، ولا تجعلها تقفز عند كل إطار.
- إن لم توجد ورقة: يختفي الإطار وتظهر رسالة خفيفة «قرّب الورقة وحسّن الإضاءة».
- يتوقف الكشف حين تخرج الورقة من الشاشة.

### 6.6 التحقق

1. جرّب على 20 ورقة مختلفة: بيضاء، وملوّنة، ومطبوعة، ومكتوبة بخط اليد، على مكتب غامق، وعلى مكتب فاتح، وبإضاءة جانبية. يجب أن يظهر الإطار صحيحًا على 18 على الأقل.
2. الإطار يلتصق بالورقة وأنت تحرك الهاتف، بلا اهتزاز.
3. البطارية لا تنقص أكثر من 4% في عشر دقائق معاينة متصلة.
4. سجّل متوسط زمن التحليل في `docs/build.md` من جهاز الفئة الدنيا.

### 6.7 ما يُبنى على هذه الخطوة

الرباعي الذي يُحسب هنا هو نفسه الذي ستبدأ به شاشة القص كمقابض، وهو الذي سيستخدمه التحويل المنظوري.

---
## 7. الخطوة 5: شاشة القص والتصحيح المنظوري

**الهدف:** المستخدم يعدّل زوايا الورقة بإصبعه (بعدسة مكبرة)، والتطبيق يخرج صورة مستطيلة مستقيمة بدقة كاملة.

### 7.1 الملفات

```
core/imaging/src/main/java/com/ziadev/selis/core/imaging/
    quad/QuadUtils.kt            ترتيب الزوايا، تصحيح الرباعي المقلوب، حساب العرض والارتفاع
    warp/PerspectiveWarper.kt    التحويل المنظوري على الدقة الكاملة
feature/scan/src/main/java/com/ziadev/selis/feature/scan/crop/
    CropScreen.kt                الواجهة والمقابض والعدسة المكبرة
    CropViewModel.kt             حالة الرباعي والتاريخ (undo)
    Magnifier.kt                 العدسة المكبرة
```

### 7.2 `QuadUtils.kt`

- `orderCorners(points: List<PointF2>): List<PointF2>` بترتيب: أعلى يسار، أعلى يمين، أسفل يمين، أسفل يسار.
- `isSelfIntersecting(quad)` و`fixSelfIntersection(quad)`: إن تقاطع الرباعي مع نفسه، فبدّل الزاويتين، ولا تعرض خطأً للمستخدم.
- `outputSize(quad, imageWidth, imageHeight)`: عرض الناتج = أطول ضلع أفقي، وارتفاعه = أطول ضلع رأسي. الحد الأدنى 100 بكسل، والأقصى دقة الصورة الأصلية.
- كل هذه الدوال تعمل بنقاط نسبية، والتحويل إلى بكسل يحدث عند التنفيذ فقط.

### 7.3 `PerspectiveWarper.kt`

```kotlin
fun warp(source: Bitmap, quad: List<PointF2>, rotationDegrees: Int): Bitmap {
    val src = Mat()
    Utils.bitmapToMat(source, src)

    val w = source.width.toDouble()
    val h = source.height.toDouble()
    val srcPoints = MatOfPoint2f(*quad.map { Point(it.x * w, it.y * h) }.toTypedArray())

    val (outW, outH) = QuadUtils.outputSize(quad, source.width, source.height)
    val dstPoints = MatOfPoint2f(
        Point(0.0, 0.0), Point(outW.toDouble(), 0.0),
        Point(outW.toDouble(), outH.toDouble()), Point(0.0, outH.toDouble())
    )

    val m = Imgproc.getPerspectiveTransform(srcPoints, dstPoints)
    val dst = Mat()
    Imgproc.warpPerspective(src, dst, m, Size(outW.toDouble(), outH.toDouble()), Imgproc.INTER_CUBIC)

    // تدوير الناتج إن طلب المستخدم 90 درجة
    val rotated = if (rotationDegrees % 360 == 0) dst else rotateMat(dst, rotationDegrees)

    val out = Bitmap.createBitmap(rotated.cols(), rotated.rows(), Bitmap.Config.ARGB_8888)
    Utils.matToBitmap(rotated, out)
    return out
}
```

قواعد:

1. التحويل يتم على **الدقة الكاملة**، لا على النسخة المصغّرة. المصغّرة للكشف والمعاينة فقط.
2. الحفظ في ملف جديد `processed/p001.jpg`، ويبقى الأصل `original/p001.jpg` كما هو للرجوع.
3. أي استثناء في التحويل يُلتقط ويعيد `ImagingError.WARP_FAILED`، وتبقى الصفحة بحالة «فشل» ونص مفهوم، والأصل موجود لإعادة المحاولة.

### 7.4 `CropScreen.kt`

1. تظهر الصفحة على شاشة القص، ويظهر الرباعي المكتشف كمقابض (أربع دوائر بقطر 24، ومساحة لمس 48).
2. أثناء سحب أي مقبض تظهر **عدسة مكبرة** فوق الإصبع: دائرة بقطر 96، وفيها تكبير 2x، وتبقى ظاهرة طوال السحب.
3. أسفل الصورة: «تلقائي» (يعيد الرباعي المقترح)، «تدوير 90°»، «إعادة تصوير»، «تمام».
4. يستطيع المستخدم التكبير بإصبعين، وفي وضع التكبير يتحول السحب إلى تنقل بدل تعديل الزوايا. الفصل بين الوضعين بـ `detectTransformGestures` مع حد أدنى للتكبير: أقل من 1.2x يعني تعديل زوايا، وأكثر يعني تنقلًا.
5. «تمام» يشغّل التحويل على الدقة الكاملة، ثم يمسح المصغّرة ويضع الجديدة.

### 7.5 العدسة المكبرة

الطريقة المضمونة (تعمل على كل نسخة Compose): `Canvas` ترسم جزء الصورة الواقع تحت الإصبع داخل دائرة.

```kotlin
@Composable
fun Magnifier(
    bitmap: ImageBitmap,
    centerInImage: Offset,     // إحداثيات الإصبع داخل الصورة
    viewportSize: Size,        // مقاس الصورة على الشاشة
    zoom: Float = 2f,
    diameter: Dp = 96.dp
) {
    Canvas(Modifier.size(diameter)) {
        val srcW = size.width / zoom
        val srcH = size.height / zoom
        val src = Rect(centerInImage - Offset(srcW / 2f, srcH / 2f), Size(srcW, srcH))
        clipPath(Path().apply { addOval(Rect(Offset.Zero, size)) }) {
            drawImage(
                image = bitmap,
                srcOffset = IntOffset(src.left.toInt(), src.top.toInt()),
                srcSize = IntSize(srcW.toInt(), srcH.toInt()),
                dstSize = IntSize(size.width.toInt(), size.height.toInt())
            )
        }
        drawCircle(color = Color.White, style = Stroke(width = 2f))
    }
}
```

إن كانت نسخة Compose لديك فيها `Modifier.magnifier(...)`، فاستخدمها، وهي أبسط. المهم أن يكون القطر 96 والتكبير 2x، وأن تكون العدسة فوق الإصبع لا تحته.

### 7.6 التحقق

1. اقصّ 20 ورقة مصوّرة بزوايا مائلة من 15 إلى 45 درجة: الناتج مستطيل مستقيم بلا انحناء.
2. العدسة تظهر مع كل سحب، على كل جهاز جرّبته.
3. زوايا متقاطعة: التطبيق يصلحها وحده بلا رسالة خطأ.
4. بعد الحفظ: `files/documents/<id>/original/p001.jpg` ما زال موجودًا، و`processed/p001.jpg` موجود بحجم أكبر من صفر.
5. افتح `processed/p001.jpg` على الحاسوب وانظر إليه بعينك. إن كان النص مائلًا، ففي ترتيب الزوايا خطأ.

### 7.7 ما يُبنى على هذه الخطوة

الصورة المعالجة هي التي ستعمل عليها الفلاتر، وهي التي ستدخل الـ PDF.

---

## 8. الخطوة 6: تصدير PDF لأول مرة (التطبيق يصبح مفيدًا)

**الهدف:** من التصوير إلى ملف PDF يُشارك على واتساب في أقل من دقيقة، فيصبح التطبيق أداة تعمل.

**لماذا هنا لا في الآخر:** إن انتظرت أربعين خطوة، فأول بناء حقيقي سيكون بعد أسبوعين. هنا ترى الناتج النهائي مبكرًا، وكل تحسين بعد ذلك يصبح إضافة إلى شيء يعمل.

### 8.1 الموديول

`include(":core:pdf")` و`include(":feature:export")`.

`implementation(project(":core:pdf"))` في `:feature:export`، و`implementation(project(":feature:export"))` في `app`.

`:feature:export` يُنشأ في هذه الخطوة (لأن شيت التصدير وشيت النتيجة جزء من المسار الأساسي)، والخطوة 13 توسّعه بأدوات PDF فقط.

`core/pdf/build.gradle.kts`:

```kotlin
dependencies {
    implementation(project(":core:model"))
    implementation(project(":core:data"))
    implementation(libs.pdfbox.android)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.androidx.core.ktx)
}
```

### 8.2 `PdfWriter.kt`

إنتاج الـ PDF يستخدم `android.graphics.pdf.PdfDocument` من المنصة، لا مكتبة. لا تبعية جديدة، ولا ترخيص إضافي.

```kotlin
enum class PageSize { A4, LETTER, IMAGE }

fun writePdf(
    pages: List<PageSource>,          // bitmap مع أبعاد الصورة الأصلية
    pageSize: PageSize,
    quality: Int,                     // 90 / 75 / 55
    pageNumbers: Boolean,
    startNumber: Int,
    out: OutputStream
) {
    val doc = PdfDocument()
    pages.forEachIndexed { i, source ->
        val (w, h) = when (pageSize) {
            PageSize.A4 -> 595 to 842          // نقاط عند 72dpi
            PageSize.LETTER -> 612 to 792
            PageSize.IMAGE -> source.width to source.height
        }
        val info = PdfDocument.PageInfo.Builder(w, h, i + 1).create()
        val page = doc.startPage(info)
        val canvas = page.canvas

        // ترتيب الصورة داخل الصفحة: تحافظ على النسبة، وتتوسط، وبلا تمديد
        val scale = minOf(w.toFloat() / source.width, h.toFloat() / source.height)
        val dw = source.width * scale
        val dh = source.height * scale
        val left = (w - dw) / 2f
        val top = (h - dh) / 2f
        val paint = Paint(Paint.FILTER_BITMAP_FLAG or Paint.ANTI_ALIAS_FLAG)
        canvas.drawBitmap(source.bitmap, null, RectF(left, top, left + dw, top + dh), paint)

        if (pageNumbers) {
            val textPaint = Paint().apply {
                textSize = 11f * 1.33f
                color = android.graphics.Color.BLACK
                textAlign = Paint.Align.CENTER
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            }
            canvas.drawText((startNumber + i).toString(), w / 2f, h - 24f, textPaint)
        }

        doc.finishPage(page)
    }
    doc.writeTo(out)
    doc.close()
}
```

قواعد التصدير:

1. الافتراضي: A4، جودة متوسطة، كل الصفحات، اسم المستند.
2. هوامش صفر، والمحتوى يتوسط، والنسبة محفوظة. يُمنع تمديد الصورة.
3. الصفحة تُرسم على الصفحة بمقاسها، والجودة تتحكم في ضغط JPEG قبل الرسم (إعادة ترميز `Bitmap.compress(JPEG, quality)`).
4. التصدير لمستند أكبر من 10 صفحات يتم في الخلفية (الخطوة 16)، وفي الأول اجعله في `viewModelScope` مع شريط تقدم.

### 8.3 مكان الملف

- **أندرويد 10 (API 29) وما فوق:** `MediaStore` في `Documents/Selis/` عبر `MediaStore.Files` مع `RELATIVE_PATH = Environment.DIRECTORY_DOCUMENTS + "/Selis"`. لا صلاحية مطلوبة.
- **أندرويد 7 إلى 9 (API 24 إلى 28):** الكتابة في `Documents` العام تتطلب `WRITE_EXTERNAL_STORAGE`، ونحن نرفضها. الحل: `ActivityResultContracts.CreateDocument("application/pdf")` مرة واحدة، ويختار المستخدم المكان، ويكتب التطبيق عبر `contentResolver.openOutputStream(uri)`. لا صلاحية، ويأخذ المستخدم الملف في المكان الذي يريده.
- **مشاركة مؤقتة:** نسخة في `files/exports/` تُمحى بعد 24 ساعة.

سجّل هذا الفرق في `docs/decisions.md` هكذا: «التصدير على API 24 إلى 28 عبر SAF بدل MediaStore، لأن MediaStore في هذه الإصدارات يتطلب صلاحية تخزين، وصلاحية التخزين ممنوعة في هذا التطبيق».

### 8.4 المشاركة

`app/src/main/AndroidManifest.xml` داخل `<application>`:

```xml
<provider
    android:name="androidx.core.content.FileProvider"
    android:authorities="${applicationId}.fileprovider"
    android:exported="false"
    android:grantUriPermissions="true">
    <meta-data
        android:name="android.support.FILE_PROVIDER_PATHS"
        android:resource="@xml/file_paths" />
</provider>
```

`app/src/main/res/xml/file_paths.xml`:

```xml
<?xml version="1.0" encoding="utf-8"?>
<paths>
    <files-path name="exports" path="exports/" />
    <cache-path name="cache" path="." />
</paths>
```

الكود:

```kotlin
val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
val intent = Intent(Intent.ACTION_SEND).apply {
    type = "application/pdf"
    putExtra(Intent.EXTRA_STREAM, uri)
    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
}
context.startActivity(Intent.createChooser(intent, "مشاركة الملف"))
```

### 8.5 الطباعة

```kotlin
val printManager = context.getSystemService(Context.PRINT_SERVICE) as PrintManager
val attributes = PrintAttributes.Builder()
    .setMediaSize(PrintAttributes.MediaSize.ISO_A4)
    .build()
printManager.print(fileName, PdfPrintAdapter(pdfFile), attributes)
```

`PdfPrintAdapter` يمتد `PrintDocumentAdapter`:
- `onLayout`: يقرأ عدد الصفحات من `PdfRenderer(pageCount)`، ويعيد `PrintDocumentInfo` فيه `CONTENT_TYPE_DOCUMENT` والعدد.
- `onWrite`: يكتب الملف كاملًا إلى `destination` بـ `FileInputStream` و`FileOutputStream`، ويبلغ التقدم `PageRange` و`PageCount` مرة واحدة في الآخر.

إن لم يكن المستند قد صُدّر بعد، يُصدّر مؤقتًا للطباعة في `files/exports/` ثم يُطبع.

### 8.6 شاشتان صغيرتان

- `feature/export/ExportSheet.kt`: المقاس (A4، Letter، مقاس الصورة)، الجودة (عالية، متوسطة، صغيرة)، نطاق الصفحات (الكل، محدد)، اسم الملف، وترقيم الصفحات (اختياري). في الأول يمكن أن تكون شيتًا بسيطًا بخيارين: المقاس والجودة، والباقي في الخطوة 13.
- `feature/export/ResultSheet.kt`: «تم»، وفيه «فتح» (`Intent.ACTION_VIEW` بـ `application/pdf` عبر FileProvider)، و«مشاركة»، ومسار الملف.

### 8.7 التحقق

1. صوّر ثلاث صفحات، واقصصها، وصدّر PDF، وافتحه على الحاسوب: ثلاث صفحات A4، كل صفحة فيها الورقة كاملة، لا ممدودة ولا مقطوعة.
2. زر «مشاركة» يفتح شيت المشاركة الأصلي في أندرويد.
3. زر «طباعة» يخرج ورقة واحدة لكل صفحة.
4. زمن تصدير 20 صفحة بجودة متوسطة: ≤ 8 ثوانٍ على الجهاز المتوسط، و≤ 20 ثانية على القديم.
5. حجم ملف 10 صفحات نص بجودة متوسطة: ≤ 3 ميجا.
6. جرّب التصدير على أندرويد 9 وأندرويد 14. على 9 يجب أن تفتح شاشة اختيار مكان الملف، وعلى 14 يجب أن يجد الملف في `Documents/Selis`.

### 8.8 ما يُبنى على هذه الخطوة

هذا هو المسار الأساسي الذي تحسّنه كل خطوة بعده: الفلاتر تحسّن الصورة التي تدخل، والمكتبة تنظّم المستندات التي تُصدّر، وOCR يضيف نصًا إلى الـ PDF لاحقًا.

---

## 9. الخطوة 7: أوضاع المعالجة وإزالة الظل

**الهدف:** أربعة أوضاع معالجة، معاينة فورية لكل وضع، وإزالة ظل حقيقية بالمعالجة الكلاسيكية.

### 9.1 الملفات

```
core/imaging/src/main/java/com/ziadev/selis/core/imaging/filter/
    FilterEngine.kt       تطبيق الوضع على Bitmap
    ShadowRemover.kt      تقدير الإضاءة والقسمة عليها
    PreviewCache.kt       نسخة 1200 بكسل للمعاينة
```

### 9.2 الأوضاع الأربعة

| الوضع | ما يفعله | متى ينفع |
|---|---|---|
| أصلي | لا تغيير، فقط تصحيح المنظور | صور، رسومات، أوراق ملوّنة |
| ألوان محسّنة | توازن أبيض، وتباين محلي، وإزالة ظل خفيفة | فواتير، إيصالات، أوراق فيها أختام |
| رمادي | تدرج رمادي وتباين محلي | كتب، ورق مصفر، نص باهت |
| أبيض وأسود | عتبة تكيفية وتنظيف نقاط | نص مطبوع، عقود، ملازم |

### 9.3 إزالة الظل

الطريقة (تقدير الإضاءة ثم القسمة عليها):

```kotlin
// 1) صورة رمادية
Imgproc.cvtColor(src, gray, Imgproc.COLOR_RGBA2GRAY)

// 2) تقدير إضاءة الخلفية: closing بمقاس كبير
val k = when (intensity) { LIGHT -> 25; MEDIUM -> 51; STRONG -> 81 }
val kernel = Imgproc.getStructuringElement(Imgproc.MORPH_RECT, Size(k.toDouble(), k.toDouble()))
val background = Mat()
Imgproc.morphologyEx(gray, background, Imgproc.MORPH_CLOSE, kernel)

// 3) القسمة: النص يبقى، والظل الغامق يذهب
val flat = Mat()
Core.divide(gray, background, flat, 255.0)

// 4) إعادة تطبيع
Core.normalize(flat, flat, 0.0, 255.0, Core.NORM_MINMAX)
```

- تعمل تلقائيًا في «ألوان محسّنة» و«رمادي»، واختيارية في «أصلي».
- شريحة «شدة» بثلاث درجات: خفيف، ومتوسط (الافتراضي)، وقوي. الرقم يتحول إلى مقاس الـ kernel ولا يُعرض للمستخدم.
- يستطيع المستخدم إطفاءها، والرجوع يعيد الصورة الأصلية بالضبط، لا نسخة قريبة.

### 9.4 التباين

```kotlin
val clahe = Imgproc.createCLAHE(2.0, Size(8.0, 8.0))
clahe.apply(gray, out)
```

قيمة `clipLimit` الافتراضية 2.0، و`tileGridSize` 8×8. يراها المستخدم كشريحة «تباين أعلى أو أقل» لا كرقم.

### 9.5 الأبيض والأسود

```kotlin
Imgproc.adaptiveThreshold(gray, out, 255.0, Imgproc.ADAPTIVE_THRESH_GAUSSIAN_C,
                          Imgproc.THRESH_BINARY, 31, 10.0)
// تنظيف النقاط: opening صغير
```

`blockSize` يجب أن يكون رقمًا فرديًا، والافتراضي 31. إن كانت الصفحة كبيرة، فارفعه إلى 41.

### 9.6 المعاينة

- تُجرى المعاينة على نسخة 1200 بكسل (طويل الضلع)، حتى تكون فورية: ≤ 150 مللي على المتوسط، و≤ 350 على القديم.
- التطبيق الكامل على الدقة الكاملة عند التأكيد فقط.
- يرى المستخدم فرق قبل وبعد بسحب أفقي (slider فوق الصورة).
- يُحفظ الإعداد كافتراضي للمستند في `pages.filter`، ولا يغيّر الصفحات القديمة.

### 9.7 التحقق

1. كل وضع له معاينة مختلفة واضحة على الصفحة نفسها.
2. صورة فيها ظل قوي (فرق إضاءة ثلاث درجات): النص يصبح مقروءًا، والنص الأسود لا يتحول إلى مناطق سوداء كبيرة.
3. الدرجات الثلاث تعطي نتائج مختلفة.
4. إطفاء إزالة الظل يعيد الصورة الأصلية بالضبط (قارن البكسل).
5. تطبيق وضع على 20 صفحة يتم بلا فشل.

### 9.8 ما يُبنى على هذه الخطوة

الصورة الناتجة هي التي تُحفظ في `processed/`، وهي التي تدخل الـ PDF، وهي التي يقرأها OCR. أي أن تحسين الفلتر يحسّن كل شيء بعده.

---

## 10. الخطوة 8: قناع المسح والترميم

**الهدف:** المستخدم يمسح إصبعًا أو علامة من الصفحة بفرشاة، ويُحفظ المسح كطبقة منفصلة قابلة للتراجع، لا مدموجًا في الصورة.

### 10.1 الملفات

```
core/imaging/src/main/java/com/ziadev/selis/core/imaging/mask/
    MaskLayer.kt          تمثيل القناع وحفظه PNG
    MaskRenderer.kt       رسم ضربات الفرشاة على القناع
    FingerDetector.kt     اقتراح مناطق الإصبع أو الظل الملتصقة بالحواف
feature/scan/src/main/java/com/ziadev/selis/feature/scan/edit/
    EraseScreen.kt        شاشة المسح والترميم
    EraseViewModel.kt     الضربات، التراجع، الحفظ
```

### 10.2 تمثيل القناع

- ملف PNG بمقاس الصورة المعالجة، أبيض يعني امسح، وأسود يعني اترك.
- يُحفظ في `mask/p001.png`، ويُطبَّق **وقت التصدير** فقط.
- بعد إعادة فتح المستند يبقى المسح موجودًا، لأن القناع ملف لا حالة في الذاكرة.
- يُخزن التراجع كقائمة ضربات (نقاط وحجم ونوع)، لا كصور، حتى يكون التراجع رخيصًا.

### 10.3 الفرش

| الفرشاة | السلوك |
|---|---|
| مسح أبيض | ترسم أبيض الصفحة (`#FFFFFF`)، للورق المطبوع |
| ترميم (heal) | تأخذ متوسط لون المنطقة المحيطة (حلقة حول الفرشاة)، للصور الملوّنة والعلامات |
| حجم | ثلاث درجات: صغير 12، ومتوسط 28، وكبير 48 (بالبكسل على الصورة، لا على الشاشة) |

- تكبير عند السحب، وتراجع خطوة بخطوة، و«مسح الكل».
- يعمل المسح على الصفحة الواحدة. إن طلبه المستخدم على كل الصفحات، يظهر تأكيد قبل التنفيذ.

### 10.4 الاقتراح التلقائي

`FingerDetector`: يبحث عن مناطق غامقة كبيرة (أكثر من 2% من مساحة الصورة) وملتصقة بحواف الصفحة. إن وجدها، يرسم علامة خفيفة على المنطقة ويقترح مسحها كجزء من المعالجة. يستطيع المستخدم إلغاء الاقتراح من شاشة التعديل.

### 10.5 التطبيق عند التصدير

```kotlin
// لكل بكسل: إن كان القناع أبيض، فاكتب اللون الأبيض أو اللون المعالج بالترميم
// التنفيذ على نسخة واحدة من الصورة، لا نسختين
```

قاعدة: لا يُحرق القناع على `processed/` أبدًا. الأصل والمعالَج يبقيان كما هما، ويُطبَّق القناع في اللحظة التي تُنتج فيها صفحة الـ PDF.

### 10.6 التحقق

1. صورة فيها إصبع على الحافة: بعد المسح تكون الصفحة نظيفة وبلا بقعة غامقة.
2. التراجع يعيد خطوة بخطوة لآخر 20 ضربة على الأقل.
3. أغلق المستند وافتحه: المسح ما زال موجودًا.
4. «مسح على كل الصفحات» يسأل تأكيدًا قبل التنفيذ.
5. `mask/p001.png` موجود على القرص ومقاسه نفس مقاس `processed/p001.jpg`.

### 10.7 ما يُبنى على هذه الخطوة

التعليقات في الخطوة 14 تستخدم فكرة الطبقة المنفصلة نفسها، والتصدير في الخطوة 13 يطبّق القناع قبل رسم الصفحة.

---

## 11. الخطوة 9: التصوير المتعدد ومراجعة الجلسة

**الهدف:** المستخدم يصوّر 30 صفحة في جلسة واحدة، ويراها، ويمسح واحدة، ويعيد الترتيب، ويُحفظ كل شيء إن أُغلق التطبيق.

### 11.1 الملفات

```
feature/scan/src/main/java/com/ziadev/selis/feature/scan/session/
    ScanSession.kt            حالة الجلسة
    SessionReviewScreen.kt    شاشة المراجعة
    SessionViewModel.kt       الإضافة، الحذف، الترتيب
core/data/src/main/java/com/ziadev/selis/core/data/session/
    SessionStore.kt           الجلسة النشطة في DataStore
```

### 11.2 سلوك الجلسة

1. أول صورة تنشئ مستند مسودة في Room (اسم افتراضي بالتاريخ والوقت)، ويحفظ `SessionStore` قيمة `activeSessionDocumentId` في DataStore.
2. بعد كل صورة يعود المستخدم إلى الكاميرا مباشرة، وشريط المصغّرات فيه عدد الصفحات. العدد **بلا حد**، ولا يوجد أي عدّاد «باقي كذا صفحة».
3. تظهر المصغّرات في ≤ ثانية بمعالجة مبدئية سريعة (نسخة 400 بكسل)، والمعالجة الكاملة تحدث في الخلفية.
4. زر «خلاص» ينقل إلى شاشة المراجعة، التي فيها كل الصفحات مع حالتها: جاهزة، أو قيد المعالجة، أو فاشلة.
5. الصفحة الفاشلة تظهر بإطار خطأ وزر «إعادة التصوير»، ولا تضيع أي صفحة.
6. حذف صفحة بالسحب إلى أعلى، مع تراجع 5 ثوانٍ (snackbar فيه «تراجع»).
7. إن أُغلق التطبيق أو خرج المستخدم، تُحفظ الجلسة تلقائيًا، ويعود إليها عند الفتح (`activeSessionDocumentId` مع صفوف `pages`).

### 11.3 حدود التنفيذ

- **عمليتا معالجة في الوقت نفسه كحد أقصى**، والباقي في طابور. الجهاز القديم لا يختنق.
- لا تُحمَّل الصورة الكاملة في الذاكرة أكثر من مرة: يُحسب `BitmapFactory.Options.inSampleSize` من `inJustDecodeBounds` أولًا.
- كل خطوة تعيد نتيجة أو خطأً مكتوبًا. يُمنع `try/catch` صامت.
- إن فشلت خطوة، تبقى الصفحة بحالة «فشل» بنص مفهوم، ويبقى الأصل الخام موجودًا.

### 11.4 شاشة المراجعة

- شبكة مصغّرات، كل واحدة برقم صغير، وحالتها بلون مختلف: جاهزة (بلا علامة)، وقيد المعالجة (شريط مموّج صغير)، وفاشلة (إطار `error` وأيقونة).
- شريط سفلي فيه: «حفظ المستند» (أساسي)، و«إضافة صفحة» (ثانوي).
- إعادة الترتيب بالسحب مع حركة سلسة، ويُحفظ الترتيب فورًا في `pages.index`.

### 11.5 التحقق

1. جلسة 30 صفحة متتابعة تكتمل بلا تجمّد ولا بطء ملحوظ.
2. أغلق التطبيق في منتصف الجلسة وافتحه: الصفحات موجودة والجلسة عادت.
3. احذف صفحة بالسحب ثم اضغط «تراجع»: تعود الصفحة إلى مكانها.
4. صفحة فاشلة واحدة تظهر بحالة خطأ واضحة، ولا تختفي.
5. `adb shell dumpsys meminfo com.ziadev.selis` بعد 30 صفحة: لا OOM، والذاكرة تحت 350 ميجا.

### 11.6 ما يُبنى على هذه الخطوة

«حفظ المستند» يحوّل المسودة إلى مستند عادي في المكتبة، والمكتبة هي الخطوة التالية.

---
## 12. الخطوة 10: المكتبة، المستندات، المجلدات، السلة، البحث

**الهدف:** الشاشة الرئيسية أصبحت مكتبة حقيقية: شبكة مستندات، ومجلدات، وسلة 30 يومًا، وبحث بالاسم، وتحديد متعدد، وشاشة مستند فيها ترتيب وتدوير وحذف.

### 12.1 الموديول

`include(":feature:library")`، و`implementation(project(":feature:library"))` في `app`.

التبعيات: `:core:design`، و`:core:model`، و`:core:data`، وcompose، و`coil.compose`، و`navigation.compose`.

### 12.2 الملفات

```
feature/library/src/main/java/com/ziadev/selis/feature/library/
    home/HomeScreen.kt            شبكة المستندات، البحث، زر تصوير عائم
    home/HomeViewModel.kt
    folder/FolderScreen.kt
    document/DocumentScreen.kt    شبكة الصفحات، ترتيب، تدوير، حذف
    document/DocumentViewModel.kt
    trash/TrashScreen.kt
    search/SearchScreen.kt        بحث بالاسم، ثم بحث في النص في الخطوة 11
    component/DocumentCard.kt
    component/MultiSelectBar.kt
```

### 12.3 الشاشة الرئيسية

1. شبكة كروت (الافتراضي): مصغّر الصفحة الأولى، والاسم، وعدد الصفحات، والتاريخ.
2. زر تصوير عائم (`FloatingActionButton`) أسفل يمين، يوصل بالكاميرا.
3. خانة بحث في الأعلى، تفلتر أسماء المستندات والمجلدات أثناء الكتابة بـ debounce 250 مللي.
4. مجلدات نظامية غير قابلة للحذف: «الكل»، و«الأخير»، و«غير مصنّف».
5. وضع تحديد متعدد: نقرة مطوّلة تبدأ التحديد، وشريط سفلي فيه: نقل، وتصدير، وحذف، ودمج.
6. الحالات السبع لكل شاشة قائمة: Idle، وLoading، وEmpty، وProcessing، وPaused، وFailed، وDone. لكل حالة شكل مختلف، ويُمنع أن تتشابه حالتان.

### 12.4 الاسم الافتراضي

`مستند 28 ديسمبر 2026، 11:40 م`، يتكوّن من التاريخ والوقت بتوقيت الجهاز، وقابل للتغيير فورًا بلا حوار: نقرة على الاسم تعني تحريرًا في المكان.

### 12.5 المجلدات

- إنشاء، وإعادة تسمية، وحذف.
- حذف مجلد فيه محتويات يطلب تأكيدًا مكتوبًا فيه العدد: «فيه 3 مستندات، ستُنقل إلى غير مصنّف. هل تكمل؟».
- نقل مستند أو عدة مستندات إلى مجلد من شريط التحديد.

### 12.6 السلة

1. الحذف يذهب إلى سلة 30 يومًا: `isDeleted = true` و`deletedAt = now`.
2. السلة فيها «استرجاع» و«حذف نهائي»، والتفريغ التلقائي يتم عند فتح التطبيق: `purgeDeletedBefore(now - 30 يومًا)`.
3. كل عملية تغيّر البيانات (نقل، حذف، إعادة تسمية) لها snackbar فيه «تراجع».
4. الحذف النهائي يمحو الملفات من القرص فعلًا، لا الصف فقط: `FileStore.deleteDocumentFiles(id)`.

### 12.7 شاشة المستند

1. شبكة صفحات بالترتيب، مع رقم صغير على كل واحدة.
2. إعادة الترتيب بالسحب، ويُحفظ الترتيب فورًا في `pages.index`.
3. تدوير 90 درجة يمينًا أو يسارًا من قائمة الصفحة أو من شريط التعديل السريع.
4. حذف صفحة بمحوّلها، مع تراجع 5 ثوانٍ.
5. إضافة صفحة: تصوير جديد أو استيراد، وتُضاف في المكان الذي يقف عنده المستخدم، لا في آخر المستند دائمًا.
6. تكرار صفحة (duplicate)، وهو مفيد في النماذج.
7. إعادة تسمية من العنوان مباشرة.

### 12.8 التحقق

1. أنشئ 20 مستندًا و5 مجلدات، وانقل بينها، وتأكد أن كل شيء ظاهر في مكانه.
2. احذف مجلدًا فيه 3 مستندات: يجب أن يطلب تأكيدًا ويوضح العدد، وتنتقل المستندات إلى «غير مصنّف».
3. احذف مستندًا، واسترجعه من السلة، وتأكد أنه عاد إلى مكانه الأصلي.
4. أغلق التطبيق وافتحه: لا مستند ضائع.
5. أعد ترتيب 20 صفحة بالسحب، ثم أغلق وافتح: الترتيب محفوظ.
6. البحث بالاسم يعيد نتائج أثناء الكتابة في أقل من 300 مللي لمكتبة فيها 500 صفحة.

### 12.9 ما يُبنى على هذه الخطوة

كل شاشة بعد ذلك تُفتح من هنا: تعديل الصفحة، وOCR، والتصدير، والإعدادات.

---

## 13. الخطوة 11: OCR عربي وفهرس البحث

**الهدف:** صفحة عربية مطبوعة تعطي نصًا بدقة 92% أو أكثر، ويُخزن النص ويدخل فهرس بحث عربي يتفهم اختلاف الألف والياء.

### 13.1 الموديول

`include(":core:ocr")`، و`implementation(project(":core:ocr"))` في `app` و`:feature:library`.

`core/ocr/build.gradle.kts`:

```kotlin
dependencies {
    implementation(project(":core:model"))
    implementation(project(":core:data"))
    api(libs.tesseract4android)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.androidx.core.ktx)
}
```

### 13.2 ملفات اللغة

- `ara.traineddata` و`eng.traineddata` يوضعان في `app/src/main/assets/tessdata/`. الروابط والأسماء في القسم 21.2.
- عند أول تشغيل: يُنسخان من assets إلى `filesDir/tessdata/` مرة واحدة، مع علامة إصدار في DataStore حتى لا يتكرر النسخ.
- يقرأ Tesseract من `<dir>/tessdata/<lang>.traineddata`، ويجب أن يكون اسم المجلد `tessdata` بالحرف.

### 13.3 الواجهة القابلة للتبديل

```kotlin
interface OcrEngine {
    val id: String
    suspend fun recognize(bitmap: Bitmap, lang: OcrLang): OcrResult
}

data class OcrResult(val text: String, val confidence: Int, val blocks: List<OcrBlock>)
data class OcrBlock(val text: String, val left: Int, val top: Int, val right: Int, val bottom: Int, val confidence: Int)
enum class OcrLang { ARABIC, ENGLISH, ARABIC_ENGLISH }
```

الشاشات لا تعرف من يعمل. إن احتجنا محركًا آخر لاحقًا (`OnnxEngine` لـ PaddleOCR)، فيُضاف داخل الواجهة نفسها بلا أي تغيير في الشاشات.

### 13.4 `TesseractEngine.kt`

```kotlin
class TesseractEngine(private val context: Context) : OcrEngine {
    override val id = "tesseract-4.9.0"

    override suspend fun recognize(bitmap: Bitmap, lang: OcrLang): OcrResult = withContext(Dispatchers.Default) {
        val api = TessBaseAPI()
        try {
            val dataDir = context.filesDir.absolutePath   // المجلد الأب لمجلد tessdata
            val code = when (lang) {
                OcrLang.ARABIC -> "ara"
                OcrLang.ENGLISH -> "eng"
                OcrLang.ARABIC_ENGLISH -> "ara+eng"
            }
            check(api.init(dataDir, code)) { "OCR_INIT_FAILED" }
            api.pageSegMode = TessBaseAPI.PageSegMode.PSM_AUTO
            api.setImage(bitmap)
            val text = api.getUTF8Text() ?: ""
            val confidence = api.meanConfidence()
            OcrResult(text, confidence, emptyList())
        } finally {
            api.end()
        }
    }
}
```

قواعد:

1. `init` يأخذ **المجلد الأب** لمجلد `tessdata`، لا مجلد `tessdata` نفسه. هذا أكثر خطأ يتكرر.
2. نسخة واحدة من `TessBaseAPI` في المرة، وتُغلق بـ `end()` في `finally`. بدون ذلك يسرب التطبيق ذاكرة أصلية وينهار بعد خمس صفحات.
3. الصورة التي تدخل OCR: طويل ضلع 2000 بكسل. الأصغر تقل دقته، والأكبر يرهق الجهاز بلا فائدة.
4. الزمن المستهدف: ≤ 3 ثوانٍ لصفحة A4 على الجهاز المتوسط، و≤ 8 على القديم.
5. كل شيء على `Dispatchers.Default`. يُمنع أي نداء OCR على الخيط الرئيسي.

### 13.5 التطبيع العربي

قبل الفهرسة وقبل البحث، يُطبَّع النص بالدالة نفسها. هذا أهم جزء في البحث العربي، وإن نُفّذ ناقصًا عاد البحث بصفر نتيجة.

```kotlin
fun normalizeArabic(input: String): String {
    val sb = StringBuilder(input.length)
    for (ch in input) {
        val mapped = when (ch) {
            'أ', 'إ', 'آ', 'ٱ' -> 'ا'
            'ى' -> 'ي'
            'ة' -> 'ه'
            'ؤ' -> 'و'
            'ئ' -> 'ي'
            'ک' -> 'ك'
            'ی' -> 'ي'
            else -> ch
        }
        // إزالة التشكيل (U+064B..U+0652) والتطويل (U+0640)
        if (mapped.code in 0x064B..0x0652 || mapped.code == 0x0640) continue
        if (mapped.isWhitespace()) {
            if (sb.isEmpty() || sb.last() == ' ') continue
            sb.append(' ')
        } else {
            sb.append(mapped)
        }
    }
    return sb.toString().trim()
}
```

القواعد: توحيد الألف (أ إ آ ٱ إلى ا)، والياء (ى إلى ي)، والتاء المربوطة (ة إلى ه)، وإزالة التشكيل والتطويل، وتوحيد المسافات. يتم التطبيع **مرة عند الحفظ** في العمود `normalized`، ومرة على كلمة البحث قبل الاستعلام.

### 13.6 التشغيل والحفظ

1. يعمل OCR تلقائيًا بعد انتهاء معالجة الصفحة، في الخلفية، للمستندات حتى 20 صفحة. الأكبر يبدأ حين يكون الجهاز غير مشغول (قيد الشحن أو الشاشة مقفولة، اختياريًا).
2. يستطيع المستخدم تشغيله يدويًا من شاشة الصفحة («استخرج النص»)، ويرى نص المرحلة، بلا نسبة داخل المؤشر.
3. يُحفظ النص في مكانين: `ocr/p001.txt` على القرص، وصف في `page_text` بالقاعدة (النص الأصلي و`normalized`).
4. يُحدَّث `pages.ocr_status`: `RUNNING` ثم `DONE` أو `FAILED`.
5. إن فشل OCR، يُكتب السبب بلغة مفهومة: «الصفحة مقلوبة أو الإضاءة ضعيفة»، مع زر إعادة المحاولة. يُمنع أي رسالة تقنية.

### 13.7 شيت OCR

1. النص كاملًا، قابلًا للتحديد والنسخ، مع «نسخ الكل» و«مشاركة كنص».
2. العربي: محاذاة يمين واتجاه RTL. والإنجليزي: يسار وLTR. والمختلط: كل سطر باتجاهه الغالب.
3. يستطيع المستخدم تعديل النص يدويًا، ويدخل التعديل في البحث والتصدير، ولا يعود إلى الصورة.
4. خيار «امنع فهرسة OCR لهذا المستند»: يختفي المستند من نتائج النص، وتصبح حالته `DISABLED`.

### 13.8 البحث في النص

- من شاشة البحث: نتائج تعيد المستند والصفحة ومقتطفًا فيه الكلمة مظللة.
- يفهم البحث كلمتين أو أكثر (`MATCH` مع `AND`)، وترتيب النتائج بالأحدث.
- إن لم توجد نتائج: حالة «لا توجد نتائج» مع اقتراح «ابحث في أسماء المستندات فقط».
- الأداء: ≤ 300 مللي لمكتبة فيها 500 صفحة.

### 13.9 بوابة الدقة (قرار مكتوب)

- المجموعة المرجعية: 50 صفحة عربية (20 مطبوعًا نظيفًا، و20 صورة هاتف عادية، و10 صور صعبة بإضاءة سيئة).
- القياس: معدل الحروف الصحيحة بعد التطبيع العربي.
- الهدف: 92% أو أكثر على المطبوع النظيف، و80% أو أكثر على صورة الهاتف العادية.
- إن أعطى Tesseract أقل من ذلك: الانتقال إلى محرك PaddleOCR (PP-OCR) على ONNX Runtime قبل إصدار 1.0 لا بعده. يُكتب القرار في `docs/ocr-decision.md` بالتاريخ والأرقام.
- المحرك الجديد يدخل داخل `OcrEngine`، ولا تتغير الشاشات.

### 13.10 التحقق

1. صوّر صفحة عربية مطبوعة، وشغّل OCR، وقارن النص بالورقة: 92% أو أكثر.
2. ابحث عن كلمة مكتوبة بألف ممدودة، ثم بألف مقصورة: النتيجة نفسها.
3. البحث يعيد الصفحة الصحيحة في 10 حالات من 10.
4. أغلق التطبيق وافتحه: النص ما زال موجودًا.
5. يظهر النص RTL صحيحًا مع أرقام إنجليزية وسط العربي.
6. جرّب على أندرويد 7 وأندرويد 14: النسخ يعمل في الاثنين.

### 13.11 ما يُبنى على هذه الخطوة

فهرس النص يدخل البحث، وتصدير النص (docx وxlsx) يستخدم النص المخزّن نفسه، والـ PDF القابل للبحث في 1.1 يستخدم صناديق الكلمات.

---

## 14. الخطوة 12: تصدير النص، txt وdocx وxlsx

**الهدف:** المستخدم يصدّر نص الصفحة كملف Word أو Excel، وتُفتح الملفات في Word وExcel بلا تحذير.

### 14.1 الملفات

```
core/pdf/src/main/java/com/ziadev/selis/core/pdf/office/
    DocxWriter.kt
    XlsxWriter.kt
    ZipWriter.kt          أدوات ZIP مشتركة
```

المكتبة الوحيدة المستخدمة: `java.util.zip.ZipOutputStream` من المنصة. يُمنع أي مكتبة Word أو Excel خارجية.

### 14.2 `DocxWriter.kt`

ملف `.docx` هو ZIP فيه أربعة ملفات على الأقل:

| المسار داخل الـ ZIP | المحتوى |
|---|---|
| `[Content_Types].xml` | تعريف أنواع المحتوى |
| `_rels/.rels` | ربط الملف الرئيسي |
| `word/document.xml` | النص نفسه |
| `word/_rels/document.xml.rels` | علاقات فارغة |

`[Content_Types].xml`:

```xml
<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types">
  <Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/>
  <Default Extension="xml" ContentType="application/xml"/>
  <Override PartName="/word/document.xml" ContentType="application/vnd.openxmlformats-officedocument.wordprocessingml.document.main+xml"/>
</Types>
```

`_rels/.rels`:

```xml
<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="word/document.xml"/>
</Relationships>
```

`word/document.xml` لفقرات عربية من اليمين إلى اليسار:

```xml
<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<w:document xmlns:w="http://schemas.openxmlformats.org/wordprocessingml/2006/main">
  <w:body>
    <w:p>
      <w:pPr><w:bidi/></w:pPr>
      <w:r>
        <w:rPr><w:rtl/></w:rPr>
        <w:t xml:space="preserve">النص هنا</w:t>
      </w:r>
    </w:p>
  </w:body>
</w:document>
```

قواعد:

1. `<w:bidi/>` في خصائص الفقرة تجعل اتجاه الفقرة من اليمين إلى اليسار.
2. `<w:rtl/>` في خصائص التشغيل تجعل اتجاه النص نفسه RTL.
3. أي نص يُكتب يجب أن يُهرَّب منه `&` و`<` و`>`.
4. كل سطر من النص المستخرج فقرة (`<w:p>`).
5. لا تنسيق من الصفحة الأصلية (خطوط، أحجام، صور). الملف نص فقط، وهذا التنبيه مكتوب للمستخدم قبل التصدير.

### 14.3 `XlsxWriter.kt`

ملف `.xlsx` هو ZIP فيه:

| المسار | المحتوى |
|---|---|
| `[Content_Types].xml` | أنواع المحتوى |
| `_rels/.rels` | ربط `xl/workbook.xml` |
| `xl/workbook.xml` | تعريف الشيت |
| `xl/_rels/workbook.xml.rels` | ربط الشيت |
| `xl/worksheets/sheet1.xml` | الصفوف |

`xl/worksheets/sheet1.xml` بخلايا نصية مضمّنة (بلا جدول نصوص منفصل):

```xml
<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<worksheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main">
  <sheetData>
    <row r="1">
      <c r="A1" t="inlineStr"><is><t>العمود الأول</t></is></c>
      <c r="B1" t="inlineStr"><is><t>العمود الثاني</t></is></c>
    </row>
  </sheetData>
</worksheet>
```

قواعد:

1. صف لكل سطر من النص.
2. خلية لكل جزء مفصول بمسافة مزدوجة (`"  "`) في السطر. هذا تقدير تقريبي، والتنبيه للمستخدم: «الجداول المعقدة غير مضمونة».
3. `t="inlineStr"` أسهل وأخف من `sharedStrings`، وExcel يفتحه عاديًا.
4. أسماء الأعمدة `A`, `B`, ... `Z`, `AA`, `AB`، والدالة التي تحوّل رقم العمود إلى حرفه يجب أن تكون موجودة ومختبرة عند 26 و27.

### 14.4 التحقق

1. صدّر `.txt` وافتحه: النص كامل، عربي، بلا رموز غريبة.
2. صدّر `.docx` وافتحه في Word: بلا تحذير «الملف تالف»، والنص من اليمين إلى اليسار.
3. صدّر `.xlsx` وافتحه في Excel: صفوف صحيحة، والنص العربي في مكانه.
4. ملف 50 صفحة: ينتهي التصدير في أقل من 5 ثوانٍ.
5. إن كانت الصفحة نصًا إنجليزيًا فقط، يُفتح الملف LTR عاديًا.

---

## 15. الخطوة 13: أدوات PDF، دمج، تقسيم، ضغط، حماية، استيراد

**الهدف:** كل أدوات PDF المطلوبة موجودة أوفلاين: دمج، وتقسيم، وضغط، وكلمة سر، وترقيم، واستيراد PDF موجود.

### 15.1 تفعيل PDFBox

في `SelisApp.onCreate()` **قبل** أي استخدام:

```kotlin
PDFBoxResourceLoader.init(applicationContext)
```

بدون هذا السطر، يرمي أول استدعاء لـ `PDDocument` خطأ `ExceptionInInitializerError` أو يفشل في تحميل الخطوط.

### 15.2 الملفات

```
core/pdf/src/main/java/com/ziadev/selis/core/pdf/
    merge/PdfMerger.kt
    split/PdfSplitter.kt
    compress/PdfCompressor.kt
    protect/PdfProtector.kt
    render/PdfPageRenderer.kt
    import/PdfImporter.kt
```

### 15.3 الدمج

```kotlin
PDFMergerUtility().apply {
    files.forEach { addSource(it) }
    destinationFileName = outFile.absolutePath
    mergeDocuments(MemoryUsageSetting.setupTempFileOnly())
}
```

- الترتيب هو ترتيب اختيار المستخدم.
- الناتج مستند جديد، والأصل لا يتعدل.

### 15.4 التقسيم

```kotlin
val doc = PDDocument.load(sourceFile, MemoryUsageSetting.setupTempFileOnly())
val splitter = Splitter().apply {
    startPage = 1
    endPage = 5
}
val parts: List<PDDocument> = splitter.split(doc)
parts.forEachIndexed { i, part -> part.save(File(dir, "part_${i + 1}.pdf")); part.close() }
doc.close()
```

كل ناتج يُحفظ كمستند جديد في المكتبة.

### 15.5 الضغط

لا يوجد ضغط سحري: نعيد ترميز الصور بجودة أقل ونصغّر الدقة، ثم نعيد بناء الـ PDF.

1. اقرأ كل صفحة كصورة (`PdfPageRenderer`).
2. أعد ترميزها JPEG بجودة 70 ثم 55، وصغّر أقصى عرض إلى 1600 ثم 1200.
3. أعد بناء الملف بـ `PdfWriter` (نفس الخطوة 8).
4. اعرض الحجم قبل وبعد، وإن لم ينزل الحجم 40% على الأقل، فجرّب درجة أقل واعرض النتيجة للمستخدم.
5. الضغط ينتج نسخة جديدة دائمًا. الأصل لا يُلمس.

**تحذير يجب أن يظهر للمستخدم:** الضغط يحوّل الصفحات إلى صور، فالنص داخل PDF مستورد يتحول صورة ولا يمكن البحث فيه. هذا مقبول لأن كل صفحات التطبيق صور أصلًا، لكن ملف PDF مستوردًا فيه نص سيتغير.

### 15.6 الحماية بكلمة سر

```kotlin
val policy = StandardProtectionPolicy(ownerPassword, userPassword, AccessPermission()).apply {
    encryptionKeyLength = 256
    permissions.canPrint = true
    permissions.canExtractContent = false
}
doc.protect(policy)
doc.save(outFile)
```

قواعد:

1. تُكتب كلمة السر في الشيت، ولا تُخزن في التطبيق ولا في السجلات.
2. التحذير مكتوب قبل التنفيذ: «إن نسيتها فلا استرجاع».
3. الملف المحمي يفتح بكلمة السر ويُرفض بدونها، ويُجرَّب على قارئين مختلفين.

### 15.7 استيراد PDF موجود

```kotlin
val doc = PDDocument.load(file, MemoryUsageSetting.setupTempFileOnly())
val renderer = PDFRenderer(doc)
for (i in 0 until renderer.numberOfPages) {
    val bitmap = renderer.renderImageWithDPI(i, 150f)
    // احفظه كصفحة في المستند الجديد
}
```

- تُرسم الصفحات كصور بجودة 150 DPI، وتدخل شاشة القص مثل أي صورة.
- **تنبيه للمستخدم:** النص الأصلي في الـ PDF لا يتحول. إن احتجت نصًا، فشغّل OCR بعد الاستيراد.
- ملف تالف أو مشفر: رسالة مفهومة، ولا يدخل قائمة الصفحات.

### 15.8 الترقيم

- عند التصدير: رقم في وسط أسفل الصفحة، بخط من التطبيق (`Typeface.SANS_SERIF` أو خط عربي إن كانت الأرقام عربية).
- خيار «ابدأ من رقم»، وخيار «أرقام عربية أو لاتينية».
- المسافة من أسفل الصفحة 24 نقطة، والحجم 11.

### 15.9 شيت التصدير الكامل

أصبح الشيت فيه: المقاس (A4، Letter، مقاس الصورة)، والجودة (عالية، متوسطة، صغيرة)، ونطاق الصفحات (الكل، محدد)، واسم الملف، وترقيم الصفحات، و«حماية بكلمة سر» كخيار إضافي.

### 15.10 التحقق

1. دمج مستندين بترتيب معين: الملف الناتج بالترتيب نفسه، وعدد الصفحات مجموع الاثنين.
2. تقسيم مستند من 10 صفحات إلى نطاقين: كل ناتج فيه صفحاته الصحيحة.
3. ضغط 20 صفحة: نزل الحجم 40% على الأقل، والنص ما زال مقروءًا.
4. PDF محمي: يفتح بكلمة السر، ويُرفض بدونها، في قارئين مختلفين.
5. استيراد PDF من 5 صفحات: خمس صفحات قابلة للمعالجة.
6. ملف غير مدعوم (`.doc` مثلًا): رسالة مفهومة، ولا يدخل القائمة.
7. الترقيم يبدأ من الرقم المختار ويظهر في مكانه.

### 15.11 ما يُبنى على هذه الخطوة

كل أدوات الـ PDF أصبحت جاهزة. الناقص هو الطبقة التي تُرسم فوق الصفحة (التعليقات والتوقيع)، وهي الخطوة التالية.

---

## 16. الخطوة 14: التعليقات والتوقيع

**الهدف:** المستخدم يضيف نصًا ورسمًا وتوقيعًا على الصفحة، وتبقى الطبقة قابلة للتعديل بعد إعادة الفتح، وتُحرق على الـ PDF وقت التصدير فقط.

### 16.1 الملفات

```
core/model/src/main/java/com/ziadev/selis/core/model/Annotation.kt
feature/scan/src/main/java/com/ziadev/selis/feature/scan/edit/
    AnnotationLayer.kt        رسم الطبقة فوق الصورة
    TextAnnotationEditor.kt
    DrawTool.kt
    SignatureTool.kt
core/pdf/src/main/java/com/ziadev/selis/core/pdf/burn/AnnotationBurner.kt
```

### 16.2 نموذج البيانات

الإحداثيات **نسبية من 0 إلى 1**، حتى يبقى التعليق في مكانه مهما تغير مقاس الصفحة.

```kotlin
@Serializable
sealed class Annotation {
    abstract val id: String
    abstract val x: Float          // 0..1 من عرض الصفحة
    abstract val y: Float          // 0..1 من ارتفاع الصفحة
}

@Serializable
data class TextAnnotation(
    override val id: String,
    override val x: Float,
    override val y: Float,
    val text: String,
    val sizeSp: Float,
    val colorRole: String          // "primary" أو "error" أو "onSurface"
) : Annotation()

@Serializable
data class DrawAnnotation(
    override val id: String,
    override val x: Float,
    override val y: Float,
    val points: List<Float>,       // أزواج x,y نسبية
    val strokeWidth: Float,
    val colorRole: String
) : Annotation()

@Serializable
data class SignatureAnnotation(
    override val id: String,
    override val x: Float,
    override val y: Float,
    val width: Float,              // نسبة من عرض الصفحة
    val path: String               // مسار PNG شفاف
) : Annotation()
```

تُخزن كل التعليقات في `page.json` بصيغة JSON عبر `kotlinx.serialization`. الطبقة منفصلة عن الصورة، ولا تُحرق إلا عند التصدير.

### 16.3 التوقيع

1. يرسم المستخدم توقيعه مرة على `Canvas`، ويُحفظ PNG شفاف في `files/signatures/<id>.png`.
2. بعد ذلك يستخدمه بضغطة واحدة، وعدد التوقيعات المحفوظة بلا حد.
3. يوضع التوقيع كصورة فوق الصفحة، ويتحرك بالسحب، ويتكبر بإصبعين.
4. جدول `signatures` في Room يحفظ المسار والتاريخ.

### 16.4 الحرق عند التصدير

`AnnotationBurner` يرسم التعليقات على `Canvas` الخاص بـ `PdfDocument.Page` بعد رسم الصورة وقبل `finishPage`:

```kotlin
fun burn(canvas: Canvas, annotations: List<Annotation>, pageW: Int, pageH: Int, density: Float) {
    annotations.forEach { a ->
        when (a) {
            is TextAnnotation -> {
                val paint = Paint().apply {
                    textSize = a.sizeSp * density
                    color = resolveColor(a.colorRole)
                    isAntiAlias = true
                }
                canvas.drawText(a.text, a.x * pageW, a.y * pageH, paint)
            }
            is DrawAnnotation -> {
                val paint = Paint().apply {
                    style = Paint.Style.STROKE
                    strokeWidth = a.strokeWidth
                    strokeCap = Paint.Cap.ROUND
                    color = resolveColor(a.colorRole)
                    isAntiAlias = true
                }
                val path = Path()
                // نقاط نسبية إلى مسار
                canvas.drawPath(path, paint)
            }
            is SignatureAnnotation -> {
                val bmp = BitmapFactory.decodeFile(a.path)
                val w = a.width * pageW
                val h = w * bmp.height / bmp.width.toFloat()
                canvas.drawBitmap(bmp, null, RectF(a.x * pageW, a.y * pageH, a.x * pageW + w, a.y * pageH + h), null)
            }
        }
    }
}
```

### 16.5 التحقق

1. أضف 5 تعليقات نصية و3 رسومات على صفحة، ثم صدّر PDF: كلها في المكان نفسه.
2. افتح المستند مرة أخرى: التعليقات ما زالت قابلة للتعديل (غير محروقة).
3. التوقيع المحفوظ يُستخدم على 5 مستندات مختلفة.
4. يبقى التعليق في مكانه إن صُدّرت الصفحة بمقاس مختلف (A4 وLetter).
5. تعليق عند الحافة اليمنى في واجهة RTL: مكانه صحيح في الملف الناتج.

### 16.6 ما يُبنى على هذه الخطوة

هذه الطبقة آخر ما يُرسم قبل الـ PDF، أي أن التصدير الكامل أصبح جاهزًا. الباقي إعدادات وتجهيز إصدار.

---
## 17. الخطوة 15: الإعدادات وشاشة «عن التطبيق»

**الهدف:** كل إعداد يُحفظ في DataStore، وشاشة «عن التطبيق» تقرأ التراخيص من داخل الـ APK بلا إنترنت.

### 17.1 الموديول

`include(":feature:settings")` و`implementation(project(":feature:settings"))` في `app`.

التبعيات: `:core:design`، و`:core:data`، وcompose، و`datastore.preferences`.

### 17.2 الملفات

```
core/data/src/main/java/com/ziadev/selis/core/data/settings/SettingsRepository.kt
feature/settings/src/main/java/com/ziadev/selis/feature/settings/
    SettingsRootScreen.kt
    StorageScreen.kt
    QualityScreen.kt
    OcrSettingsScreen.kt
    AppearanceScreen.kt
    AboutScreen.kt
    SettingsViewModel.kt
```

### 17.3 `SettingsRepository.kt`

مفاتيح DataStore، وكلها في ملف واحد:

```kotlin
class SettingsRepository(private val context: Context) {
    private val Context.dataStore by preferencesDataStore("settings")

    object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")              // LIGHT / DARK / SYSTEM
        val DEFAULT_FILTER = stringPreferencesKey("default_filter")       // BLACK_WHITE ...
        val DEFAULT_QUALITY = intPreferencesKey("default_quality")        // 90 / 75 / 55
        val DEFAULT_PAGE_SIZE = stringPreferencesKey("default_page_size") // A4 / LETTER / IMAGE
        val OCR_LANG = stringPreferencesKey("ocr_lang")                   // ara / eng / ara+eng
        val AUTO_INDEX_OCR = booleanPreferencesKey("auto_index_ocr")      // true
        val START_NUMBER = intPreferencesKey("start_number")              // 1
        val ARABIC_NUMERALS = booleanPreferencesKey("arabic_numerals")    // false
        val HIDE_RECENTS_THUMB = booleanPreferencesKey("hide_recents")    // false
        val AUTO_EXPORT_URI = stringPreferencesKey("auto_export_uri")     // SAF tree uri
        val TESSDATA_VERSION = intPreferencesKey("tessdata_version")      // لنسخ ملفات OCR مرة واحدة
    }

    val themeMode: Flow<ThemeMode>
    val defaultFilter: Flow<FilterMode>
    // ... باقي المفاتيح بالشكل نفسه

    suspend fun setThemeMode(mode: ThemeMode)
    suspend fun setDefaultFilter(mode: FilterMode)
    // ... وهكذا
}
```

قاعدة: أي إعداد تقرأه أكثر من شاشة يعيش هنا. يُمنع `SharedPreferences` في المشروع، ويُمنع تخزين إعداد في `AppContainer` بلا حفظ.

### 17.4 الشاشات الست

| الشاشة | محتواها |
|---|---|
| جذر الإعدادات | قائمة أقسام: التخزين، والجودة والفلتر، وOCR، والمظهر، وعن التطبيق |
| التخزين | مكان الحفظ، وحجم الاستخدام، وتفريغ الملفات المؤقتة، والمساحة المتاحة |
| الجودة والفلتر | الوضع الافتراضي (أصلي، ألوان محسّنة، رمادي، أبيض وأسود)، والجودة الافتراضية، ومقاس الصفحة الافتراضي |
| OCR | اللغة، والفهرسة التلقائية، ومنع الفهرسة لمستند |
| المظهر | فاتح، وداكن، وحسب النظام، وإخفاء المصغّرات في Recents |
| عن التطبيق | النسخة، والترخيص، وقائمة المكتبات (من `assets/NOTICE.md`)، ونصوص الرخص |

### 17.5 شاشة التخزين

- حجم الاستخدام: تمشي على `files/documents/` وتحسب الحجم على `Dispatchers.IO`، وتظهر «جارٍ الحساب» حتى تنتهي.
- المساحة المتاحة: `StatFs(filesDir.path).availableBytes`.
- تحذير عند 80% من المساحة المتاحة، في الشاشة وفي شاشة الكاميرا.
- «تفريغ» يمحو `files/exports/` فقط، لا المستندات.

### 17.6 شاشة «عن التطبيق»

1. النسخة: `BuildConfig.VERSION_NAME` و`VERSION_CODE`. حتى تعمل، أضف `buildFeatures { buildConfig = true }` في `app/build.gradle.kts`.
2. قائمة المكتبات: اقرأ `assets/NOTICE.md` واعرضه نصًا منسقًا. لا يوجد أي طلب شبكة.
3. نصوص الرخص: `assets/licenses/Apache-2.0.txt` و`assets/licenses/OFL.txt` في شاشة أخرى، أوفلاين.
4. رابط المشروع (GitHub) يظهر نصًا فقط، ولا يُفتح تلقائيًا، لأن التطبيق بلا إنترنت ولا يفتح متصفحًا من نفسه.

### 17.7 التحقق

1. غيّر المظهر إلى داكن، وأغلق التطبيق وافتحه: ما زال داكنًا.
2. غيّر الوضع الافتراضي إلى أبيض وأسود، وصوّر صفحة: تطبق الفلتر الافتراضي.
3. شاشة «عن التطبيق» تعمل في وضع الطيران، وقائمة المكتبات كاملة.
4. حجم الاستخدام يطابق `adb shell du -sh` على `files/documents`.
5. لا يوجد `SharedPreferences` في المشروع: `rg 'getSharedPreferences' .` يعود بصفر نتيجة.

### 17.8 ما يُبنى على هذه الخطوة

الإعدادات تغذي الكاميرا (الفلتر الافتراضي)، والتصدير (المقاس والجودة)، وOCR (اللغة والفهرسة). والخطوة التالية تضيف الاستيراد والعمل في الخلفية.

---

## 18. الخطوة 16: الاستيراد والعمل في الخلفية

**الهدف:** المستخدم يستورد صورًا من المعرض أو PDF من الملفات بلا صلاحيات، ويعمل التصدير وOCR الطويلان في الخلفية بإشعار تقدم.

### 18.1 الاستيراد من المعرض

Photo Picker، بلا أي صلاحية:

```kotlin
val pickImages = rememberLauncherForActivityResult(
    ActivityResultContracts.PickMultipleVisualMedia(maxItems = 100)
) { uris -> viewModel.onImagesPicked(uris) }

// الاستدعاء
pickImages.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
```

قواعد:

1. تدخل الصور إلى شاشة القص واحدة واحدة، أو «قص تلقائي للكل» إن نجح الكشف على أكثر من 80% منها.
2. يُمنع طلب `READ_MEDIA_IMAGES` أو `READ_EXTERNAL_STORAGE`. Photo Picker لا يحتاجهما.
3. كل صورة تُقرأ عبر `contentResolver.openInputStream(uri)` وتُحفظ نسخة في `files/documents/<id>/original/`، لأن `uri` قد يبطل بعد إعادة التشغيل.

### 18.2 استيراد PDF

```kotlin
val pickPdf = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
    viewModel.onPdfPicked(uri)
}
pickPdf.launch(arrayOf("application/pdf"))
```

- يرسم الصفحات بـ `PDFRenderer` (الخطوة 13) ويدخلها كصور.
- تنبيه للمستخدم: النص الأصلي لا يتحول، وإن احتجته فشغّل OCR.
- أي ملف غير مدعوم: رسالة مفهومة، ولا يدخل قائمة الصفحات.

### 18.3 العمل في الخلفية

**التبعية:** `implementation(libs.work.runtime.ktx)` في `:feature:export` و`:core:ocr`.

**`ExportWorker`** (`CoroutineWorker`):

```kotlin
class ExportWorker(ctx: Context, params: WorkerParameters) : CoroutineWorker(ctx, params) {
    override suspend fun doWork(): Result {
        val documentId = inputData.getString(KEY_DOCUMENT_ID) ?: return Result.failure()
        setForeground(createForegroundInfo(0, total))
        return try {
            // تصدير الصفحة بصفحة، وتحديث التقدم
            Result.success(workDataOf(KEY_OUTPUT_PATH to outPath))
        } catch (e: Exception) {
            Result.failure(workDataOf(KEY_ERROR to "EXPORT_FAILED"))
        }
    }

    private fun createForegroundInfo(done: Int, total: Int): ForegroundInfo {
        val notification = NotificationCompat.Builder(applicationContext, CHANNEL_ID)
            .setContentTitle("جارٍ التصدير")
            .setContentText("$done من $total")
            .setSmallIcon(R.drawable.ic_stat_export)
            .setOngoing(true)
            .setProgress(total, done, false)
            .build()
        return ForegroundInfo(NOTIFICATION_ID, notification)
    }
}
```

قواعد:

1. يتحول التصدير إلى WorkManager إن كان المستند أكبر من 10 صفحات، ويستطيع المستخدم متابعة عمل آخر.
2. `setProgress` على الإشعار، و`setForeground` حتى لا يقتل النظام العمل.
3. `OcrWorker` بالشكل نفسه، مع `Constraints` (شاحن أو شاشة مقفولة للمستندات الكبيرة).
4. إن أُلغي العمل، تُمحى الملفات المؤقتة.

### 18.4 الصلاحيات والإشعارات

في المانيفست:

```xml
<uses-permission android:name="android.permission.POST_NOTIFICATIONS" />
<uses-permission android:name="android.permission.FOREGROUND_SERVICE" />
<uses-permission android:name="android.permission.FOREGROUND_SERVICE_DATA_SYNC" />

<application ...>
    <service
        android:name="androidx.work.impl.foreground.SystemForegroundService"
        android:foregroundServiceType="dataSync"
        tools:node="merge" />
</application>
```

حتى تعمل `tools:node`، يجب أن يكون وسم `<manifest>` في أول الملف فيه:

```xml
xmlns:tools="http://schemas.android.com/tools"
```

بدونها يفشل البناء برسالة `Namespace 'tools' not bound`.

- `POST_NOTIFICATIONS` تُطلب على أندرويد 13 (API 33) وما فوق، وقت أول تصدير طويل، لا عند أول تشغيل.
- إن رفضها المستخدم، يكمل العمل بلا إشعار، وتظهر الحالة في الشاشة.
- قناة الإشعارات تُنشأ مرة واحدة: `NotificationChannel(CHANNEL_ID, "تصدير ومعالجة", IMPORTANCE_LOW)`.

### 18.5 التحقق

1. استورد 50 صورة من المعرض: يكتمل بلا طلب صلاحية صور.
2. «قص تلقائي للكل» يعمل على 40 صورة منها على الأقل.
3. استورد PDF من 5 صفحات: خمس صفحات قابلة للمعالجة.
4. صدّر مستندًا من 20 صفحة، واخرج من التطبيق أثناء التصدير: يكمل العمل ويُظهر الإشعار التقدم، ويوجد الملف في النهاية.
5. `adb shell dumpsys package com.ziadev.selis | grep -i read_media` يعود فارغًا.

### 18.6 ما يُبنى على هذه الخطوة

كل شيء أصبح موجودًا. الخطوة التالية تجهّز الإصدار الأول: تصغير، وتوقيع، وفحص صلاحيات، وبناء آلي.

---

## 19. الخطوة 17: التجهيز للإصدار

**الهدف:** APK إصدار لكل معمارية، موقّع، مصغّر، بلا صلاحية إنترنت، وبناء آلي يفحص ذلك قبل النشر.

### 19.1 R8 وقواعد الحفظ

في `app/build.gradle.kts`، استبدل كتلة `buildTypes` التي في الخطوة 0 بهذه الكتلة. التغيير المقصود: `isMinifyEnabled` من `false` إلى `true`، وزيادة `isShrinkResources`.

```kotlin
buildTypes {
    release {
        isMinifyEnabled = true
        isShrinkResources = true
        proguardFiles(
            getDefaultProguardFile("proguard-android-optimize.txt"),
            "proguard-rules.pro"
        )
    }
}
```

`app/proguard-rules.pro`:

```proguard
# PDFBox-Android يستخدم reflection وملفات موارد
-keep class com.tom_roush.pdfbox.** { *; }
-keep class com.tom_roush.fontbox.** { *; }
-dontwarn com.tom_roush.**

# Tesseract4Android طبقة JNI
-keep class cz.adaptech.tess4android.** { *; }
-keepclasseswithmembernames class * { native <methods>; }

# OpenCV طبقة JNI
-keep class org.opencv.** { *; }

# kotlinx.serialization
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.**
-keepclassmembers class com.ziadev.selis.** { *** Companion; }
-keepclasseswithmembers class com.ziadev.selis.** { kotlinx.serialization.KSerializer serializer(...); }
```

قاعدة: أي مكتبة تستخدم reflection تحتاج سطر `keep`. بعد أي تغيير في القواعد، أجرِ اختبار دخان على الـ APK المصغّر: افتح، وصوّر، واقص، وصدّر، وشغّل OCR.

### 19.2 splits وABI

```kotlin
splits {
    abi {
        isEnable = true
        reset()
        include("armeabi-v7a", "arm64-v8a", "x86_64")
        isUniversalApk = false
    }
}
```

- OpenCV وTesseract فيهما مكتبات أصلية لكل معمارية، وتقسيم الملف يصغّر التحميل للمستخدم.
- الميزانية: كل APK لكل معمارية ≤ 45 ميجا.

### 19.3 التوقيع

1. أنشئ keystore مرة واحدة: `keytool -genkey -v -keystore selis-release.jks -keyalg RSA -keysize 4096 -validity 10000 -alias selis`.
2. ضعه **خارج** المستودع، واحفظ نسخة احتياطية في مكانين.
3. في `~/.gradle/gradle.properties` (لا في المشروع):

```properties
SELIS_STORE_FILE=/absolute/path/selis-release.jks
SELIS_STORE_PASSWORD=...
SELIS_KEY_ALIAS=selis
SELIS_KEY_PASSWORD=...
```

4. في `app/build.gradle.kts`:

```kotlin
signingConfigs {
    create("release") {
        storeFile = file(providers.gradleProperty("SELIS_STORE_FILE").get())
        storePassword = providers.gradleProperty("SELIS_STORE_PASSWORD").get()
        keyAlias = providers.gradleProperty("SELIS_KEY_ALIAS").get()
        keyPassword = providers.gradleProperty("SELIS_KEY_PASSWORD").get()
    }
}
buildTypes {
    release {
        signingConfig = signingConfigs.getByName("release")
        // ...
    }
}
```

ضياع المفتاح يعني استحالة التحديثات. هذا ليس تحذيرًا شكليًا، بل فقدان لكل مستخدميك.

### 19.4 الإصدارات

- `versionName` بصيغة `major.minor.patch`، مثل `1.0.0`.
- `versionCode` رقم صحيح متزايد، يُحسب من الـ CI أو يدويًا بترتيب مضمون.
- `CHANGELOG.md` بثلاثة أقسام: جديد، وإصلاحات، وتغييرات تقنية.

### 19.5 فحص الصلاحيات في CI

`.github/workflows/build.yml`:

```yaml
name: build
on: [push, pull_request]

jobs:
  build:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-java@v4
        with:
          distribution: temurin
          java-version: '17'
      - name: Build release
        run: ./gradlew :app:assembleRelease --no-daemon
      - name: Fail if INTERNET permission exists
        run: |
          set -e
          AAPT=$(ls $ANDROID_HOME/build-tools/*/aapt | head -1)
          APK=$(ls app/build/outputs/apk/release/*arm64-v8a*.apk | head -1)
          PERMS=$($AAPT dump permissions "$APK")
          echo "$PERMS"
          if echo "$PERMS" | grep -q "android.permission.INTERNET"; then
            echo "INTERNET permission found, failing build"
            exit 1
          fi
          if echo "$PERMS" | grep -qE "READ_MEDIA_IMAGES|READ_EXTERNAL_STORAGE|WRITE_EXTERNAL_STORAGE"; then
            echo "Storage permission found, failing build"
            exit 1
          fi
      - name: Checksums
        run: cd app/build/outputs/apk/release && sha256sum *.apk > SHA256SUMS.txt
      - uses: actions/upload-artifact@v4
        with:
          name: selis-apks
          path: |
            app/build/outputs/apk/release/*.apk
            app/build/outputs/apk/release/SHA256SUMS.txt
```

قواعد:

1. يُفشل الفحص البناء إن ظهرت `INTERNET` أو أي صلاحية تخزين. البناء الذي يعبر هذا الفحص هو الوحيد الذي يُنشر.
2. تُشغَّل الاختبارات (وحدة وandroidTest على محاكي) في الـ workflow نفسه.
3. ملف `SHA256` لكل APK يُنشر مع الإصدار.

### 19.6 التوزيع

1. **GitHub Releases:** المصدر الأساسي، وفيه APK لكل معمارية مع `SHA256SUMS.txt` وملاحظات الإصدار.
2. **F-Droid:** يتطلب بناءً قابلًا للتكرار، وبيانات وصفية في `fastlane/metadata/android/<locale>/`، وترخيصًا مطابقًا، وبلا مكتبات مقفولة. كل ذلك متحقق.
3. **Google Play:** اختياري، ويتطلب بيان بيانات دقيقًا ومراجعة صلاحيات. إن نُشر، فبنفس الـ APK بالضبط بلا أي تتبع.
4. يُمنع أي متجر يطلب تعديلًا في الخصوصية أو إضافة SDK تتبع.

### 19.7 StrictMode في التطوير

في `SelisApp.onCreate()` حين `BuildConfig.DEBUG`:

```kotlin
StrictMode.setThreadPolicy(
    StrictMode.ThreadPolicy.Builder().detectDiskReads().detectDiskWrites().detectNetwork().penaltyLog().build()
)
StrictMode.setVmPolicy(
    StrictMode.VmPolicy.Builder().detectLeakedClosableObjects().penaltyLog().build()
)
```

أي تحذير StrictMode في المسار الأساسي يُصلح قبل الإصدار، لا يُسجل.

### 19.8 قياس الأداء

1. لكل قياس في جدول 23.5، نفّذه على الأجهزة الثلاثة (Note 8، وA54، وPixel 9).
2. سجّل في `docs/performance.md`: القياس، والقيمة، والجهاز، والتاريخ، وطريقة القياس.
3. أي رقم تجاوز الحد: عيب مفتوح يُغلق قبل الإصدار.

### 19.9 التحقق

1. `./gradlew clean assembleRelease` ينتج 3 APK مع `SHA256SUMS.txt`.
2. `aapt dump permissions` على كل APK: `CAMERA`، و`POST_NOTIFICATIONS`، و`FOREGROUND_SERVICE`، و`FOREGROUND_SERVICE_DATA_SYNC` فقط.
3. ثبّت الـ release على جهاز: يفتح، ويصوّر، ويصدّر، وOCR يعمل (هذا اختبار R8).
4. حجم كل APK ≤ 45 ميجا.
5. `git log --all -- '*.jks'` يعود فارغًا.

### 19.10 ما يُبنى على هذه الخطوة

الإصدار جاهز. الباقي كله تحسينات على إصدار يعمل، وهو ما في الخطوة الأخيرة.

---

## 20. الخطوة 18: المرحلة 1.1 وما بعدها

**الهدف:** الميزات المؤجلة تُنفَّذ على إصدار يعمل، واحدة واحدة، ولكل واحدة بوابة قبول مكتوبة.

### 20.1 وضع الكتاب (صفحتان في صورة)

1. يفعّله المستخدم من شاشة الكاميرا.
2. الكشف: خط عمودي قريب من منتصف الصورة، يُحسب بتحويل الصورة إلى رمادي ثم `Sobel` أفقي ثم تجميع الأعمدة، وأعلى عمود متوسط في النص هو الحد الفاصل.
3. إن لم يكن الخط واضحًا: مقبض يدوي يضبطه المستخدم، أو «صفحة واحدة».
4. تُضاف الصورتان بالترتيب الصحيح: اليمين أولًا في العربية، واليسار في الإنجليزية، حسب لغة الواجهة، وقابل للعكس من الإعداد.
5. يُحفظ الإعداد للمرة القادمة، ولا يغيّر أي مستند قديم.

**بوابة القبول:** صفحة كتاب مفتوحة تُقسم إلى صفحتين بحد فاصل صحيح في 8 حالات من 10، وتعديل الحد يدويًا يعمل.

### 20.2 وضع البطاقة (وجهان في صفحة)

1. يطلب التطبيق الوجه الأول، ويعرض إطار توجيه بنسبة البطاقة (85.6 × 54 مم، نسبة 1.586).
2. بعد الوجه الأول، إطار توجيه للوجه الثاني.
3. يُجمع الوجهان في صفحة واحدة بمقاس A4 أو بمقاس البطاقة (اختيار المستخدم).
4. يُحفظ الإعداد للمرة القادمة.

**بوابة القبول:** وضع البطاقة ينتج صفحة واحدة فيها الوجهان، بمقاس صحيح، والإعداد محفوظ بعد إعادة الفتح.

### 20.3 التصوير التلقائي عند الثبات

1. الكشف: فرق الإطارات المتتالية أقل من عتبة لمدة 700 مللي، والورقة مكتشفة.
2. عد تنازلي 3 ثوانٍ على الشاشة، ويُصوَّر تلقائيًا.
3. يستطيع المستخدم إيقاف الميزة من الشاشة نفسها، ويُحفظ الإعداد.
4. إن تحركت الورقة أثناء العد، يلغي العد نفسه.

**بوابة القبول:** يصوّر 8 مرات من 10 بلا اهتزاز، ويلغي العد إن تحركت الورقة.

### 20.4 التصدير التلقائي إلى مجلد SAF

1. يختار المستخدم مجلدًا مرة واحدة: `ActivityResultContracts.OpenDocumentTree()`.
2. يحفظ التطبيق `tree uri` في DataStore، ويأخذ `takePersistableUriPermission`.
3. بعد كل تصدير ناجح، ينسخ نسخة إلى المجلد (Drive أو OneDrive أو Nextcloud حسب اختيار المستخدم).
4. المزامنة تحدث بتطبيق السحابة الموجود عند المستخدم، لا عندنا. التطبيق نفسه بلا إنترنت وبلا حساب.

**بوابة القبول:** التصدير التلقائي يكتب في المجلد المختار، ويظهر الملف في تطبيق السحابة.

### 20.5 قفل التطبيق ببصمة وإخفاء المصغّرات

1. القفل ببصمة عبر `BiometricPrompt` (API 28 وما فوق)، مع بديل PIN الجهاز للأقدم.
2. خيار إخفاء المصغّرات في Recents: `window.setFlags(FLAG_SECURE, FLAG_SECURE)` على مستوى الـ Activity، يُفعّل من الإعدادات.
3. إن كان الجهاز بلا بصمة، لا يظهر الخيار أصلًا، ولا يوجد زر يعد بشيء غير موجود.

**بوابة القبول:** القفل يمنع الفتح بلا بصمة، والمصغّرات مختفية في Recents.

### 20.6 قاعدة المرحلة

1. أي ميزة في هذه المرحلة تدخل على إصدار يعمل، وتعدي بوابتها قبل النشر.
2. إن أُجّلت ميزة نهائيًا، فتحوّل إلى صف في قائمة المستثنى بسبب مكتوب وبديل ظاهر للمستخدم. يُمنع أن تختفي بلا أثر.
3. يُمنع أن تتحول أي ميزة من هذه المرحلة إلى مدفوعة. التطبيق مفتوح ومجاني من أول إصدار إلى آخره.

---
## 21. الموارد الخارجية

كل ملف يجب تنزيله من الخارج، ومصدره بالضبط، واسمه، وموضعه. **لا يوجد أي ملف يُنزَّل وقت التشغيل.** كل هذه تُنزَّل مرة واحدة على جهاز المطوّر، وتُشحن داخل الـ APK.

### 21.1 ملخص سريع

| الملف | من أين | يوضع في | إجباري؟ |
|---|---|---|---|
| `ara.traineddata` | مستودع tessdata على GitHub | `app/src/main/assets/tessdata/` | نعم (OCR) |
| `eng.traineddata` | مستودع tessdata على GitHub | `app/src/main/assets/tessdata/` | نعم (OCR إنجليزي) |
| `ibm_plex_sans_arabic_regular.ttf` | Google Fonts أو IBM Plex | `core/design/src/main/res/font/` | نعم |
| `ibm_plex_sans_arabic_medium.ttf` | المصدر نفسه | المصدر نفسه | نعم |
| `ibm_plex_sans_arabic_semibold.ttf` | المصدر نفسه | المصدر نفسه | نعم |
| `ibm_plex_sans_arabic_bold.ttf` | المصدر نفسه | المصدر نفسه | نعم |
| `space_grotesk_bold.ttf` | Google Fonts | `core/design/src/main/res/font/` | اختياري (الشعار) |
| OpenCV | Gradle ينزّله من Maven Central | لا تضعه يدويًا | نعم |
| Tesseract4Android | Gradle من JitPack | لا تضعه يدويًا | نعم |
| PDFBox-Android | Gradle من Maven Central | لا تضعه يدويًا | نعم |
| أيقونات Material | من Compose BOM | لا تضعه يدويًا | نعم |
| `NOTICE.md` | تكتبه بنفسك من جدول 24.2 | جذر المشروع مع `app/src/main/assets/` | نعم |
| نص رخصة Apache-2.0 | apache.org | `app/src/main/assets/licenses/` | نعم |
| نص رخصة OFL 1.1 | scripts.sil.org | `app/src/main/assets/licenses/` | نعم (للخطوط) |
| 50 صفحة عربية للاختبار | تجهيزك | `test-data/ocr/` خارج الـ APK | نعم للبوابة |
| موديل PaddleOCR (اختياري) | إصدارات PaddleOCR | `app/src/main/assets/models/` | لا، إلا إن فشلت بوابة الدقة |

### 21.2 ملفات Tesseract

**من أين:** مستودع Tesseract الرسمي على GitHub، ومعه ثلاث مجموعات بيانات، والفرق بينها في الدقة والسرعة:

| المجموعة | الرابط | السلوك |
|---|---|---|
| `tessdata_best` | `https://github.com/tesseract-ocr/tessdata_best` | أعلى دقة، وأبطأ (نحو ضعف الزمن) |
| `tessdata_fast` | `https://github.com/tesseract-ocr/tessdata_fast` | أسرع، ودقة أقل |
| `tessdata` (standard) | `https://github.com/tesseract-ocr/tessdata` | بين الاثنين |

**التنزيل المباشر** من الطرفية:

```bash
# العربي بدقة عالية، لأن بوابة الدقة عندنا عربية
curl -L -o ara.traineddata https://github.com/tesseract-ocr/tessdata_best/raw/main/ara.traineddata

# الإنجليزي نسخة سريعة، لأن الإنجليزي ليس بوابة الدقة
curl -L -o eng.traineddata https://github.com/tesseract-ocr/tessdata_fast/raw/main/eng.traineddata
```

**أين يوضعان:** `app/src/main/assets/tessdata/ara.traineddata` و`app/src/main/assets/tessdata/eng.traineddata`. اسم المجلد `tessdata` بالحرف، وTesseract يبحث عنه بهذا الاسم.

**الترخيص:** Apache-2.0. يُكتب في `NOTICE.md`.

**الحجم:** بين 1 و2 ميجا لنسخة `fast`، وبين 10 و12 ميجا لنسخة `best` للعربي. الأرقام تُؤكد بالأمر `ls -lh ara.traineddata` بعد التنزيل، وتُكتب في `NOTICE.md` بالرقم الحقيقي.

**قرار مبدئي قابل للمراجعة:** العربي من `tessdata_best` من أجل بوابة الدقة (92%)، والإنجليزي من `tessdata_fast` من أجل السرعة. إن تجاوز زمن OCR ثلاث ثوانٍ على الجهاز المتوسط، فجرّب `fast` للعربي أيضًا وقس الدقة. القرار النهائي يُكتب في `docs/ocr-decision.md` بالأرقام.

**خطأ شائع:** بعضهم يضع الملف في `assets/` مباشرة، أو في `assets/tessdata/` لكنه ينادي `init()` على مسار مجلد `tessdata` نفسه. `init()` يأخذ المجلد الأب، ويجب أن ينسخ التطبيق الملفات من assets إلى `filesDir/tessdata/` عند أول تشغيل.

### 21.3 الخطوط

**IBM Plex Sans Arabic** (ترخيص OFL 1.1، مجاني للاستخدام التجاري):

- من Google Fonts: `https://fonts.google.com/specimen/IBM+Plex+Sans+Arabic`، اضغط `Get font` ثم `Download all`، وستحصل على ملف ZIP فيه ملفات TTF.
- أو من مستودع IBM: `https://github.com/IBM/plex`، مجلد `packages/plex-sans-arabic`، وملفاته `IBMPlexSansArabic-Regular.ttf` و`-Medium.ttf` و`-SemiBold.ttf` و`-Bold.ttf`.

**أين توضع:** `core/design/src/main/res/font/` بالأسماء التالية بالضبط (حروف صغيرة، وشرطات سفلية، وبلا شرطات وسطية):

```
ibm_plex_sans_arabic_regular.ttf
ibm_plex_sans_arabic_medium.ttf
ibm_plex_sans_arabic_semibold.ttf
ibm_plex_sans_arabic_bold.ttf
```

**Space Grotesk Bold** (للشعار اللاتيني فقط): `https://fonts.google.com/specimen/Space+Grotesk`، أو `https://github.com/google/fonts/tree/main/ofl/spacegrotesk`. يوضع الملف في `core/design/src/main/res/font/space_grotesk_bold.ttf`.

قواعد:

1. إن كان اسم الملف المنزَّل فيه شرطة `-`، فغيّرها إلى شرطة سفلية `_`، لأن أندرويد يرفض الأسماء التي فيها شرطات أو حروف كبيرة في `res/font`.
2. إن نزّل Google Fonts ملفًا متغيرًا واحدًا (`IBMPlexSansArabic[wght].ttf`)، فاستخدم نسخة IBM الثابتة (أربعة ملفات)، لأن تثبيت الأوزان على ملف متغير يحتاج إعدادًا إضافيًا في Compose.
3. ترخيص OFL يوضع في `app/src/main/assets/licenses/OFL.txt`، ويُذكر الخط في `NOTICE.md` وفي `LICENSE` الخاص بالمشروع.

### 21.4 ما لا يُنزَّل يدويًا

| المكتبة | إحداثياتها الكاملة | المصدر |
|---|---|---|
| OpenCV | `org.opencv:opencv:5.0.0.1` | Maven Central، Gradle ينزّلها |
| Tesseract4Android | `cz.adaptech.tesseract4android:tesseract4android:4.9.0` | JitPack (يلزم `maven { url = uri("https://jitpack.io") }`) |
| PDFBox-Android | `com.tom-roush:pdfbox-android:2.0.27.0` | Maven Central |
| Room | `androidx.room:room-runtime:2.8.5` مع `room-ktx` و`room-compiler` (KSP) | Google Maven |
| CameraX | `androidx.camera:camera-core:1.7.0` مع `camera-camera2` و`camera-lifecycle` و`camera-view` | Google Maven |
| Compose | `androidx.compose:compose-bom:2026.12.00` | Google Maven |
| Navigation | `androidx.navigation:navigation-compose:2.10.2` | Google Maven |
| Lifecycle | `androidx.lifecycle:lifecycle-viewmodel-compose:2.11.1` و`lifecycle-runtime-compose` | Google Maven |
| Activity | `androidx.activity:activity-compose:1.13.1` | Google Maven |
| Core KTX | `androidx.core:core-ktx:1.20.0` | Google Maven |
| ExifInterface | `androidx.exifinterface:exifinterface:1.4.2` | Google Maven |
| WorkManager | `androidx.work:work-runtime-ktx:2.12.0` | Google Maven |
| DataStore | `androidx.datastore:datastore-preferences:1.3.0` | Google Maven |
| Coil | `io.coil-kt.coil3:coil-compose:3.7.0` | Maven Central |
| Coroutines | `org.jetbrains.kotlinx:kotlinx-coroutines-android:1.11.0` | Maven Central |
| Serialization | `org.jetbrains.kotlinx:kotlinx-serialization-json:1.13.0` | Maven Central |
| أيقونات Material | `androidx.compose.material:material-icons-extended` (بلا نسخة، من BOM) | Google Maven |

**مكتبات ممنوعة في المشروع:** أي SDK إعلانات، وأي مكتبة تحليلات، وأي مكتبة تفتح شبكة، وأي مكتبة PDF بترخيص AGPL (مثل iText). السبب: تكسر شرط الأوفلاين أو تفرض ترخيصًا على الكود كله.

### 21.5 `NOTICE.md`

يُكتب مرة واحدة، ويُقرأ من شاشة «عن التطبيق» أوفلاين من `assets/NOTICE.md`. لكل مكتبة سطر فيه: الاسم، والنسخة، والترخيص، والرابط. الشكل:

```markdown
# Third-party notices

## OpenCV
- Version: 5.0.0.1
- License: Apache-2.0
- Source: https://github.com/opencv/opencv
- Used for: boundary detection, perspective correction, image filters

## Tesseract4Android
- Version: 4.9.0
- License: Apache-2.0
- Source: https://github.com/adaptech-cz/Tesseract4Android
- Used for: on-device OCR (Arabic + English)

## Tesseract language data (ara, eng)
- Source: https://github.com/tesseract-ocr/tessdata_best , https://github.com/tesseract-ocr/tessdata_fast
- License: Apache-2.0
- File sizes: ara = <اكتب الرقم الحقيقي> , eng = <اكتب الرقم الحقيقي>

## PDFBox-Android
- Version: 2.0.27.0
- License: Apache-2.0
- Source: https://github.com/TomRoush/PdfBox-Android

## IBM Plex Sans Arabic
- License: SIL Open Font License 1.1
- Source: https://github.com/IBM/plex

... (باقي المكتبات من جدول 21.4 بالشكل نفسه)
```

قاعدة: أي مكتبة ليست في `NOTICE.md` ممنوعة في المشروع، والعكس: أي مكتبة في `build.gradle.kts` يجب أن يكون لها سطر فيه.

### 21.6 بيانات الاختبار (خارج الـ APK)

- **50 صفحة عربية** لبوابة الدقة: 20 مطبوعًا نظيفًا، و20 صورة هاتف عادية، و10 صور صعبة بإضاءة سيئة. توضع في مجلد `test-data/ocr/` في جذر المشروع، ولا تُشحن داخل الـ APK (أضفه إلى `.gitignore` أو إلى مستودع منفصل).
- **20 ورقة حقيقية** لاختبار كشف الحدود: بيضاء، وملوّنة، ومطبوعة، ومكتوبة بخط اليد، على مكتب غامق وفاتح، وبإضاءة جانبية.
- **أرقام مرجعية**: نتيجة القياس تُكتب في `docs/ocr-decision.md` بتاريخها.

### 21.7 الموديل البديل (اختياري، إن فشلت بوابة الدقة)

PaddleOCR (PP-OCR) على ONNX Runtime، وهو أوفلاين أيضًا:

- المصدر: `https://github.com/PaddlePaddle/PaddleOCR`، وصفحة الإصدارات فيها نماذج التعرّف العربية ونماذج الكشف متعددة اللغات.
- التحويل إلى ONNX بالسكربت الرسمي في المستودع نفسه.
- توضع الملفات في `app/src/main/assets/models/`، وتُضاف تبعية ONNX Runtime من Maven في `libs.versions.toml` (نسختها من صفحة إصدارات ONNX Runtime وقت التنفيذ، ولا تكتبها من الذاكرة).
- المحرك يدخل داخل `OcrEngine` بلا أي تغيير في الشاشات.
- أسماء ملفات النماذج تُؤخذ من صفحة الإصدار وقت التنفيذ، لا من هذا الملف، لأنها تتغير بين إصدار وآخر.

---

## 22. الأخطاء الشائعة لكل مرحلة

### 22.1 البناء والإعداد (الخطوة 0)

| العرض | السبب | الحل |
|---|---|---|
| `Unsupported class file major version 61` أو `65` | Gradle يعمل بـ JDK خاطئ | `Gradle JDK` = 17، و`JAVA_HOME` يشير إلى 17 |
| `Could not find com.android.application:9.5.3` | `google()` غير موجود في `pluginManagement` | راجع `settings.gradle.kts` |
| `Plugin [id: 'com.google.devtools.ksp'] was not found` | KSP غير موجود في `[plugins]` | KSP 2.3.15 مع Kotlin 2.5.0 بالضبط |
| `Minimum supported Gradle version is 9.6` | الـ wrapper أقدم | عدّل `distributionUrl` |
| `Could not find cz.adaptech.tesseract4android:...` | JitPack غير مضاف | `maven { url = uri("https://jitpack.io") }` في `dependencyResolutionManagement` |
| `Namespace not specified` | موديول جديد بلا `namespace` | أضف `namespace` في `build.gradle.kts` |
| `Duplicate class` بعد إضافة موديول | مكتبة مكررة بـ `implementation` و`api` | وحّدها في `:core:design` أو `:core:model` |
| `compileSdk 37 requires JDK 17` | JDK 11 | غيّره إلى 17 |
| البناء ينجح والتطبيق لا يُثبَّت | تعارض توقيع مع نسخة قديمة | `adb uninstall com.ziadev.selis` |
| شاشة بيضاء لثانيتين عند الفتح | `windowBackground` أبيض | `#101010` في `themes.xml` |

### 22.2 الثيم والواجهة (الخطوة 1 وما بعدها)

| العرض | السبب | الحل |
|---|---|---|
| الخط العربي يظهر كخط النظام | ملفات الخط ليست في `res/font` أو الأسماء خاطئة | أسماء صغيرة بشرطات سفلية، بلا شرطات وسطية |
| `AAPT: error: file failed to compile` على خط | اسم فيه حرف كبير أو شرطة `-` | غيّره إلى `_` وحروف صغيرة |
| الواجهة LTR رغم أن النص عربي | `supportsRtl` غير مضبوط أو `LayoutDirection` مثبّت | `android:supportsRtl="true"` واختبر بـ `ar` |
| الأيقونات في الجهة الخاطئة في RTL | أيقونات غير AutoMirrored | استخدم `Icons.AutoMirrored.*` للأسهم |
| ظل ظاهر تحت الكارت | M3 يضع elevation افتراضيًا | `CardDefaults.cardElevation(0.dp)` صريح |
| لون مختلف بين شاشتين | لون مكتوب في الشاشة | كل لون من `MaterialTheme.colorScheme` |
| النص يُقطع في الأزرار العربية | ارتفاع ثابت صغير | استخدم `heightIn(min = 48.dp)` لا `height` |
| `LinearWavyProgressIndicator` غير موجود | نسخة Material3 أقدم من الـ API | استخدم `LinearProgressIndicator` بنهايات مدورة وسجّل الفرق |

### 22.3 قاعدة البيانات (الخطوة 2 وما بعدها)

| العرض | السبب | الحل |
|---|---|---|
| `Cannot find setter for field` | KSP غير مفعّل على الموديول | `alias(libs.plugins.ksp)` مع `ksp(libs.room.compiler)` |
| `Schema export directory not provided` | `exportSchema = true` بلا مسار | `ksp { arg("room.schemaLocation", "$projectDir/schemas") }` |
| `Room cannot verify the data integrity` | المخطط تغيّر بلا `Migration` | اكتب `Migration` أو امسح بيانات التطوير |
| `SQLiteException: no such table: page_text_fts` | جدول FTS غير مضاف في `entities` | أضف `PageTextFts::class` في `@Database(entities = [...])` |
| البحث النصي يعيد فراغًا دائمًا | الاستعلام غير مطبَّع، أو `MATCH` على العمود الخاطئ | طبّع الكلمة بـ `normalizeArabic`، و`MATCH` على `page_text_fts` |
| التطبيق بطيء في فتح المكتبة | فهرسان ناقصان | `documents(folderId, updatedAt)` و`pages(documentId, index)` |
| `IllegalStateException: Cannot access database on the main thread` | استعلام متزامن في الواجهة | `Flow` من الـ DAO، أو `withContext(Dispatchers.IO)` |

### 22.4 الكاميرا (الخطوة 3 وما بعدها)

| العرض | السبب | الحل |
|---|---|---|
| المعاينة سوداء | `PreviewView` غير مربوط أو `surfaceProvider` غير مضبوط | `preview.surfaceProvider = previewView.surfaceProvider` |
| `IllegalStateException: LifecycleOwner is attempting to bind...` | `bindToLifecycle` مرتين | `provider.unbindAll()` قبل كل ربط |
| الصورة مقلوبة 90 درجة | EXIF غير مقروء | اقرأ `TAG_ORIENTATION` وطبّق التدوير في المعالجة |
| `Camera is in use` | تطبيق آخر يفتح الكاميرا | كارت فشل بسبب مفهوم مع «إعادة المحاولة» |
| التطبيق يسخن في المعاينة | تحليل كل إطار | اجعله كل 250 مللي و`STRATEGY_KEEP_ONLY_LATEST` |
| `ImageAnalysis` يغلق الصورة خطأً | `imageProxy.close()` ليس في `finally` | أغلقه دائمًا حتى لو حدث استثناء |
| صورة بحجم ضخم وبطيئة | `setTargetResolution` خاطئ أو تصغير عند الالتقاط | التحليل 480 فقط، والالتقاط بأقصى دقة |

### 22.5 OpenCV (الخطوة 4 وما بعدها)

| العرض | السبب | الحل |
|---|---|---|
| `UnsatisfiedLinkError: libopencv_java` | `OpenCVLoader.initLocal()` غير متنادى | نادها في `Application.onCreate` |
| الكشف يعمل على جهاز ويفشل على آخر | الاعتماد على عتبات Canny ثابتة | اضبط العتبات على 20 صورة من أجهزة مختلفة |
| الإطار يهتز | رسم على كل إطار بلا تنعيم | تحليل كل 250 مللي مع `animateFloatAsState` |
| الزوايا بترتيب خاطئ | الاعتماد على ترتيب `findContours` | رتّب بالمجموع والفرق (أعلى يسار = أصغر مجموع) |
| `Mat` يسرب ذاكرة | `Mat` غير مغلق | `release()` لكل `Mat` في `finally` |
| القص يخرج مقلوبًا أو أسود | ترتيب نقاط المصدر خاطئ | الترتيب نفسه في المصدر والمقصد |
| البناء يفشل بـ `Duplicate class org.opencv` | OpenCV مضاف مرتين | `api` في `:core:imaging` فقط، والباقي يأخذه منها |

### 22.6 PDF والتصدير (الخطوة 6 وما بعدها)

| العرض | السبب | الحل |
|---|---|---|
| `FileUriExposedException` | `file://` بدل `content://` | `FileProvider.getUriForFile` |
| المشاركة تفتح شيتًا فارغًا | `FLAG_GRANT_READ_URI_PERMISSION` ناقص | أضفه على الـ Intent |
| `FileProvider` يرمي `IllegalArgumentException` | مسار الملف ليس داخل `file_paths.xml` | أضف `files-path` أو `cache-path` الصحيح |
| الصفحة ممدودة | رسم بلا حساب النسبة | احسب `scale = min(w/iw, h/ih)` ووسّط |
| الملف لا يُفتح على الحاسوب | `finishPage` ناقص أو `writeTo` قبل `close` | `finishPage` لكل صفحة، ثم `writeTo`، ثم `close` |
| التصدير على أندرويد 9 يرمي صلاحية | تكتب في `Documents` العام | استخدم SAF (`CreateDocument`) على API 24 إلى 28 |
| الملف غير ظاهر في `Documents` | `RELATIVE_PATH` خاطئ | `DIRECTORY_DOCUMENTS + "/Selis"` |

### 22.7 OCR (الخطوة 11 وما بعدها)

| العرض | السبب | الحل |
|---|---|---|
| `init()` يعيد `false` | `tessdata` غير منسوخ من assets، أو المسار خاطئ | انسخ إلى `filesDir/tessdata/`، ونادِ `init()` على المجلد **الأب** |
| `IllegalArgumentException: Data path must contain subfolder tessdata!` | السبب نفسه | الحل نفسه |
| التطبيق ينهار بعد خمس صفحات | `TessBaseAPI` غير مغلق | `end()` في `finally`، ونسخة واحدة في المرة |
| النص العربي مقلوب أو متقطع | `PSM` خاطئ أو `RTL` غير مضبوط | `PSM_AUTO`، وجرّب `PSM_SINGLE_BLOCK` للفقرات، واضبط اتجاه السطر |
| الدقة منخفضة جدًا | الصورة صغيرة أو غير نظيفة | طويل ضلع 2000 بكسل، وطبّق الفلتر قبل OCR |
| OCR يستغرق 15 ثانية | نسخة `best` مع جهاز قديم | جرّب `fast`، أو صغّر الصورة، أو انقل OCR إلى WorkManager |
| البحث العربي يعيد صفرًا | التطبيع غير مطبَّق على الاثنين | طبّق `normalizeArabic` عند الحفظ وعند البحث |

### 22.8 الأداء والذاكرة (كل المراحل)

| العرض | السبب | الحل |
|---|---|---|
| `OutOfMemoryError` على جهاز 2 جيجا | تحميل صور كاملة في الذاكرة | `inSampleSize` من `inJustDecodeBounds` |
| الشبكة تتقطع أثناء التمرير | صور مصغّرة بكامل الدقة | مصغّرات 400 بكسل مخزّنة على القرص |
| التطبيق يتأخر في الفتح | استعلامات على الخيط الرئيسي | `Flow` مع `Dispatchers.IO` |
| البطارية تنقص بسرعة في المعاينة | تحليل كل إطار مع كشف ثقيل | 250 مللي مع تحليل 480 بكسل |
| المعالجة تخنق الجهاز | خيوط غير محدودة | حد أقصى عمليتان في الوقت نفسه |
| `StrictMode` يشتكي | قراءة ملف في الواجهة | كل I/O في `Dispatchers.IO` |

### 22.9 الإصدار (الخطوة 17)

| العرض | السبب | الحل |
|---|---|---|
| التطبيق المصغّر ينهار عند الفتح | R8 حذف كلاسات تستخدم reflection (PDFBox وTesseract) | `proguard-rules.pro` بقواعد `keep` |
| PDFBox يرمي `NoClassDefFoundError` | السبب نفسه | `-keep class com.tom_roush.** { *; }` |
| Tesseract لا يجد الملفات | `assets` غير محفوظة | `-keep class cz.adaptech.** { *; }` |
| `aapt dump permissions` يُظهر `INTERNET` | مكتبة أضافتها | أزل المكتبة، والبناء يفشل بعد الفحص الآلي |
| APK كبير | لا توجد splits | `splits abi` لـ `armeabi-v7a` و`arm64-v8a` و`x86_64` |
| `INSTALL_FAILED_...` بعد تغيير المفتاح | مفتاح توقيع مختلف | مفتاح واحد محفوظ في مكانين |

---

## 23. قائمة التحقق النهائية قبل أول إصدار

### 23.1 تغطية الميزات الـ32

كل صف في هذا الجدول يجب أن يكون مغطى بالخطوة المكتوبة بجانبه، ومجرَّبًا على جهاز.

| # | الميزة | الخطوة |
|---|---|---|
| 1 | ماسح بالكاميرا مع كشف حدود تلقائي | 3 و4 |
| 2 | تصحيح المنظور والقص التلقائي | 5 |
| 3 | تحسين الصور وإزالة الخلفية (CLAHE، إزالة ظل، عتبة تكيفية) | 7 |
| 4 | OCR عربي بلا حد | 11 |
| 5 | تحويل الصفحة إلى Word (.docx) | 12 |
| 6 | تحويل الصفحة إلى Excel (.xlsx) | 12 |
| 7 | حماية PDF بكلمة سر | 15 |
| 8 | التوقيع اليدوي بلا حد قوالب | 14 |
| 9 | ضغط PDF | 15 |
| 10 | إزالة العلامات والمسح بالفرشاة | 8 |
| 11 | بلا حد أقصى للصفحات، وتحذير عند 80% من المساحة | 9 و4 |
| 12 | مزامنة عبر مجلد SAF (بلا سيرفر) | 20 (مرحلة 1.2) |
| 13 | وضع الكتاب (صفحتان في صورة) | 20 (مرحلة 1.1) |
| 14 | وضع البطاقة (وجهان في صفحة) | 20 (مرحلة 1.1) |
| 15 | دمج وتقسيم PDF | 15 |
| 16 | ترقيم الصفحات عند التصدير | 15 |
| 17 | تعليق نصي ورسم باليد (طبقة منفصلة) | 14 |
| 18 | الطباعة | 8 |
| 19 | البحث داخل النص بـ FTS | 11 |
| 20 | مشاركة وتصدير دفعة | 10 و13 |
| 21 | إزالة علامات من الصورة (فرشاة وترميم) | 8 |
| 22 | استيراد من المعرض والملفات | 18 |
| 23 | تصوير تلقائي عند ثبات الورقة | 20 (مرحلة 1.1) |
| 24 | تحويل PDF إلى Word (وPowerPoint مستثنى) | 12 |
| 25 إلى 30 | الترجمة، والفاكس، والتعاون، وتحرير نص PDF، وملخص AI، وأدوات سحابية | مستثناة، والبديل ظاهر في الواجهة |
| 31 | لا حساب ولا تسجيل دخول | كل المراحل |
| 32 | لا إعلانات ولا صلاحية إنترنت | المانيفست وفحص CI |

### 23.2 البناء والتوقيع

- [ ] `./gradlew clean assembleRelease` ناجح على جهاز نظيف من مستودع جديد.
- [ ] `versionCode` زاد، و`versionName` بصيغة `major.minor.patch`.
- [ ] مفتاح التوقيع ليس في المستودع: `git log --all -- '*.jks' '*.keystore'` يعود فارغًا.
- [ ] نسخة احتياطية من المفتاح وكلمة سره في مكانين.
- [ ] R8 مفعّل في الإصدار، والتطبيق المصغّر يفتح ويصوّر ويصدّر (اختبار دخان).
- [ ] `splits abi` مفعّل، وفيه APK لكل معمارية (`armeabi-v7a`، و`arm64-v8a`، و`x86_64`).
- [ ] ملف `SHA256` لكل APK منشور.

### 23.3 الصلاحيات والخصوصية

- [ ] `aapt dump permissions app-release.apk` يعيد `CAMERA` و`POST_NOTIFICATIONS` و`FOREGROUND_SERVICE` فقط.
- [ ] `INTERNET` غير موجودة، وفحص CI يُفشل البناء إن ظهرت.
- [ ] `apkanalyzer` على الـ APK النهائي يثبت الشيء نفسه.
- [ ] رحلة كاملة في وضع الطيران: تصوير، ثم قص، ثم فلتر، ثم OCR، ثم تصدير، ثم مشاركة. تنتهي بلا أي محاولة اتصال.
- [ ] ملف السجل لا يحتوي أي نص من المستخدم ولا أسماء ملفات كاملة بعد 50 عملية.
- [ ] الحذف النهائي يمحو الملفات من القرص: `adb shell run-as com.ziadev.selis ls files/documents` بعد الحذف.
- [ ] ملفات `exports/` تُمحى بعد 24 ساعة أو عند الفتح.
- [ ] بيان بيانات جوجل (إن نُشر على Play) مكتوب فيه «لا يجمع ولا يشارك أي بيانات»، ومطابق للفحص.

### 23.4 الواجهة

- [ ] 20 شاشة موجودة: الترحيب، والرئيسية، والمجلد، والكاميرا، ومراجعة الجلسة، والقص، وتعديل الصفحة، والمستند، وعارض الصفحة، وشيت OCR، وشيت التصدير، وشيت النتيجة، والبحث، والسلة، والإعدادات، والتخزين، والجودة، وOCR، والمظهر، وعن التطبيق.
- [ ] كل شاشة لها الحالات السبع، ولكل حالة شكل مختلف، ولا شاشة فارغة بلا شرح وزر.
- [ ] لقطة شاشة لكل شاشة في الوضعين (فاتح وداكن).
- [ ] الواجهة عربية RTL بالكامل، وتعمل صحيحًا مع نص عربي مختلط بأرقام إنجليزية.
- [ ] لا شاشة تفترض أن المستخدم يعرف الإنجليزية.
- [ ] `rg 'Color\(0xFF' --glob '!**/theme/Color.kt'` يعود بصفر نتيجة.
- [ ] `rg 'elevation\s*=\s*[1-9]'` يعود بصفر نتيجة.
- [ ] `reduce motion` مفعّل يعني صفر حركة، وكل حالة مفهومة من النص والأيقونة.
- [ ] TalkBack يمشي على الرحلة الأساسية بصوت مفهوم، وكل أيقونة لها `contentDescription`.
- [ ] مساحة اللمس 48×48 في كل عنصر تفاعلي.
- [ ] تباين النص 4.5:1 على الأقل.

### 23.5 الأداء

كل رقم يُقاس بالطريقة نفسها، ويُسجل في `docs/performance.md` بالقيمة والتاريخ والجهاز.

| القياس | المتوسط (A54) | الحد الأدنى (Note 8) |
|---|---|---|
| بدء بارد حتى الشاشة الرئيسية | ≤ 800 مللي | ≤ 1.5 ثانية |
| بدء بارد حتى معاينة الكاميرا جاهزة | ≤ 1.2 ثانية | ≤ 2.0 ثانية |
| تحليل إطار لكشف الحدود | ≤ 60 مللي | ≤ 120 مللي |
| التصوير حتى حفظ الخام | ≤ 250 مللي | ≤ 450 مللي |
| معالجة صفحة 12 ميجا (قص وفلتر وإزالة ظل) | ≤ 700 مللي | ≤ 1.8 ثانية |
| معاينة فلتر على 1200 بكسل | ≤ 150 مللي | ≤ 350 مللي |
| OCR لصفحة A4 (2000 بكسل) | ≤ 3 ثوانٍ | ≤ 8 ثوانٍ |
| تصدير PDF لـ 20 صفحة | ≤ 8 ثوانٍ | ≤ 20 ثانية |
| البحث النصي في 500 صفحة | ≤ 300 مللي | ≤ 600 مللي |
| الذاكرة القصوى أثناء تعديل صفحة | ≤ 350 ميجا | ≤ 250 ميجا |
| إطارات متأخرة في تمرير الشبكة | ≤ 1% | ≤ 3% |
| البطارية في 10 دقائق معاينة | ≤ 4% | ≤ 6% |
| حجم التثبيت لكل معمارية | ≤ 45 ميجا | الرقم نفسه |
| حجم PDF لـ 10 صفحات نص | ≤ 3 ميجا | الرقم نفسه |

- [ ] كل صف في الجدول مقيس ومسجل، وكل رقم مطابق أو أقل.
- [ ] أي رقم تجاوز الحد له عيب مفتوح يُغلق قبل الإصدار.

### 23.6 الأجهزة

| النظام | الجهاز | إجباري |
|---|---|---|
| أندرويد 7 (API 24) | محاكي وجهاز حقيقي | نعم |
| أندرويد 10 (API 29) | محاكي | نعم |
| أندرويد 13 (API 33) | جهاز حقيقي | نعم |
| أندرويد 14 (API 34) | جهاز حقيقي | نعم |
| أندرويد 17 (API 37) | محاكي وجهاز | نعم |

- [ ] كل جهاز جُرّبت عليه الرحلة الكاملة: تصوير، ثم قص، ثم معالجة، ثم OCR، ثم تصدير، ثم مشاركة.
- [ ] الترقية: تثبيت إصدار قديم ثم الجديد فوقه، والبيانات سليمة.

### 23.7 الملفات والمستندات

- [ ] `README.md` فيه وصف ولقطات وتعليمات بناء بأمر واحد.
- [ ] `LICENSE` (GPL-3.0، أو Apache-2.0 إن تغيّر القرار، والقرار مكتوب في `docs/decisions.md`).
- [ ] `NOTICE.md` فيه كل مكتبة ونسختها وترخيصها ورابطها.
- [ ] `CHANGELOG.md` فيه: جديد، وإصلاحات، وتغييرات تقنية.
- [ ] `CONTRIBUTING.md`.
- [ ] `docs/architecture.md` مطابق للموديولات والطبقات.
- [ ] `docs/ocr-decision.md` فيه قرار المحرك بالتاريخ والأرقام.
- [ ] `docs/build.md` فيه نسخ الأدوات، وطريقة 37.1، وأي انحراف.
- [ ] `docs/privacy.md` فيه كل بند من بنود الخصوصية مع طريقة التحقق.
- [ ] `docs/decisions.md` فيه قرار اسم الحزمة، والترخيص، ومكان التصدير على API 24 إلى 28، وأي قرار مفتوح أُغلق.
- [ ] `docs/performance.md` فيه جدول الأداء كاملًا.
- [ ] `fastlane/metadata/android/` موجود إن كان النشر على F-Droid.
- [ ] `renovate.json` أو `dependabot.yml` لتحديث المكتبات مع مراجعة بشرية.
- [ ] شاشة «عن التطبيق» تقرأ `assets/NOTICE.md` وتعمل أوفلاين.
- [ ] 32 صف الميزات في 23.1 لها عمود «أُنجز» و«جُرّب متى» و«مكان الاختبار».
- [ ] كل بند مستثنى له سبب مكتوب وبديل ظاهر للمستخدم، ولا يوجد زر «قريبًا» بلا تاريخ.

---

## 24. جدول النسخ والمصادر

كل رقم هنا متحقق يوم 28 ديسمبر 2026 من المصدر المكتوب بجانبه. يُمنع كتابة نسخة من الذاكرة.

### 24.1 الأدوات

| العنصر | النسخة | المصدر |
|---|---|---|
| Kotlin | 2.5.0 | `https://kotlinlang.org/docs/whatsnew25.html` |
| Android Gradle Plugin | 9.5.3 | `https://mvnrepository.com/artifact/com.android.tools.build/gradle/9.5.3/dependencies` |
| Gradle | 9.6.0 | `https://github.com/gradle/gradle/releases/tag/v9.6.0` |
| compileSdk | 37 (الهدف 37.1، Android 17) | `https://developer.android.com/about/versions/17/setup-sdk` |
| targetSdk | 36 | المصدر نفسه |
| minSdk | 24 | أندرويد 7 |
| JDK | 17 | `https://developer.android.com/build/releases/agp-9-5-0-release-notes` |
| KSP | 2.3.15 | `https://kotlinlang.org/docs/ksp-quickstart.html` |
| NDK | 28.2.13676358 | ملاحظات إصدار AGP 9.5 |

### 24.2 المكتبات

| المكتبة | النسخة | الإحداثيات الكاملة | الترخيص | المصدر |
|---|---|---|---|---|
| Compose BOM | 2026.12.00 | `androidx.compose:compose-bom:2026.12.00` | Apache-2.0 | `https://mvnrepository.com/artifact/androidx.compose/compose-bom/2026.12.00` |
| Compose Material 3 | 1.5.0 | `androidx.compose.material3:material3` (من BOM) | Apache-2.0 | `https://developer.android.com/jetpack/androidx/releases/compose-material3` |
| CameraX | 1.7.0 | `androidx.camera:camera-core:1.7.0` مع camera2 وlifecycle وview | Apache-2.0 | `https://mvnrepository.com/artifact/androidx.camera/camera-core/versions` |
| OpenCV | 5.0.0.1 | `org.opencv:opencv:5.0.0.1` | Apache-2.0 | `https://repo.maven.apache.org/maven2/org/opencv/opencv/` |
| Tesseract4Android | 4.9.0 | `cz.adaptech.tesseract4android:tesseract4android:4.9.0` | Apache-2.0 | `https://github.com/adaptech-cz/Tesseract4Android/releases` |
| Room | 2.8.5 | `androidx.room:room-runtime:2.8.5` مع ktx وcompiler | Apache-2.0 | `https://developer.android.com/jetpack/androidx/releases/room` |
| Navigation Compose | 2.10.2 | `androidx.navigation:navigation-compose:2.10.2` | Apache-2.0 | `https://mvnrepository.com/artifact/androidx.navigation/navigation-compose/2.10.2` |
| Lifecycle | 2.11.1 | `androidx.lifecycle:lifecycle-viewmodel-compose:2.11.1` مع runtime-compose | Apache-2.0 | `https://developer.android.com/jetpack/androidx/releases/lifecycle` |
| Activity Compose | 1.13.1 | `androidx.activity:activity-compose:1.13.1` | Apache-2.0 | `https://developer.android.com/jetpack/androidx/releases/activity` |
| Core KTX | 1.20.0 | `androidx.core:core-ktx:1.20.0` | Apache-2.0 | `https://mvnrepository.com/artifact/androidx.core/core-ktx` |
| ExifInterface | 1.4.2 | `androidx.exifinterface:exifinterface:1.4.2` | Apache-2.0 | `https://developer.android.com/jetpack/androidx/releases/exifinterface` |
| kotlinx-coroutines | 1.11.0 | `org.jetbrains.kotlinx:kotlinx-coroutines-android:1.11.0` | Apache-2.0 | `https://mvnrepository.com/artifact/org.jetbrains.kotlinx/kotlinx-coroutines-android/1.11.0` |
| kotlinx-serialization | 1.13.0 | `org.jetbrains.kotlinx:kotlinx-serialization-json:1.13.0` | Apache-2.0 | `https://github.com/Kotlin/kotlinx.serialization/releases` |
| WorkManager | 2.12.0 | `androidx.work:work-runtime-ktx:2.12.0` | Apache-2.0 | `https://mvnrepository.com/artifact/androidx.work/work-runtime-ktx/2.12.0` |
| DataStore | 1.3.0 | `androidx.datastore:datastore-preferences:1.3.0` | Apache-2.0 | `https://mvnrepository.com/artifact/androidx.datastore/datastore-preferences/versions` |
| Coil | 3.7.0 | `io.coil-kt.coil3:coil-compose:3.7.0` | Apache-2.0 | `https://mvnrepository.com/artifact/io.coil-kt.coil3/coil-compose/versions` |
| PDFBox-Android | 2.0.27.0 | `com.tom-roush:pdfbox-android:2.0.27.0` | Apache-2.0 | `https://mvnrepository.com/artifact/com.tom-roush/pdfbox-android/2.0.27.0` |
| Material Icons Extended | من BOM | `androidx.compose.material:material-icons-extended` | Apache-2.0 | Google Maven |

### 24.3 المكتبات المرفوضة ولماذا

| المكتبة | لماذا مرفوضة |
|---|---|
| ML Kit Text Recognition v2 | يدعم اللاتيني والصيني والديفاناغاري والياباني والكوري، **ولا يدعم العربية**. والجمهور الأساسي عربي. |
| ML Kit Document Scanner 16.0.0 | واجهته إجبارية ومغلقة، ويعتمد على خدمات جوجل على الجهاز، ولا يوجد تحكم في المعالجة أو التصميم |
| iText 7 | AGPL-3.0 يفرض فتح الكود بالكامل أو ترخيصًا مدفوعًا |
| أي SDK إعلانات أو تحليلات | يكسر شرط الأوفلاين وشرط «لا بيانات تخرج من الجهاز» |

### 24.4 قاعدة الصيانة

1. لكل نسخة في هذا الملف رابط هنا. إن أعاد الرابط نسخة مختلفة، فالنسخة في الملف هي المرجع، ويُسجل الفرق في `CHANGELOG.md`.
2. يُعاد الفحص قبل كل إصدار كبير، ويُسجل بتاريخه.
3. ترقية AGP أو Gradle أو Kotlin تحتاج سببًا مكتوبًا في `docs/build.md`، ولا تُجرى «لأن Studio اقترحها».

---

## ملاحظة أخيرة

هذا الملف كافٍ بذاته: كل رقم، وكل مسار، وكل مكتبة، وكل خطأ متوقع مكتوب فيه، ولا تحتاج إلى الرجوع إلى أي ملف آخر لتنفيذه. إن وجدت شيئًا ناقصًا أو غامضًا أثناء التنفيذ، فسجّله في `docs/decisions.md` بالتاريخ، واختر الأبسط والأوضح، وأكمل. القرار الذي يوقف العمل أسوأ من قرار بسيط يُسجل.
