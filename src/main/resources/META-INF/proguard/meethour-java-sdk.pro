# R8 / ProGuard rules for the Meet Hour Java SDK, applied automatically on Android.

# The java.net.http transport is never used on Android (the SDK picks HttpURLConnection there).
-dontwarn java.net.http.**
-dontwarn go.meethour.io.javasdk.http.JdkHttpTransport

# Loaded by name when java.net.http exists.
-keep class go.meethour.io.javasdk.http.JdkHttpTransport { <init>(long); }

# The 1.0.x request types are serialised to JSON from their field names.
-keep class go.meethour.io.javasdk.types.** { <fields>; }
