-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod
-keep class com.rrb.groupdmission.domain.** { *; }
-keep class com.rrb.groupdmission.data.local.entity.** { *; }
-keepclassmembers class * {
    @kotlinx.serialization.Serializable <fields>;
}
