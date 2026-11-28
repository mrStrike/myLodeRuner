# Keep game state and models for JSON serialization
-keep class com.example.myloderuner.game.models.** { *; }
-keepclassmembers enum com.example.myloderuner.game.models.** { *; }

# Compose Optimization Rules
-keepclassmembers class * {
    @androidx.compose.runtime.Composable *;
}
