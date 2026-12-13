# PhotoStudio Pro — Full AI Photo & Design Studio (Android APK)

مشروع **PhotoStudio Pro** مبني بالكامل بلغة **Kotlin + Jetpack Compose (Material 3)** ومجهز للبناء التلقائي عبر **GitHub Actions** لإنتاج ملف APK مباشرة.

## المميزات الأساسية
- **AI Studio (Google ML Kit On-Device)**:
  - **AI Cutout (Remove Background)**: إزالة الخلفية بضغطة واحدة باستخدام `SubjectSegmentation`.
  - **AI Portrait Bokeh**: عزل الشخص وتضبيب الخلفية تلقائياً.
  - **AI Face Retouch**: تحسين وتنعيم البشرة وإضاءة الوجه باستخدام `FaceDetection`.
  - **Smart Auto-Enhance**: تحسين ذكي للإضاءة والتباين والألوان.
- **نظام الطبقات الاحترافي (Multi-Layer Engine)**:
  - إضافة صور متعددة، نصوص، أشكال هندسية، وترتيب الطبقات (أعلى/أسفل).
  - التحكم في الشفافية (`Opacity`)، القفل، الإخفاء، وأوضاع الدمج (`Normal`, `Multiply`, `Screen`, `Overlay`, `Darken`, `Lighten`).
  - تحريك، تكبير، وتدوير الطبقة المختارة باللمس (`Pinch / Drag / Rotate`).
- **تعديلات الألوان والفلاتر (Color Grading & Filters)**:
  - 9 منزلقات احترافية: `Brightness, Contrast, Saturation, Exposure, Warmth, Tint, Highlights, Shadows, Vignette`.
  - 14 فلتر جاهز مع معاينة فورية (`Cinema, Teal & Orange, Vintage, Noir, Cyberpunk, Golden Hour, Matte Fade, HDR Pop`, وغيرها).
  - زر **Before / After** للمقارنة الفورية مع الصورة الأصلية.
- **النصوص والرسم والقوالب (Canva & PicsArt Style)**:
  - إضافة نصوص بخطوط وألوان وحدود (`Stroke`) وظلال، وفرشاة رسم عادية ونيون (`Neon Glow`) وممحاة.
  - قوالب جاهزة (`YouTube Thumbnail, Instagram Post, Reels Cover, Matchday Card`) وقص سريع بأبعاد السوشيال ميديا.
- **التصدير بجودة كاملة**:
  - حفظ في المعرض بصيغ `PNG` (بشفافية)، `JPEG`، أو `WebP` مع التحكم في الجودة، ومشاركة مباشرة.

## طريقة بناء الـ APK على GitHub
1. ارفع محتويات هذا المجلد إلى Repository جديد على GitHub.
2. افتح تبويب **Actions** في الـ Repository.
3. سيبدأ Workflow باسم **Build PhotoStudioPro APK** تلقائياً.
4. بعد الانتهاء، حمّل ملف `PhotoStudioPro-Debug-APK` من قسم **Artifacts**.
