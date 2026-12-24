# Gson reflection models: encrypted OAuth credentials, saved chats, enums
-keep class app.prism.data.security.StoredOAuth { *; }
-keep class app.prism.data.store.PersistedLane { *; }
-keep class app.prism.data.store.PersistedTurn { *; }
-keep class app.prism.data.store.PersistedChat { *; }
-keep class app.prism.core.model.LaneStatus { *; }
-keep class app.prism.core.model.ProviderId { *; }
-keep class app.prism.core.model.AuthMethod { *; }

# Keep generic signatures for Gson generics (TypeToken / List)
-keepattributes Signature, InnerClasses, EnclosingMethod, RuntimeVisibleAnnotations

# OkHttp / Okio
-dontwarn okhttp3.**
-dontwarn okio.**
