from pathlib import Path

from PIL import Image, ImageDraw, ImageFont


ROOT = Path(__file__).resolve().parents[1]
RES = ROOT / "app/src/main/res"
SOURCE = ROOT / "assets/terz-icon-source.png"
DENSITIES = {"mdpi": 1, "hdpi": 1.5, "xhdpi": 2, "xxhdpi": 3, "xxxhdpi": 4}
BACKGROUND = (2, 3, 2, 255)


def extract_glyph() -> Image.Image:
    source = Image.open(SOURCE).convert("RGB")
    glyph = Image.new("RGBA", source.size)
    for y in range(source.height):
        for x in range(source.width):
            red, green, blue = source.getpixel((x, y))
            green_strength = max(0.0, min(1.0, (green - red * 1.25) / 14.0))
            coverage = max(0.0, min(1.0, (green - 8) / 42.0)) * green_strength
            if coverage < 0.06:
                continue
            glyph.putpixel(
                (x, y),
                (
                    min(255, round(red / coverage)),
                    min(255, round(green / coverage)),
                    min(255, round(blue / coverage)),
                    round(coverage * 255),
                ),
            )
    return glyph.crop((10, 6, 82, 80))


def foreground(glyph: Image.Image, size: int) -> Image.Image:
    width = round(size * 0.68)
    height = round(width * glyph.height / glyph.width)
    scaled = glyph.resize((width, height), Image.Resampling.LANCZOS)
    image = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    image.alpha_composite(scaled, ((size - width) // 2, (size - height) // 2))
    return image


def launcher(glyph: Image.Image, size: int) -> Image.Image:
    image = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    mask = Image.new("L", (size, size), 0)
    ImageDraw.Draw(mask).rounded_rectangle(
        (0, 0, size - 1, size - 1), radius=round(size * 0.205), fill=255
    )
    image.paste(Image.new("RGBA", (size, size), BACKGROUND), (0, 0), mask)
    image.alpha_composite(foreground(glyph, size))
    return image


def main() -> None:
    glyph = extract_glyph()
    for density, scale in DENSITIES.items():
        directory = RES / f"mipmap-{density}"
        launcher(glyph, round(48 * scale)).save(directory / "ic_launcher.png")
        adaptive = foreground(glyph, round(108 * scale))
        adaptive.save(directory / "ic_launcher_foreground.png")
        Image.new("RGBA", adaptive.size, BACKGROUND).save(directory / "ic_launcher_background.png")
        monochrome = Image.new("RGBA", adaptive.size, (0, 0, 0, 0))
        monochrome.paste((0, 0, 0, 255), (0, 0, *adaptive.size), adaptive.getchannel("A"))
        monochrome.save(directory / "ic_launcher_monochrome.png")

    foreground(glyph, 1388).save(RES / "drawable/ic_launcher_static_foreground.png")
    foreground(glyph, 432).save(RES / "drawable-nodpi/ic_launcher_foreground.png")
    foreground(glyph, 432).save(RES / "drawable-nodpi/app_logo.png")

    store_icon = launcher(glyph, 512)
    store_icon.save(ROOT / "app/src/main/ic_launcher-playstore.png")
    store_icon.save(ROOT / "assets/ic_launcher-playstore.png")
    store_icon.save(ROOT / "assets/terz-icon.png")
    store_icon.save(ROOT / "fastlane/metadata/android/en-US/images/icon.png")

    banner = Image.new("RGB", (320, 180), BACKGROUND[:3])
    mark = launcher(glyph, 120)
    banner.paste(mark, (18, 30), mark)
    draw = ImageDraw.Draw(banner)
    font = ImageFont.truetype("/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf", 42)
    caption = ImageFont.truetype("/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf", 10)
    draw.text((145, 60), "TERZ", fill="#F5F8F1", font=font)
    draw.text((147, 112), "YOUR MUSIC, ONE PLACE", fill="#89E337", font=caption)
    banner.save(RES / "mipmap-xhdpi/tv_banner.png")


if __name__ == "__main__":
    main()
