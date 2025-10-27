# Local Development Setup

This guide helps you set up the project for local development.

## Initial Setup (First Time)

### 1. Download the MoveNet Model

**Required!** The app won't work without the model file.

```bash
# Run the download script
./download_model.sh

# Or manually download Lightning model:
mkdir -p app/src/main/assets
curl -L "https://tfhub.dev/google/lite-model/movenet/singlepose/lightning/tflite/int8/4?lite-format=tflite" \
  -o app/src/main/assets/movenet_lightning.tflite
```

### 2. Verify Project Structure

Your project should look like this:

```
movenet4mobileandroid/
├── app/
│   ├── src/main/
│   │   ├── assets/
│   │   │   └── movenet_lightning.tflite  ← Must be present!
│   │   ├── java/com/example/movenetposetracking/
│   │   └── res/
│   └── build.gradle
├── build.gradle
├── settings.gradle
└── README.md
```

### 3. Gradle Sync

When you first open the project in Android Studio:

1. Android Studio will prompt to sync Gradle
2. Click "Sync Now"
3. Wait for dependencies to download (may take a few minutes)

If sync fails:
```bash
./gradlew clean
./gradlew build --refresh-dependencies
```

## Building the App

### Command Line

```bash
# Debug build
./gradlew assembleDebug

# Release build
./gradlew assembleRelease

# Install on connected device
./gradlew installDebug
```

### Android Studio

1. Click Build → Make Project (⌘F9 on Mac)
2. Click Run → Run 'app' (⌃R on Mac)

## Running on Device

### Physical Device (Recommended)

1. Enable Developer Options:
   - Settings → About Phone
   - Tap "Build Number" 7 times
   
2. Enable USB Debugging:
   - Settings → Developer Options
   - Enable "USB Debugging"

3. Connect via USB and select device in Android Studio

### Emulator

1. Tools → Device Manager
2. Create Virtual Device
3. Select a device with API 24+ and camera support
4. Click Run

**Note**: Performance on emulator will be slower than real device.

## Development Tips

### Hot Reload

Android Studio doesn't support hot reload like some frameworks, but you can:
- Use "Apply Changes" (⌃⌘R on Mac) for quick UI updates
- Full rebuild needed for model changes

### Debugging

Enable verbose logging in `MoveNetPoseDetector.kt`:

```kotlin
companion object {
    private const val TAG = "MoveNetPoseDetector"
    private const val DEBUG = true  // Add this
}

// Then add debug logs:
if (DEBUG) Log.d(TAG, "Inference time: $lastInferenceTimeMs ms")
```

### Performance Profiling

1. Run → Profile 'app'
2. Check CPU, Memory, and Camera usage
3. Use "Method Tracing" to find bottlenecks

## Common Issues

### Issue: "Model file not found"
**Solution**: Run `./download_model.sh` or verify file exists at `app/src/main/assets/movenet_lightning.tflite`

### Issue: Gradle sync fails
**Solution**: 
```bash
rm -rf .gradle
./gradlew clean
./gradlew build --refresh-dependencies
```

### Issue: Camera not working
**Solution**: Check camera permissions in AndroidManifest.xml and request at runtime

### Issue: Low FPS on device
**Solution**: 
- Use Lightning model (not Thunder)
- Reduce camera preview resolution
- Close background apps
- Test on newer device

## Testing Changes

### Test on Multiple Devices

Test on at least:
- Low-end device (to check performance)
- High-end device (to ensure no issues)
- Different Android versions (API 24-34)

### Test Different Scenarios

- Different lighting conditions
- Different poses (standing, sitting, arms up, etc.)
- Multiple people in frame (should detect one)
- No person in frame

## Code Style

This project follows Kotlin coding conventions:
- Use camelCase for variables and functions
- Use PascalCase for classes
- Use meaningful variable names
- Add comments for complex logic

## Git Workflow

```bash
# Create a feature branch
git checkout -b feature/my-feature

# Make changes and commit
git add .
git commit -m "Add feature X"

# Push to remote
git push origin feature/my-feature
```

## Resources

- [Android Developer Guide](https://developer.android.com/)
- [Kotlin Documentation](https://kotlinlang.org/docs/)
- [TensorFlow Lite Guide](https://www.tensorflow.org/lite/guide)
- [CameraX Documentation](https://developer.android.com/training/camerax)

## Need Help?

Check the main [README.md](README.md) for more information or open an issue on GitHub.

