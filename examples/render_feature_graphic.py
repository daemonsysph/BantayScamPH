from PIL import Image, ImageDraw, ImageFont
import os

ROOT = r"C:\Users\haxxor\Documents\prog\android\bantayscam-ph"
ICON = os.path.join(ROOT, "examples", "icon-512.png")
OUT = os.path.join(ROOT, "dist", "feature-graphik-1024x500.png")

W, H = 1024, 500
MARGIN = 60

NAVY = (11, 16, 24)
WHITE = (255, 255, 255)
MUTED = (170, 178, 192)
TEAL = (20, 184, 166)


def font(size, bold=True):
    cands = [
        r"C:\Windows\Fonts\segoeuib.ttf",
        r"C:\Windows\Fonts\arialbd.ttf",
        r"C:\Windows\Fonts\segoeui.ttf",
        r"C:\Windows\Fonts\arial.ttf",
    ]
    for p in cands:
        try:
            return ImageFont.truetype(p, size)
        except OSError:
            continue
    return ImageFont.load_default()


def fit_font(d, text, start_size, max_w, bold=True):
    size = start_size
    while size > 12:
        f = font(size, bold)
        if d.textlength(text, font=f) <= max_w:
            return f
        size -= 2
    return font(12, bold)


def main():
    img = Image.new("RGB", (W, H), NAVY)
    d = ImageDraw.Draw(img)

    # Left: icon, sized to fit with margins.
    icon_size = 400
    icon = Image.open(ICON).convert("RGB").resize((icon_size, icon_size), Image.LANCZOS)
    ix = MARGIN
    iy = (H - icon_size) // 2
    img.paste(icon, (ix, iy))

    # Right: text column with a hard right margin.
    tx = ix + icon_size + 60
    text_right = W - MARGIN
    max_text_w = text_right - tx

    title = "BantayScam PH"
    tag1 = "Check a Philippine number"
    tag2 = "against the bundled scam list."

    title_f = fit_font(d, title, 80, max_text_w, True)
    tg_f = font(34, False)

    # If taglines overflow, shrink them.
    while d.textlength(tag1, font=tg_f) > max_text_w and tg_f.size > 16:
        tg_f = font(tg_f.size - 2, False)
    while d.textlength(tag2, font=tg_f) > max_text_w and tg_f.size > 16:
        tg_f = font(tg_f.size - 2, False)

    # Vertical centering of the text block.
    title_h = title_f.size + 12
    accent_gap = 18
    tg_gap = 48
    block_h = title_h + accent_gap + 24 + tg_gap + tg_f.size * 2 + 20
    y0 = (H - block_h) // 2

    d.text((tx, y0), title, font=title_f, fill=WHITE)
    accent_y = y0 + title_h + 8
    d.rectangle([tx, accent_y, tx + 120, accent_y + 10], fill=TEAL)
    ty = accent_y + 24
    d.text((tx, ty), tag1, font=tg_f, fill=MUTED)
    d.text((tx, ty + tg_gap - 20), tag2, font=tg_f, fill=MUTED)

    # Safety: verify nothing exceeds the canvas before saving.
    print("text right edge approx:", tx + max(d.textlength(title, font=title_f),
                                           d.textlength(tag1, font=tg_f),
                                           d.textlength(tag2, font=tg_f)))
    img.save(OUT, "PNG")
    print("wrote", OUT, img.size)


if __name__ == "__main__":
    main()