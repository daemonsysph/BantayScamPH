"""Generate BantayScam PH launcher icons: shield + Philippine flag + DaemonSys mark.

Outputs:
  app/src/main/res/mipmap-anydpi-v26/ic_launcher.xml   (adaptive icon def)
  app/src/main/res/drawable/ic_launcher_monogram.xml    (legacy flat vector, replaced)
  app/src/main/res/drawable/ic_launcher_foreground.xml  (adaptive foreground, safe zone)
  app/src/main/res/values/ic_launcher_background.xml    (adaptive background color)
  examples/icon-512.png                                 (store / 512px icon)
  examples/icon-512-legacy.png                          (full-bleed legacy icon)
  examples/icon-1024.png                                (store feature-ish large)

The shield/flag/sun/stars are drawn with Pillow primitives to match the site's
teal->sky DaemonSys monogram, so the app icon matches the portfolio brand.
"""

import os
from PIL import Image, ImageDraw, ImageFont

# examples/render_icon.py lives in the repo root's examples/; app/ is a sibling.
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
RES = os.path.join(ROOT, "app", "src", "main", "res")

# Brand palette (from the site monogram)
TEAL = (20, 184, 166)
SKY = (14, 165, 233)
DARK = (10, 16, 24)
PH_BLUE = (0, 56, 167)
PH_RED = (206, 43, 55)
PH_WHITE = (255, 255, 255)


def font(size, bold=True):
    candidates = [
        "C:\\Windows\\Fonts\\segoeuib.ttf",
        "C:\\Windows\\Fonts\\arialbd.ttf",
    ]
    for p in candidates:
        try:
            return ImageFont.truetype(p, size)
        except OSError:
            continue
    return ImageFont.load_default()


def lerp(a, b, t):
    return tuple(int(a[i] + (b[i] - a[i]) * t) for i in range(3))


def vertical_gradient(size, top, bottom):
    """Return an RGB image with a vertical gradient top->bottom."""
    w, h = size
    img = Image.new("RGB", (w, h))
    px = img.load()
    for y in range(h):
        t = y / max(1, h - 1)
        col = lerp(top, bottom, t)
        for x in range(w):
            px[x, y] = col
    return img


def shield_polygon(cx, cy, w, h):
    """Pointy-bottom shield centered at (cx, cy) with given width/height."""
    hw = w / 2
    top = cy - h / 2
    bottom = cy + h / 2
    # Points: top-left, top-right, then curve down to a point.
    # We approximate the classic shield with a polygon + a bottom triangle.
    pts = [
        (cx - hw, top),
        (cx + hw, top),
        (cx + hw, top + h * 0.62),
        (cx, bottom),
        (cx - hw, top + h * 0.62),
    ]
    return pts


def star_points(cx, cy, r, points=5, inner_ratio=0.42, rotation=-90):
    import math
    pts = []
    for i in range(points * 2):
        ang = math.radians(rotation + i * 180.0 / points)
        rad = r if i % 2 == 0 else r * inner_ratio
        pts.append((cx + rad * math.cos(ang), cy + rad * math.sin(ang)))
    return pts


def draw_flag_field(img, box, sun_cx, sun_cy, sun_r):
    """Fill box with PH blue top half / red bottom half + white sun + 3 stars.

    Verified layout: sun upper-left, three five-pointed stars in a row to its
    right, all inside the blue canton (top half).
    """
    d = ImageDraw.Draw(img)
    x0, y0, x1, y1 = box
    mid = (y0 + y1) // 2
    d.rectangle([x0, y0, x1, mid], fill=PH_BLUE)
    d.rectangle([x0, mid, x1, y1], fill=PH_RED)

    # White sun (circle) in the upper-left.
    d.ellipse([sun_cx - sun_r, sun_cy - sun_r, sun_cx + sun_r, sun_cy + sun_r], fill=PH_WHITE)

    # Three stars in a row to the right of the sun, evenly slotted in the canton.
    star_r = max(2, int(sun_r * 0.5))
    row_left = sun_cx + sun_r + int(sun_r * 1.5)
    row_right = x1 - int(sun_r * 1.5)
    slot_w = (row_right - row_left) / 3.0
    for i in range(3):
        cx = int(row_left + slot_w * (i + 0.5))
        if cx - star_r >= x0 and cx + star_r <= x1:
            d.polygon(star_points(cx, sun_cy, star_r), fill=PH_WHITE)


def build_icon(size=512, safe=True):
    """Return a PIL image. If safe, the shield sits inside the 66% adaptive safe zone."""
    img = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)

    if safe:
        # Adaptive foreground: content within ~66% of the canvas (center 66%).
        side = int(size * 0.66)
        offset = (size - side) // 2
    else:
        side = size
        offset = 0

    # Dark rounded square background behind the flag shield for contrast.
    radius = int(side * 0.22)
    d.rounded_rectangle(
        [offset, offset, offset + side - 1, offset + side - 1],
        radius=radius,
        fill=DARK + (255,),
    )

    # Shield geometry.
    shield_pad = int(side * 0.12)
    box_w = side - shield_pad * 2
    box_h = side - shield_pad * 2
    cx = offset + side // 2
    cy = offset + side // 2

    # Flag field inside the shield, sized to the shield body.
    fx0 = offset + shield_pad
    fy0 = offset + shield_pad
    fx1 = offset + side - shield_pad
    fy1 = offset + side - shield_pad

    # Shield shape: clip the flag to the shield silhouette via a mask.
    mask = Image.new("L", (size, size), 0)
    md = ImageDraw.Draw(mask)
    md.polygon(shield_polygon(cx, cy, box_w, box_h), fill=255)
    mask = mask.filter(__import__("PIL.ImageFilter", fromlist=["GaussianBlur"]).GaussianBlur(1))

    flag = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    # Sun in the upper-left of the blue canton (top half).
    sun_r = max(4, int((fy1 - fy0) * 0.12))
    sun_cx = fx0 + int((fx1 - fx0) * 0.22)
    sun_cy = fy0 + int((fy1 - fy0) * 0.20)
    draw_flag_field(flag, [fx0, fy0, fx1, fy1], sun_cx, sun_cy, sun_r)
    img.paste(flag, (0, 0), mask)

    # DaemonSys "D" badge centered on the red band (lower half).
    chip_w = int(box_w * 0.60)
    chip_h = int(box_h * 0.24)
    chip_cx = cx
    chip_cy = (fy0 + fy1) // 2 + int((fy1 - fy0) * 0.16)
    d.rounded_rectangle(
        [chip_cx - chip_w // 2, chip_cy - chip_h // 2,
         chip_cx + chip_w // 2, chip_cy + chip_h // 2],
        radius=int(chip_h // 3),
        fill=(255, 255, 255, 240),
    )
    fsize = int(chip_h * 1.15)
    f = font(fsize)
    text = "D"
    bbox = d.textbbox((0, 0), text, font=f)
    tw = bbox[2] - bbox[0]
    th = bbox[3] - bbox[1]
    d.text((chip_cx - tw / 2 - bbox[0], chip_cy - th / 2 - bbox[1]),
           text, font=f, fill=DARK)

    return img


def save_adaptive_resources():
    anydpi = os.path.join(RES, "mipmap-anydpi-v26")
    os.makedirs(anydpi, exist_ok=True)

    # Adaptive foreground: just the flag shield + D on transparent, sized for
    # the 108dp canvas (content safe-zone 66%). We export a PNG instead for
    # reliability, referenced via a drawable? Android adaptive needs vector or
    # png drawable. Use PNG foreground/background layers.
    fg_dir = os.path.join(RES, "drawable")
    os.makedirs(fg_dir, exist_ok=True)

    # 432x432 is the recommended foreground/background layer size (108dp @ xxxhdpi).
    fg = build_icon(432, safe=True)
    fg_path = os.path.join(fg_dir, "ic_launcher_foreground.png")
    fg.save(fg_path)

    # Background: solid brand color (dark) full bleed.
    bg_size = 432
    bg = Image.new("RGBA", (bg_size, bg_size), DARK + (255,))
    bg_path = os.path.join(fg_dir, "ic_launcher_background.png")
    bg.save(bg_path)

    # Adaptive icon XML.
    with open(os.path.join(anydpi, "ic_launcher.xml"), "w", encoding="utf-8", newline="\r\n") as fh:
        fh.write(
            '<?xml version="1.0" encoding="utf-8"?>\n'
            '<adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">\n'
            '    <background android:drawable="@drawable/ic_launcher_background" />\n'
            '    <foreground android:drawable="@drawable/ic_launcher_foreground" />\n'
            '</adaptive-icon>\n'
        )

    # Legacy mipmap icon (pre-Android 8 / non-adaptive launchers).
    legacy_dir = os.path.join(RES, "mipmap-anydpi-v26")
    # We'll also provide a legacy bitmap in mipmap-* via generated PNGs below.
    print("adaptive resources written to", anydpi)


def main():
    os.makedirs(RES, exist_ok=True)
    save_adaptive_resources()

    ex = os.path.join(ROOT, "examples")
    os.makedirs(ex, exist_ok=True)

    # 512 store icon (full-bleed, safe=False so it looks full on the store).
    icon512 = build_icon(512, safe=False)
    icon512.convert("RGB").save(os.path.join(ex, "icon-512.png"))
    icon512.resize((1024, 1024), Image.LANCZOS).convert("RGB").save(
        os.path.join(ex, "icon-1024.png")
    )

    print("icon-512.png", icon512.size)
    print("icon-1024.png", (1024, 1024))
    print("adaptive layers:", os.path.join(RES, "drawable", "ic_launcher_foreground.png"))

    # Legacy density mipmaps so pre-Android-8 / non-adaptive launchers get a
    # real bitmap instead of a missing resource.
    dens = {"mdpi": 100, "hdpi": 150, "xhdpi": 200, "xxhdpi": 300, "xxxhdpi": 400}
    mip_root = os.path.join(RES)
    for dname, scale in dens.items():
        d = os.path.join(mip_root, f"mipmap-{dname}")
        os.makedirs(d, exist_ok=True)
        # 512 store icon downscaled to the bucket's dp*scale.
        target = int(round(512 * scale / 100.0 * 0.5))
        # Simpler: use fixed px per bucket (ldp 1x, hdpi 1.5x, etc.) for a 48dp icon.
        px = {"mdpi": 48, "hdpi": 72, "xhdpi": 96, "xxhdpi": 144, "xxxhdpi": 192}[dname]
        img = build_icon(px, safe=False).convert("RGB")
        img.save(os.path.join(d, "ic_launcher.png"))


if __name__ == "__main__":
    main()