"""Check all active Hex Casting model references and textures; does not alter assets."""
import json
from pathlib import Path
ROOT=Path(__file__).resolve().parents[1]
ASSETS=[ROOT/owner/'src/main/resources/assets/hexcasting' for owner in ('Common','Neoforge')]
LEGACY_BLOCK_ITEM_MODELS=(
    'slate_tiles','slate_bricks','slate_bricks_small','slate_pillar',
    'amethyst_tiles','amethyst_bricks','amethyst_bricks_small','amethyst_pillar',
    'slate_amethyst_tiles','slate_amethyst_bricks','slate_amethyst_bricks_small','slate_amethyst_pillar',
    'scroll_paper','ancient_scroll_paper','scroll_paper_lantern','ancient_scroll_paper_lantern',
)
missing=set()
count=0

for item_id in LEGACY_BLOCK_ITEM_MODELS:
    if not any((root/'items'/f'{item_id}.json').is_file() for root in ASSETS):
        missing.add(f'assets/hexcasting/items/{item_id}.json')

def check_reference(value,kind):
    if not isinstance(value,str) or not value.startswith('hexcasting:'):
        return
    relative=value.split(':',1)[1]
    target=Path(kind)/(relative+('.png' if kind=='textures' else '.json'))
    if not any((root/target).is_file() for root in ASSETS):missing.add(str(Path('assets/hexcasting')/target))

def visit(node):
    if isinstance(node,list):
        for child in node:visit(child)
    elif isinstance(node,dict):
        for key,value in node.items():
            if key in ('model','parent') and isinstance(value,str):check_reference(value,'models')
            elif key=='textures' and isinstance(value,dict):
                for texture in value.values():check_reference(texture,'textures')
            visit(value)

for folder in ('items','models','blockstates'):
    for source in sorted(source for root in ASSETS for source in (root/folder).rglob('*.json')):
        visit(json.loads(source.read_text()));count+=1
if missing:
    print('\n'.join(sorted(missing)))
    raise SystemExit(1)
print(f'PASS: {count} active item definitions, models and blockstates; all Hex Casting model/texture references resolve.')
