#!/usr/bin/env python3
"""Generate Android launcher icons from source logo."""
from PIL import Image
import os

SRC = "/var/minis/attachments/uploads/1000099415.jpg"
BASE = "/root/KeyPulse/app/src/main/res"

# Densities for legacy mipmap (launcher icons)
DENSITIES = {
    "mipmap-mdpi": 48,
    "mipmap-hdpi": 72,
    "mipmap-xhdpi": 96,
    "mipmap-xxhdpi": 144,
    "mipmap-xxxhdpi": 192,
}

def generate_legacy(src, out_dir, size):
    os.makedirs(out_dir, exist_ok=True)
    img = Image.open(src).convert("RGBA")
    img = img.resize((size, size), Image.LANCZOS)
    # ic_launcher
    img.save(os.path.join(out_dir, "ic_launcher.png"), "PNG")
    # ic_launcher_round (same for now)
    img.save(os.path.join(out_dir, "ic_launcher_round.png"), "PNG")
    print(f"  {out_dir}: {size}x{size}")

def generate_adaptive_foreground(src, out_dir, size=108):
    """Create adaptive icon foreground with safe zone."""
    os.makedirs(out_dir, exist_ok=True)
    img = Image.open(src).convert("RGBA")
    # Scale to fit within safe zone (66dp of 108dp canvas)
    # For 108x108 dp at xxxhdpi = 108*4 = 432px
    canvas = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    # Place logo centered, scaled to ~72% of canvas (safe zone)
    logo_size = int(size * 0.72)
    logo = img.resize((logo_size, logo_size), Image.LANCZOS)
    offset = (size - logo_size) // 2
    canvas.paste(logo, (offset, offset), logo)
    canvas.save(os.path.join(out_dir, "ic_launcher_foreground.png"), "PNG")
    print(f"  {out_dir}: foreground {size}x{size}")

def write_adaptive_xml(out_dir, name, foreground_ref, background_ref="@mipmap/ic_launcher_background"):
    os.makedirs(out_dir, exist_ok=True)
    xml = f'''<?xml version="1.0" encoding="utf-8"?>
<adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">
    <background android:drawable="{background_ref}" />
    <foreground android:drawable="{foreground_ref}" />
</adaptive-icon>
'''
    with open(os.path.join(out_dir, name), "w") as f:
        f.write(xml)
    print(f"  {out_dir}/{name}")

def write_background_xml(out_dir, name, color="#0B0C10"):
    os.makedirs(out_dir, exist_ok=True)
    xml = f'''<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="rectangle">
    <solid android:color="{color}" />
</shape>
'''
    with open(os.path.join(out_dir, name), "w") as f:
        f.write(xml)
    print(f"  {out_dir}/{name}")

def main():
    print("Generating legacy icons...")
    for folder, size in DENSITIES.items():
        generate_legacy(SRC, f"{BASE}/{folder}", size)

    print("\nGenerating adaptive icon resources...")
    # Foreground bitmap in anydpi-v26
    generate_adaptive_foreground(SRC, f"{BASE}/mipmap-anydpi-v26", 108)

    # Background color XML
    write_background_xml(f"{BASE}/mipmap-anydpi-v26", "ic_launcher_background.xml", "#0B0C10")

    # Adaptive icon XML
    write_adaptive_xml(f"{BASE}/mipmap-anydpi-v26", "ic_launcher.xml", "@mipmap/ic_launcher_foreground")
    write_adaptive_xml(f"{BASE}/mipmap-anydpi-v26", "ic_launcher_round.xml", "@mipmap/ic_launcher_foreground")

    print("\nDone!")

if __name__ == "__main__":
    main()
