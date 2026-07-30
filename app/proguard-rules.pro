# Content model classes are (de)serialized by field name via org.json — keep
# their field names intact through R8 so JSON parsing doesn't silently break.
-keepclassmembers class com.sunnah365.learn.data.** {
    <fields>;
}
