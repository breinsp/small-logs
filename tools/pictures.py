"""Turn the pictures taken by ./gradlew runClientGameTest into the files the README and web page use.

Writes docs/images/*.webp, docs/images/icons/*.png, the social preview and the mod's icon. Needs
ImageMagick ("magick" on PATH).

  python tools/pictures.py [folder with the screenshots]
"""
import os, subprocess, sys

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
SHOTS = os.path.join(ROOT, "build", "run", "clientGameTest", "screenshots")
IMAGES = os.path.join(ROOT, "docs", "images")
WIDTH = 1600  # the pictures are taken at 2560 x 1440 and scaled down, which smooths the edges
# as in IconSheet.java, which draws them at GUI scale 6, 20 GUI pixels apart, 4 in a row
ICONS = ["spruce_log", "small_logs", "small_log", "fence", "wheat_seeds", "dirt",
         "sod_roof", "sod_roof_stairs", "sod_roof_slab", "stonecutter", "crafting_table", "iron_axe"]
SCALE, CELL, MARGIN = 6, 20, 2


def magick(*args):
    subprocess.run(["magick", *map(str, args)], check=True)


def main():
    shots = sys.argv[1] if len(sys.argv) > 1 else SHOTS
    os.makedirs(os.path.join(IMAGES, "icons"), exist_ok=True)
    for file in sorted(os.listdir(shots)):
        name, extension = os.path.splitext(file)
        source = os.path.join(shots, file)
        if extension != ".png":
            continue
        if name == "icons":
            for i, icon in enumerate(ICONS):
                x, y = ((MARGIN + CELL * k) * SCALE for k in (i % 4, i // 4))
                magick(source, "-crop", f"{16 * SCALE}x{16 * SCALE}+{x}+{y}", "+repage", "-alpha", "set", "-fuzz", "12%",
                       "-transparent", "#ff00ff", os.path.join(IMAGES, "icons", icon + ".png"))
            continue
        magick(source, "-resize", WIDTH, "-quality", 84, os.path.join(IMAGES, name + ".webp"))
        if name == "day":
            magick(source, "-resize", "1200x630^", "-gravity", "center", "-extent", "1200x630", "-quality", 86,
                   os.path.join(IMAGES, "social.jpg"))
    icon = os.path.join(IMAGES, "icons", "small_logs.png")
    if os.path.exists(icon):
        magick(icon, "-filter", "point", "-resize", "128x128", "-strip",
               os.path.join(ROOT, "src", "main", "resources", "assets", "smalllogs", "icon.png"))
    print("wrote", IMAGES)


if __name__ == "__main__":
    main()
