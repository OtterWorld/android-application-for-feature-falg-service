# These rules will be applied to the consumers of this library
-keepattributes *Annotation*, InnerClasses
-keep class com.featureflag.sdk.FeatureFlagClient { *; }
-keep class com.featureflag.sdk.model.** { *; }
