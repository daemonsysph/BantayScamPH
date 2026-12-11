"""Resize the Gemini-generated icon into all deliverables the app + Play need.

Source: 2048x2048 JPEG (full-bleed, dark background).
Outputs:
  examples/icon-512.png       -> Play 512x512 store icon
  examples/icon-1024.png      -> 1024 master
  app/src/main/res/drawable/ic_launcher_foreground.png  (432 adaptive fg)
  app/src/main/res/drawable/ic_launcher_background.png  (solid dark, 432)
  app/src/main/res/mipmap-{mdpi,hdpi,xhdpi,xxhdpi,xxxhdpi}/ic_launcher.png
"""
import os

from PIL import Image

SRC = r"C:\Users\haxxor\Downloads\Bantayscam-ph.jpeg"
ROOT = r"C:\Users\haxxor\Documents\prog\android\bantayscam-ph"
EX = os.path.join(ROOT, "examples")
RES = os.path.join(ROOT, "app", "src", "main", "res")

DARK = (19, 22, 27)


def load_square():
    im = Image.open(SRC).convert("RGB")
    w, h = im.size
    s = min(w, h)
    left = (w - s) // 2
    top = (h - s) // 2
    return im.crop((left, top, left + s, top + s))


def main():
    im = load_square()

    # Store/master sizes.
    im.resize((1024, 1024), Image.LANCZOS).save(os.path.join(EX, "icon-1024.png"))
    im.resize((512, 512), Image.LANCZOS).save(os.path.join(EX, "icon-512.png"))

    # Adaptive layers (108dp canvas -> 432px at xxxhdpi).
    im.resize((432, 432), Image.LANCZOS).convert("RGBA").save(
        os.path.join(RES, "drawable", "ic_launcher_foreground.png")
    )
    Image.new("RGBA", (432, 432), DARK + (255,)).save(
        os.path.join(RES, "drawable", "ic_launcher_background.png")
    )

    # Legacy density bitmaps (48dp base, scaled per bucket).
    px = {"mdpi": 48, "hdpi": 72, "xhdpi": 96, "xxhdpi": 144, "xxxhdpi": 192}
    for d, p in px.items():
        folder = os.path.join(RES, f"mipmap-{d}")
        os.makedirs(folder, exist_ok=True)
        im.resize((p, p), Image.LANCZOS).save(os.path.join(folder, "ic_launcher.png"))

    print("wrote 1024/512, adaptive layers, and legacy mipmaps")


if __name__ == "__main__":
    main()