# PDFBox-Android reflection and resources
-keep class com.tom_roush.pdfbox.** { *; }
-keep class com.tom_roush.fontbox.** { *; }
-dontwarn com.tom_roush.**

# kotlinx.serialization
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.**
-keepclassmembers class com.ziadev.selis.** { *** Companion; }
-keepclasseswithmembers class com.ziadev.selis.** { kotlinx.serialization.KSerializer serializer(...); }
