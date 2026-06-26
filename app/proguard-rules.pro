# ── App models (serialized from JSON assets) ────────────────────────────────
-keep class com.learnlab.g.domain.model.** { *; }
-keepattributes *Annotation*, InnerClasses, Signature, RuntimeVisibleAnnotations

# ── kotlinx.serialization ────────────────────────────────────────────────────
# Keep the generated serializers and the `serializer()` accessors R8 can't see
# through. Without these, decodeFromString crashes only in the release build.
-dontwarn kotlinx.serialization.**
-keepclassmembers @kotlinx.serialization.Serializable class ** {
    *** Companion;
    *** serializer(...);
}
-keep,includedescriptorclasses class com.learnlab.g.**$$serializer { *; }
-keepclassmembers class com.learnlab.g.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# Hilt generates its own keep rules; nothing extra needed here.
