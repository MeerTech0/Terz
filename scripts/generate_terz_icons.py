"""Terz icon generator — neon headphones artwork pipeline.

Source art: assets/terz-icon-source.png (the brand icon, square).
Regenerates EVERY branded image in the repo:
  - launcher icons (legacy + adaptive layers + monochrome), 5 densities
  - adaptive background PNG in mipmap-anydpi-v26 (wins on API 26+)
  - in-app brand drawables (About screen, Wrapped intro, foregrounds)
  - store icons (fastlane + playstore), site icon, asset copies
"""
from pathlib import Path

from PIL import Image, ImageDraw

ROOT = Path(__file__).resolve().parents[1]
RES = ROOT / "app/src/main/res"
SOURCE = ROOT / "assets/terz-icon-source.png"
DENSITIES = {"mdpi": 48, "hdpi": 72, "xhdpi": 96, "xxhdpi": 144, "xxxhdpi": 192}


def art() -> Image.Image:
    return Image.open(SOURCE).convert("RGBA")


def round_mask(size: int) -> Image.Image:
    mask = Image.new("L", (size, size), 0)
    ImageDraw.Draw(mask).ellipse((0, 0, size - 1, size - 1), fill=255)
    return mask


def monochrome(a: Image.Image, size: int) -> Image.Image:
    """White silhouette of the artwork for themed icons."""
    src = a.resize((size, size), Image.Resampling.LANCZOS)
    out = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    px, op = src.load(), out.load()
    for y in range(size):
        for x in range(size):
            r, g, b, _ = px[x, y]
            lum = max(r, g, b)
            if lum > 90:
                op[x, y] = (255, 255, 255, min(255, int(lum * 1.4)))
    return out


def main() -> None:
    a = art()
    # launcher legacy icons + adaptive layers per density
    for name, px in DENSITIES.items():
        d = RES / f"mipmap-{name}"
        d.mkdir(exist_ok=True)
        sq = a.resize((px, px), Image.Resampling.LANCZOS)
        sq.save(d / "ic_launcher.png")
        rd = sq.copy()
        rd.putalpha(round_mask(px))
        rd.save(d / "ic_launcher_round.png")
        sq.save(d / "ic_launcher_background.png")
        sq.save(d / "ic_launcher_foreground.png")
        monochrome(a, px).save(d / "ic_launcher_monochrome.png")

    # adaptive background that wins on API 26+ (full-bleed art, xxxhdpi crisp)
    (RES / "mipmap-anydpi-v26").mkdir(exist_ok=True)
    a.resize((432, 432), Image.Resampling.LANCZOS).save(
        RES / "mipmap-anydpi-v26/ic_launcher_background.png"
    )

    # in-app foregrounds (glyph on transparent, centred)
    fg = Image.new("RGBA", (432, 432), (0, 0, 0, 0))
    inner = a.resize((300, 300), Image.Resampling.LANCZOS)
    fg.alpha_composite(inner, (66, 66))
    fg.save(RES / "drawable-nodpi/ic_launcher_foreground.png")
    fg.save(RES / "drawable/ic_launcher_static_foreground.png")

    # in-app brand images (About screen + Wrapped intro)
    a.resize((512, 512), Image.Resampling.LANCZOS).save(
        RES / "drawable-nodpi/terz_brand_icon.png"
    )
    a.resize((432, 432), Image.Resampling.LANCZOS).save(
        RES / "drawable-nodpi/app_logo.png"
    )

    # store / site / readme icons
    a.resize((512, 512), Image.Resampling.LANCZOS).save(
        ROOT / "fastlane/metadata/android/en-US/images/icon.png"
    )
    a.resize((512, 512), Image.Resampling.LANCZOS).save(ROOT / "assets/ic_launcher-playstore.png")
    a.resize((512, 512), Image.Resampling.LANCZOS).save(ROOT / "app/src/main/ic_launcher-playstore.png")
    a.resize((512, 512), Image.Resampling.LANCZOS).save(ROOT / "assets/terz-icon-new.png")
    a.resize((256, 256), Image.Resampling.LANCZOS).save(ROOT / "assets/terz-icon.png")
    (ROOT / "website/assets").mkdir(exist_ok=True)
    a.resize((256, 256), Image.Resampling.LANCZOS).save(ROOT / "website/assets/terz-icon.png")
    print("terz icons generated")


if __name__ == "__main__":
    main()
