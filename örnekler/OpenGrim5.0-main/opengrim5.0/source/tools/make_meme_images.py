from PIL import Image, ImageDraw, ImageFont, ImageOps

assets = r'C:\Users\dogst\AppData\Local\Temp\opencode\grim_clean\build\source\assets'
font_path = r'C:\Windows\Fonts\impact.ttf'
try:
    big_font = ImageFont.truetype(font_path, 92)
except Exception:
    big_font = ImageFont.truetype(r'C:\Windows\Fonts\arialbd.ttf', 82)


def centered_text(draw, cx, cy, text, font, fill='black'):
    box = draw.textbbox((0, 0), text, font=font)
    w = box[2] - box[0]
    h = box[3] - box[1]
    draw.text((cx - w / 2, cy - h / 2 - box[1]), text, font=font, fill=fill)


# Bird: mirror so it faces right, crop square, light background.
bird = Image.open(assets + r'\bird-source.jpg').convert('RGB')
bird = ImageOps.mirror(bird)
bird = ImageOps.fit(bird, (900, 900), method=Image.Resampling.LANCZOS, centering=(0.55, 0.5))
canvas = Image.new('RGB', (900, 900), (238, 239, 241))
canvas.paste(bird, (0, 0))
draw = ImageDraw.Draw(canvas)
# Starburst bubble on the left.
import math
cx, cy, outer, inner, points = 245, 190, 190, 110, 12
star = []
for i in range(points * 2):
    angle = -math.pi / 2 + i * math.pi / points
    radius = outer if i % 2 == 0 else inner
    star.append((cx + math.cos(angle) * radius, cy + math.sin(angle) * radius))
draw.polygon(star, fill='white', outline='black')
draw.line(star + [star[0]], fill='black', width=5, joint='curve')
centered_text(draw, cx, cy, 'Deobf?', big_font)
canvas.save(assets + r'\deobf-bird.png')

# Woman: classical portrait crop, dark grey card, oval speech bubble.
woman = Image.open(assets + r'\woman-source.jpg').convert('RGB')
woman = ImageOps.fit(woman, (900, 900), method=Image.Resampling.LANCZOS, centering=(0.47, 0.22))
canvas = Image.new('RGB', (900, 900), (48, 48, 50))
# Blend the painting into the dark card at the bottom.
canvas.paste(woman, (0, 0))
draw = ImageDraw.Draw(canvas)
# Soft dark vignette at the bottom.
overlay = Image.new('RGBA', (900, 900), (0, 0, 0, 0))
od = ImageDraw.Draw(overlay)
for y in range(620, 900):
    alpha = int(230 * (y - 620) / 280)
    od.line([(0, y), (900, y)], fill=(40, 40, 42, alpha))
canvas = Image.alpha_composite(canvas.convert('RGBA'), overlay).convert('RGB')
draw = ImageDraw.Draw(canvas)
# Oval bubble with a small tail.
bubble = (28, 300, 390, 560)
draw.ellipse(bubble, fill='white', outline='black', width=6)
tail = [(300, 535), (345, 630), (355, 545)]
draw.polygon(tail, fill='white', outline='black')
draw.line([(300, 535), (345, 630), (355, 545)], fill='black', width=6, joint='curve')
centered_text(draw, 209, 430, 'DEOBF?', big_font)
canvas.save(assets + r'\deobf-woman.png')

print('wrote', assets + r'\deobf-bird.png', assets + r'\deobf-woman.png')
