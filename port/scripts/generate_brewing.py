"""Translate the original HexPotions mixes to Minecraft 26.3 brewing recipes."""
import json
from pathlib import Path

OUTPUT = Path(__file__).resolve().parents[1] / 'Common/src/generated/resources/data/hexcasting/recipe/brewing'
OUTPUT.mkdir(parents=True, exist_ok=True)
# Exact original mixes, durations and amplifiers remain in HexPotions.java.
MIXES = [
    ('minecraft:awkward', 'hexcasting:amethyst_dust', 'enlarge_grid'),
    ('hexcasting:enlarge_grid', 'minecraft:redstone', 'enlarge_grid_long'),
    ('hexcasting:enlarge_grid', 'minecraft:glowstone_dust', 'enlarge_grid_strong'),
    ('hexcasting:enlarge_grid', 'minecraft:fermented_spider_eye', 'shrink_grid'),
    ('hexcasting:enlarge_grid_long', 'minecraft:fermented_spider_eye', 'shrink_grid_long'),
    ('hexcasting:enlarge_grid_strong', 'minecraft:fermented_spider_eye', 'shrink_grid_strong'),
    ('hexcasting:shrink_grid', 'minecraft:redstone', 'shrink_grid_long'),
    ('hexcasting:shrink_grid', 'minecraft:glowstone_dust', 'shrink_grid_strong'),
]
POTIONS = sorted({out for _, _, out in MIXES})

def write(container, potion, reagent, output_container, output_potion):
    name = f'{container}_{potion.split(":")[1]}_{reagent.split(":")[1]}'
    data = {
        'type': 'minecraft:brewing',
        'input': {'item': f'minecraft:{container}', 'potion_contents': {'potions': potion}},
        'reagent': {'item': reagent},
        'output': {'id': f'minecraft:{output_container}',
                   'components': {'minecraft:potion_contents': {'potion': output_potion}}},
    }
    (OUTPUT / f'{name}.json').write_text(json.dumps(data, indent=2) + '\n')

for container in ['potion', 'splash_potion', 'lingering_potion']:
    for source, reagent, result in MIXES:
        write(container, source, reagent, container, f'hexcasting:{result}')
for potion in POTIONS:
    for container, reagent, result in [('potion', 'minecraft:gunpowder', 'splash_potion'),
                                       ('splash_potion', 'minecraft:dragon_breath', 'lingering_potion')]:
        write(container, f'hexcasting:{potion}', reagent, result, f'hexcasting:{potion}')
print('Generated 36 original potion mixes and container transformations.')
