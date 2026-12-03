# ProGuard rules — DocScan Open
# Mantém as classes do Apache POI e do ML Kit que são carregadas por reflexão.
-keep class org.apache.poi.** { *; }
-keep class org.apache.xmlbeans.** { *; }
-keep class com.google.mlkit.vision.text.** { *; }
-dontwarn org.apache.**
-dontwarn org.openxmlformats.**
-dontwarn com.google.mlkit.**
