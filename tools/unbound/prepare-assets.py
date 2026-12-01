#!/usr/bin/env python3
"""Derive launcher artwork from the preserved, approved source PNGs (Pillow)."""
from pathlib import Path
import json
from PIL import Image
ROOT = Path(__file__).resolve().parents[2]
SRC = ROOT / 'assets/branding'
OUT = ROOT / 'android/app/src/main/assets/unbound'

def save(image, name, size=None):
    dest = OUT / (name + '.png'); dest.parent.mkdir(parents=True, exist_ok=True)
    if size: image = image.resize(size, Image.Resampling.LANCZOS)
    image.save(dest, optimize=True)

def single(src, dest, size):
    with Image.open(SRC / src) as im: save(im, dest, size)

single('unbound-logo.png', 'branding/logo', (1086, 362))
single('InfernalPixelArtLavaFortress.png', 'backgrounds/hellscape', (1086, 362))
single('Darkstonetexture.png', 'textures/stone', (768, 512))
single('GrimyRedRivetedArmorPlating.png', 'textures/red', (887, 444))
single('WeatheredGreenIndustrialMetalPanel.png', 'textures/green', (887, 444))
single('Bevelledmetalframe.png', 'frames/metal', (887, 444))
# Cell boundaries preserve each complete pre-framed card in the source sheets.
for source, names, folder in [
 ('RetroFPSGameCoverGrid.png', ['doom','doom2','tnt','plutonia','heretic','hexen','strife','chex'], 'covers/games'),
 ('ModPacks.png', ['brutal_doom','project_brutality','doom_rpg','raytraced_doom','sigil','ancient_aliens','evilution_2','doom64_remastered'], 'covers/mods')]:
    with Image.open(SRC / source) as im:
        for i, name in enumerate(names):
            x, y = i % 4, i // 4
            box = (round(x * im.width / 4), round(y * im.height / 2), round((x+1) * im.width / 4), round((y+1) * im.height / 2))
            save(im.crop(box), folder + '/' + name, (256, 256))
with Image.open(SRC / 'RetroGrittyGameUIBadgeSet.png') as im:
    for i, name in enumerate(['library','mods','packs','settings','about']):
        save(im.crop((round(i*im.width/5), 0, round((i+1)*im.width/5), im.height)), 'icons/' + name, (216, 362))
manifest = {'version': 1, 'artwork': sorted(str(p.relative_to(OUT)) for p in OUT.rglob('*.png'))}
(OUT / 'manifest.json').write_text(json.dumps(manifest, indent=2) + '\n', encoding='utf-8')
