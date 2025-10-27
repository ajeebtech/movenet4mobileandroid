# MoveNet Pose Tracking Android App

A Kotlin Android application that performs real-time pose tracking using Google's MoveNet model from TensorFlow Lite. The app uses on-device inference for privacy and performance.

## Features

- ✅ Real-time pose detection using device camera
- ✅ On-device inference with TensorFlow Lite
- ✅ Visual skeleton overlay showing detected keypoints
- ✅ FPS and inference time metrics
- ✅ Support for both MoveNet Lightning and Thunder models
- ✅ 17 body keypoints detection (nose, eyes, ears, shoulders, elbows, wrists, hips, knees, ankles)

## Prerequisites

- Android Studio Hedgehog (2023.1.1) or newer
- Android SDK API 24 or higher
- Physical Android device or emulator with camera support
- Minimum Android version: 7.0 (Nougat)
- Target Android version: 14.0

## Setup Instructions

### 1. Clone the Repository

```bash
cd /Users/jatin/Documents/movenet4mobileandroid
```

### 2. Download MoveNet Model

You need to download the MoveNet TensorFlow Lite model file and add it to your project:

**Option A: MoveNet Lightning (Faster, recommended for real-time)**
```bash
# Create assets directory
mkdir -p app/src/main/assets

# Download MoveNet Lightning model
curl -L "https://tfhub.dev/google/lite-model/movenet/singlepose/lightning/tflite/int8/4?lite-format=tflite" \
  -o app/src/main/assets/movenet_lightning.tflite
```

**Option B: MoveNet Thunder (More accurate, slower)**
```bash
# Create assets directory (if not already created)
mkdir -p app/src/main/assets

# Download MoveNet Thunder model
curl -L "https://tfhub.dev/google/lite-model/movenet/singlepose/thunder/tflite/int8/4?lite-format=tflite" \
  -o app/src/main/assets/movenet_thunder.tflite
```

### 3. Open Project in Android Studio

1. Launch Android Studio
2. Select "Open an Existing Project"
3. Navigate to `/Users/jatin/Documents/movenet4mobileandroid`
4. Click "OK"

### 4. Sync Gradle

Android Studio should automatically start syncing Gradle. If not:
- Click "File" → "Sync Project with Gradle Files"
- Wait for the sync to complete

### 5. Run the App

1. Connect your Android device via USB or start an emulator
2. Enable USB debugging on your device (Settings → Developer Options)
3. Click the "Run" button (green triangle) in Android Studio
4. Select your device from the list
5. Grant camera permissions when prompted

## Project Structure

```
movenet4mobileandroid/
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/example/movenetposetracking/
│   │   │   │   ├── MainActivity.kt           # Main activity with camera handling
│   │   │   │   ├── MoveNetPoseDetector.kt    # TensorFlow Lite model wrapper
│   │   │   │   ├── PoseOverlayView.kt        # Custom view for drawing pose
│   │   │   │   ├── Person.kt                 # Data classes for pose data
│   │   │   │   └── ModelType.kt              # Model configuration
│   │   │   ├── res/
│   │   │   │   ├── layout/
│   │   │   │   │   └── activity_main.xml     # Main UI layout
│   │   │   │   ├── values/
│   │   │   │   │   ├── strings.xml
│   │   │   │   │   ├── colors.xml
│   │   │   │   │   └── themes.xml
│   │   │   ├── assets/
│   │   │   │   └── movenet_lightning.tflite  # Model file (you download this)
│   │   │   └── AndroidManifest.xml
│   │   └── build.gradle
│   └── build.gradle
├── build.gradle
└── settings.gradle
```

## Key Components

### MoveNetPoseDetector
The main class that handles TensorFlow Lite model inference:
- Loads the MoveNet model
- Preprocesses camera frames
- Runs inference
- Post-processes output to extract keypoints

### PoseOverlayView
Custom View that draws the detected pose:
- Renders 17 keypoints as circles
- Draws skeleton lines connecting keypoints
- Scales coordinates to match screen size

### MainActivity
Manages the app lifecycle:
- Handles camera permissions
- Sets up CameraX preview and analysis
- Coordinates between camera and pose detector
- Updates UI with detection results

## Model Information

### MoveNet Lightning
- **Input Size**: 192x192
- **Speed**: ~30-40 FPS on modern devices
- **Use Case**: Real-time applications

### MoveNet Thunder
- **Input Size**: 256x256
- **Speed**: ~15-20 FPS on modern devices
- **Use Case**: Higher accuracy requirements

### Body Keypoints (17 total)
1. Nose
2. Left Eye
3. Right Eye
4. Left Ear
5. Right Ear
6. Left Shoulder
7. Right Shoulder
8. Left Elbow
9. Right Elbow
10. Left Wrist
11. Right Wrist
12. Left Hip
13. Right Hip
14. Left Knee
15. Right Knee
16. Left Ankle
17. Right Ankle

## Dependencies

- **TensorFlow Lite**: 2.14.0
- **CameraX**: 1.3.0
- **Kotlin**: 1.9.20
- **AndroidX Core**: 1.12.0
- **Material Components**: 1.10.0

## Permissions

The app requires the following permissions:
- `CAMERA`: Required for accessing device camera

## Performance Tips

1. **Use Lightning model** for better real-time performance
2. **Reduce preview resolution** if experiencing lag
3. **Test on physical device** rather than emulator for accurate performance
4. **Ensure good lighting** for better detection accuracy

## Troubleshooting

### Model Not Found Error
- Ensure you've downloaded the model file to `app/src/main/assets/`
- Verify the filename matches exactly: `movenet_lightning.tflite` or `movenet_thunder.tflite`

### Camera Permission Denied
- Go to Settings → Apps → MoveNet Pose Tracking → Permissions
- Enable Camera permission

### Low FPS
- Try using the Lightning model instead of Thunder
- Close other apps running in the background
- Ensure your device isn't in power-saving mode

### Gradle Sync Issues
```bash
# Clean and rebuild
./gradlew clean
./gradlew build
```

## Switching Between Models

To switch from Lightning to Thunder model (or vice versa), modify `MainActivity.kt`:

```kotlin
// Change this line in onCreate()
poseDetector = MoveNetPoseDetector(
    context = this,
    modelType = ModelType.Thunder,  // or ModelType.Lightning
    listener = object : MoveNetPoseDetector.DetectorListener { ... }
)
```

## Customization

### Change Keypoint Colors
Edit `PoseOverlayView.kt`:
```kotlin
private val keypointPaint = Paint().apply {
    color = Color.GREEN  // Change to your preferred color
    style = Paint.Style.FILL
    strokeWidth = 8f
}
```

### Adjust Confidence Threshold
Edit `MoveNetPoseDetector.kt`:
```kotlin
private val minConfidence = 0.3f  // Adjust between 0.0 and 1.0
```

## Known Limitations

- Single person detection only (MoveNet is designed for one person)
- Requires good lighting for optimal performance
- Performance varies based on device capabilities
- Front-facing poses work best

## Resources

- [MoveNet Overview](https://www.tensorflow.org/hub/tutorials/movenet)
- [TensorFlow Lite Documentation](https://www.tensorflow.org/lite)
- [CameraX Documentation](https://developer.android.com/training/camerax)

## License

This project is open source and available under the MIT License.

## Credits

- MoveNet model by Google TensorFlow
- Built with TensorFlow Lite
- Camera functionality using CameraX

## Contributing

Feel free to submit issues, fork the repository, and create pull requests for any improvements.

