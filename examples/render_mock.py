from PIL import Image, ImageDraw, ImageFont

W, H = 360, 640
PAD = 20
MOBILE_W = 360
SCREEN_PAD = 24

DARK = False

def theme(dark):
    if dark:
        return {
            "bg": (11, 13, 20), "surface": (20, 23, 34), "text": (232, 234, 240),
            "muted": (162, 168, 184), "rule": (42, 47, 61),
            "primary": (108, 182, 255), "primary_text": (6, 18, 31),
            "caution_bg": (58, 29, 27), "caution_fg": (255, 215, 210),
            "none_bg": (22, 38, 61), "none_fg": (207, 227, 255),
        }
    return {
        "bg": (247, 247, 249), "surface": (255, 255, 255), "text": (20, 22, 28),
        "muted": (91, 96, 112), "rule": (220, 223, 230),
        "primary": (31, 111, 235), "primary_text": (255, 255, 255),
        "caution_bg": (253, 236, 234), "caution_fg": (97, 26, 21),
        "none_bg": (231, 240, 255), "none_fg": (16, 36, 61),
    }

def font(size, bold=False):
    paths = [
        "C\\Windows\\Fonts\\segoui.ttf",
        "C\\Windows\\Fonts\\arial.ttf",
    ]
    if bold:
        paths = ["C\\Windows\\Fonts\\segouiib.ttf", "C\\Windows\\Fonts\\arialbd.ttf"] + paths
    for p in paths:
        try:
            return ImageFont.truetype(p, size)
        except OSError:
            continue
    return ImageFont.load_default()

def wrap(draw, text, fnt, max_w):
    words = text.split()
    lines, cur = [], ""
    for w in words:
        trial = (cur + " " + w).strip()
        if draw.textlength(trial, font=fnt) <= max_w or not cur:
            cur = trial
        else:
            lines.append(cur)
            cur = w
    if cur:
        lines.append(cur)
    return lines

def draw_screen(t, title, subtitle, field_value, button_text, card=None, meta=None):
    img = Image.new("RGB", (W, H), t["bg"])
    d = ImageDraw.Draw(img)

    # phone body
    d.rounded_rectangle([PAD, PAD, W - PAD, H - PAD], radius=26, fill=t["surface"])

    # screen area
    top = PAD + 16
    d.rounded_rectangle([PAD + 12, top, W - PAD - 12, H - PAD - 12], radius=16, fill=t["surface"])

    x0 = PAD + 12 + SCREEN_PAD
    x1 = W - PAD - 12 - SCREEN_PAD
    inner_w = x1 - x0
    y = top + SCREEN_PAD + 8

    # Title
    d.text((x0, y), "BantayScam PH", font=font(26, True), fill=t["text"])
    y += 40

    # Subtitle
    sub = font(14)
    for line in wrap(d, subtitle, sub, inner_w):
        d.text((x0, y), line, font=sub, fill=t["muted"])
        y += 19
    y += 12

    # divider
    d.line([x0, y, x1, y], fill=t["rule"], width=1)
    y += 20

    # field
    field_h = 62
    d.rounded_rectangle([x0, y, x1, y + field_h], radius=12, outline=t["rule"], width=2)
    d.text((x0 + 14, y + 10), "Phone number", font=font(13), fill=t["muted"])
    d.text((x0 + 14, y + 32), field_value, font=font(17), fill=t["text"])
    y += field_h + 18

    # button
    btn_h = 48
    d.rounded_rectangle([x0, y, x1, y + btn_h], radius=12, fill=t["primary"])
    bt = d.textbbox((0, 0), button_text, font=font(17, True))
    tw = bt[2] - bt[0]
    d.text((x0 + (inner_w - tw) / 2, y + (btn_h - (bt[3] - bt[1])) / 2 - bt[1]),
           button_text, font=font(17, True), fill=t["primary_text"])
    y += btn_h + 16

    # result card
    if card:
        lines = []
        # card title + body built by caller via card dict
        cb, cf, title, body_lines, num = card["bg"], card["fg"], card["title"], card["body"], card.get("num")
        # estimate height
        body_f = font(14)
        title_f = font(18, True)
        total_h = 16
        for ln in [title] + body_lines + ([num] if num else []):
            f = title_f if ln == title else body_f
            for wl in wrap(d, ln, f, inner_w - 32):
                total_h += 20 if f is body_f else 26
        total_h += 16
        d.rounded_rectangle([x0, y, x1, y + total_h], radius=16, fill=cb)
        cy = y + 16
        d.text((x0 + 16, cy), title, font=title_f, fill=cf)
        cy += 30
        for ln in body_lines:
            f = body_f
            for wl in wrap(d, ln, f, inner_w - 32):
                d.text((x0 + 16, cy), wl, font=f, fill=cf)
                cy += 20
        cy += 4
        if num:
            d.text((x0 + 16, cy), num, font=font(13), fill=cf)
            cy += 20
        y = y + total_h + 16

    # meta footer
    meta_f = font(12)
    yy = H - PAD - 12 - SCREEN_PAD - 80
    if meta:
        for line in wrap(d, meta, meta_f, inner_w):
            d.text((x0, yy), line, font=meta_f, fill=t["muted"])
            yy += 17

    return img

def main():
    dark = False
    t = theme(dark)

    sub = ("Check a Philippine number against the bundled community list. "
           "Everything runs on your device; nothing is uploaded.")
    meta = "Data source: PH Scam DB (MIT), bundled revision 2026-08-27T11:32:52Z, 43 entries."

    s1 = draw_screen(t, "Entry", sub, "0917 123 4567", "Check number", meta=meta)

    caution_card = {
        "bg": t["caution_bg"], "fg": t["caution_fg"],
        "title": "Listed: caution",
        "body": [
            "This number appears in the community list with a caution verdict.",
            "Categories: spam",
            "Last reported: 2026-08-19",
            "Reports: 1",
        ],
        "num": "+639171009579",
    }
    s2 = draw_screen(t, "Listed", sub, "0917 1009 579", "Check number", card=caution_card, meta=meta)

    none_card = {
        "bg": t["none_bg"], "fg": t["none_fg"],
        "title": "Not in the database",
        "body": [
            "No community report was found for +639171234567.",
            "Absence is not a clean bill of health. Caller numbers can be spoofed and numbers can be reassigned.",
        ],
        "num": None,
    }
    s3 = draw_screen(t, "Not listed", sub, "0917 123 4567", "Check number", card=none_card, meta=meta)

    # strip the top label area? keep as is; compose a contact sheet
    gap = 24
    sheet_w = 3 * W + 2 * gap
    sheet_h = H + 2 * gap
    sheet = Image.new("RGB", (sheet_w, sheet_h), (24, 26, 34))
    sheet.paste(s1, (gap, gap))
    sheet.paste(s2, (gap + W + gap, gap))
    sheet.paste(s3, (gap + 2 * (W + gap), gap))

    sheet.save("examples/lookup-screens-v1.png")
    s1.save("examples/lookup-screen-v1-idle.png")
    s2.save("examples/lookup-screen-v1-listed.png")
    s3.save("examples/lookup-screen-v1-notlisted.png")
    print("written", sheet.size)

if __name__ == "__main__":
    main()
