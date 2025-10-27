# Quick Fix for Icon Issue

The app currently needs launcher icons to build successfully. Here are 3 solutions:

## Solution 1: Use Android Studio Image Asset Tool (Recommended)

1. Open the project in Android Studio
2. Right-click on `res` folder
3. Select **New → Image Asset**
4. Choose **Launcher Icons (Adaptive and Legacy)**
5. Select an icon or clipart (or use default)
6. Click **Next** → **Finish**

This will automatically generate all required icon sizes.

## Solution 2: Use the Python Script

If you have Python and PIL/Pillow installed:

```bash
cd /Users/jatin/Documents/movenet4mobileandroid
python3 create_icons.py
```

If you don't have Pillow:
```bash
pip3 install Pillow
python3 create_icons.py
```

## Solution 3: Temporary Workaround (Quick Build)

Delete the adaptive icon files temporarily:

```bash
cd /Users/jatin/Documents/movenet4mobileandroid
rm -rf app/src/main/res/mipmap-anydpi-v26/
```

Then build again. The app will use the fallback drawable icons.

## After Fixing

Once icons are in place, build the app:

```bash
./gradlew clean assembleDebug
```

Or just click **Build → Make Project** in Android Studio.

