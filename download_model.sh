#!/bin/bash

# Script to download MoveNet models for the Android app

echo "MoveNet Model Download Script"
echo "=============================="
echo ""

# Create assets directory if it doesn't exist
mkdir -p app/src/main/assets

echo "Which model would you like to download?"
echo "1) Lightning (Faster, recommended for real-time)"
echo "2) Thunder (More accurate, slower)"
echo "3) Both"
read -p "Enter choice [1-3]: " choice

case $choice in
  1)
    echo "Downloading MoveNet Lightning..."
    curl -L "https://tfhub.dev/google/lite-model/movenet/singlepose/lightning/tflite/int8/4?lite-format=tflite" \
      -o app/src/main/assets/movenet_lightning.tflite
    
    if [ $? -eq 0 ]; then
      echo "✓ Successfully downloaded movenet_lightning.tflite"
    else
      echo "✗ Failed to download Lightning model"
      exit 1
    fi
    ;;
  2)
    echo "Downloading MoveNet Thunder..."
    curl -L "https://tfhub.dev/google/lite-model/movenet/singlepose/thunder/tflite/int8/4?lite-format=tflite" \
      -o app/src/main/assets/movenet_thunder.tflite
    
    if [ $? -eq 0 ]; then
      echo "✓ Successfully downloaded movenet_thunder.tflite"
    else
      echo "✗ Failed to download Thunder model"
      exit 1
    fi
    ;;
  3)
    echo "Downloading MoveNet Lightning..."
    curl -L "https://tfhub.dev/google/lite-model/movenet/singlepose/lightning/tflite/int8/4?lite-format=tflite" \
      -o app/src/main/assets/movenet_lightning.tflite
    
    if [ $? -eq 0 ]; then
      echo "✓ Successfully downloaded movenet_lightning.tflite"
    else
      echo "✗ Failed to download Lightning model"
      exit 1
    fi
    
    echo "Downloading MoveNet Thunder..."
    curl -L "https://tfhub.dev/google/lite-model/movenet/singlepose/thunder/tflite/int8/4?lite-format=tflite" \
      -o app/src/main/assets/movenet_thunder.tflite
    
    if [ $? -eq 0 ]; then
      echo "✓ Successfully downloaded movenet_thunder.tflite"
    else
      echo "✗ Failed to download Thunder model (Lightning was successful)"
      exit 1
    fi
    ;;
  *)
    echo "Invalid choice"
    exit 1
    ;;
esac

echo ""
echo "Model download complete! You can now build and run the app."
echo ""
echo "To change which model is used, edit MainActivity.kt:"
echo "  modelType = ModelType.Lightning  // or ModelType.Thunder"

