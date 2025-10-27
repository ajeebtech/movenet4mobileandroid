# Quick Start Guide

Get the MoveNet Pose Tracking app running in 5 minutes!

## Step 1: Download the Model (Required!)

Run this script to download the MoveNet model:

```bash
cd /Users/jatin/Documents/movenet4mobileandroid
./download_model.sh
```

Choose option 1 (Lightning) for faster real-time performance.

## Step 2: Open in Android Studio

1. Open Android Studio
2. File → Open → Select this folder
3. Wait for Gradle sync to complete

## Step 3: Run

1. Connect your Android device via USB
2. Click the green "Run" button (▶️)
3. Grant camera permission when prompted
4. Point camera at a person to see pose tracking!

## That's it! 🎉

### What You'll See

- Real-time camera preview
- Green dots on detected body keypoints
- Yellow lines connecting keypoints (skeleton)
- Inference time and FPS at the bottom

### Tips

- Stand 2-3 meters from the camera for best results
- Ensure good lighting
- Face the camera directly
- The app works best with one person in frame

### Troubleshooting

**App crashes on startup?**
- Make sure you downloaded the model file (Step 1)
- Check that the file is in `app/src/main/assets/movenet_lightning.tflite`

**Low FPS?**
- You're already using the fastest model (Lightning)
- Close other apps
- Try on a newer device

**Can't grant camera permission?**
- Settings → Apps → MoveNet Pose Tracking → Permissions → Enable Camera

Need more help? Check the full [README.md](README.md)

