#!/usr/bin/env python3
"""
Simple script to create placeholder launcher icons for the Android app.
Run this if you don't have Android Studio's Image Asset tool available.
"""

from PIL import Image, ImageDraw
import os

# Icon sizes for different densities
ICON_SIZES = {
    'mdpi': 48,
    'hdpi': 72,
    'xhdpi': 96,
    'xxhdpi': 144,
    'xxxhdpi': 192
}

# Color for the icon (purple)
BG_COLOR = (98, 0, 238)  # Purple
FG_COLOR = (255, 255, 255)  # White

def create_icon(size, output_path):
    """Create a simple launcher icon"""
    # Create image with purple background
    img = Image.new('RGBA', (size, size), BG_COLOR + (255,))
    draw = ImageDraw.Draw(img)
    
    # Draw a simple person-like figure (circle for head, rectangles for body)
    padding = size // 6
    
    # Head (circle)
    head_radius = size // 6
    head_center = size // 2
    head_top = padding + head_radius
    draw.ellipse([
        head_center - head_radius, head_top - head_radius,
        head_center + head_radius, head_top + head_radius
    ], fill=FG_COLOR)
    
    # Body (rectangle)
    body_width = size // 3
    body_height = size // 3
    body_top = head_top + head_radius + padding // 2
    draw.rectangle([
        head_center - body_width // 2, body_top,
        head_center + body_width // 2, body_top + body_height
    ], fill=FG_COLOR)
    
    # Save the icon
    img.save(output_path, 'PNG')
    print(f"Created: {output_path}")

def main():
    """Generate all icon sizes"""
    base_path = "app/src/main/res"
    
    # Create icons for each density
    for density, size in ICON_SIZES.items():
        dir_path = os.path.join(base_path, f"mipmap-{density}")
        os.makedirs(dir_path, exist_ok=True)
        
        # Create launcher icon
        icon_path = os.path.join(dir_path, "ic_launcher.png")
        create_icon(size, icon_path)
        
        # Create round launcher icon (same as regular for simplicity)
        round_icon_path = os.path.join(dir_path, "ic_launcher_round.png")
        create_icon(size, round_icon_path)
    
    print("\n✓ All launcher icons created successfully!")
    print("You can now build the app in Android Studio.")

if __name__ == "__main__":
    try:
        main()
    except ImportError:
        print("Error: PIL (Pillow) is required to run this script.")
        print("Install it with: pip3 install Pillow")
        print("\nAlternatively, use Android Studio's Image Asset tool:")
        print("  Right-click res → New → Image Asset → Launcher Icons")

